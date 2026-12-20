package com.dashboard.service;

import com.dashboard.dto.DashboardDtos.GeneratedSqlResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.time.LocalDate;

@Service
public class OpenAIService {
    private final ChatLanguageModel model;
    private final ObjectMapper mapper;
    public OpenAIService(@Value("${app.openai.api-key}") String apiKey,@Value("${app.openai.model}") String modelName,ObjectMapper mapper){
        this.mapper=mapper;
        this.model=apiKey==null||apiKey.isBlank()?null:OpenAiChatModel.builder().apiKey(apiKey).modelName(modelName).temperature(0.0).build();
    }
    public GeneratedSqlResponse generateSql(String prompt,String schema,String dashboardType,Long companyId,LocalDate startDate,LocalDate endDate){
        if(model==null)throw new IllegalArgumentException("OPENAI_API_KEY is not configured");
        String instruction="You are a ClickHouse SQL generator. Return ONLY valid JSON: {\"sql\":\"...\",\"explanation\":\"...\"}. "+
            "Use only supplied tables and columns. Add company_id = "+companyId+" to the query. Use meaningful aliases. "+
            "Dashboard type: "+dashboardType+". Date range start: "+startDate+" end: "+endDate+".\nRelevant schema:\n"+schema+"\nPrompt:\n"+prompt;
        try{
            String json=model.generate(instruction).replace("```json","").replace("```","").trim();
            return mapper.readValue(json,GeneratedSqlResponse.class);
        }catch(Exception e){throw new IllegalArgumentException("OpenAI returned an invalid response: "+e.getMessage());}
    }
    public String summarize(String prompt,String data){
        if(model==null)throw new IllegalArgumentException("OPENAI_API_KEY is not configured");
        return model.generate("Summarize this business dashboard result in fewer than 120 words. Prompt: "+prompt+"\nData: "+data);
    }
}
