package com.dashboard.service;

import com.dashboard.dto.DashboardDtos.*;
import com.dashboard.model.NlpdPrompt;
import com.dashboard.model.User;
import com.dashboard.repository.clickhouse.ClickHouseRepository;
import com.dashboard.repository.mysql.PromptRepository;
import com.dashboard.validation.SqlValidationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.*;

@Service
public class DashboardService {
    private final AuthenticatedUserService authenticated;private final DbSchemaService schema;
    private final OpenAIService ai;private final SqlValidationService validation;
    private final ClickHouseRepository clickHouse;private final PromptRepository prompts;
    private final ObjectMapper mapper;private final int timeout;
    public DashboardService(AuthenticatedUserService authenticated,DbSchemaService schema,OpenAIService ai,SqlValidationService validation,ClickHouseRepository clickHouse,PromptRepository prompts,ObjectMapper mapper,@Value("${app.analytics.timeout-seconds}")int timeout){
        this.authenticated=authenticated;this.schema=schema;this.ai=ai;this.validation=validation;this.clickHouse=clickHouse;this.prompts=prompts;this.mapper=mapper;this.timeout=timeout;
    }
    public DashboardResponse generate(GenerateRequest request){
        User user=authenticated.currentUser();
        if(request.prompt()==null||request.prompt().trim().length()<3)throw new IllegalArgumentException("Prompt must contain at least 3 characters");
        String relevant=schema.relevantSchema(request.prompt());
        GeneratedSqlResponse response=ai.generateSql(request.prompt(),relevant,request.dashboardType(),user.getCompanyId(),request.startDate(),request.endDate());
        String scopedSql=validation.validateAndScope(response.sql(),user.getCompanyId());
        long start=System.nanoTime();
        List<Map<String,Object>> data;
        try{data=clickHouse.findListOfDataFromSql(scopedSql,timeout);}catch(Exception e){throw new IllegalStateException("ClickHouse query failed: "+e.getMessage(),e);}
        long ms=(System.nanoTime()-start)/1_000_000;
        if(data.isEmpty())throw new NoSuchElementException("The query returned no results");
        List<String> columns=new ArrayList<>(data.get(0).keySet());
        if("text".equalsIgnoreCase(request.dashboardType())){
            String summary=ai.summarize(request.prompt(),data.toString());
            data=List.of(Map.of("insight",summary));
            columns=List.of("insight");
        }
        NlpdPrompt record=new NlpdPrompt();record.setUserId(user.getId());record.setCompanyId(user.getCompanyId());record.setPrompt(request.prompt());record.setDashboardType(request.dashboardType());record.setGeneratedSql(scopedSql);
        prompts.save(record);
        String title=titleFor(request.prompt());
        return new DashboardResponse(title,request.dashboardType().toLowerCase(),columns,data,new GeneratedSqlResponse(scopedSql,response.explanation()),data.size(),ms,record.getId());
    }
    private String titleFor(String prompt){String clean=prompt.trim();if(clean.length()>80)clean=clean.substring(0,80);return Character.toUpperCase(clean.charAt(0))+clean.substring(1);}
    public List<PromptResponse> recent(){
        User u=authenticated.currentUser();
        return prompts.findTop5ByUserIdOrderByCreateTimeDesc(u.getId()).stream().map(p->new PromptResponse(p.getId(),p.getPrompt(),p.getDashboardType(),p.getSatisfied(),p.getFeedback(),p.getCreateTime().toString(),p.getGeneratedSql())).toList();
    }
    public void feedback(FeedbackRequest r){
        User u=authenticated.currentUser();
        NlpdPrompt p=prompts.findById(r.promptId()).orElseThrow(()->new NoSuchElementException("Prompt not found"));
        if(!p.getUserId().equals(u.getId()))throw new IllegalArgumentException("Prompt does not belong to authenticated user");
        p.setSatisfied(r.isSatisfied());p.setFeedback(r.feedback());prompts.save(p);
    }
}
