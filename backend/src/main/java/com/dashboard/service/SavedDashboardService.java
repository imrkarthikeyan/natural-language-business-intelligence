package com.dashboard.service;

import com.dashboard.dto.DashboardDtos.*;
import com.dashboard.model.SavedDashboard;
import com.dashboard.repository.mysql.SavedDashboardRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class SavedDashboardService {
    private final AuthenticatedUserService auth;private final SavedDashboardRepository saved;private final ObjectMapper mapper;
    public SavedDashboardService(AuthenticatedUserService auth,SavedDashboardRepository saved,ObjectMapper mapper){this.auth=auth;this.saved=saved;this.mapper=mapper;}
    public SavedDashboardResponse save(SaveDashboardRequest r){
        var u=auth.currentUser();try{
            SavedDashboard d=new SavedDashboard();d.setUserId(u.getId());d.setTitle(r.title());d.setOriginalPrompt(r.originalPrompt());d.setDashboardType(r.dashboardType());d.setDashboardJson(mapper.writeValueAsString(r.dashboard()));
            d=saved.save(d);return toResponse(d);
        }catch(Exception e){throw new IllegalStateException("Unable to save dashboard",e);}
    }
    public List<SavedDashboardResponse> all(){Long id=auth.currentUser().getId();return saved.findByUserIdOrderByCreatedAtDesc(id).stream().map(this::toResponse).toList();}
    public void delete(Long id){
        SavedDashboard d=saved.findById(id).orElseThrow(()->new NoSuchElementException("Saved dashboard not found"));
        if(!d.getUserId().equals(auth.currentUser().getId()))throw new IllegalArgumentException("Dashboard does not belong to authenticated user");
        saved.delete(d);
    }
    private SavedDashboardResponse toResponse(SavedDashboard d){Object dashboard=null;try{dashboard=mapper.readValue(d.getDashboardJson(),Object.class);}catch(Exception ignored){}return new SavedDashboardResponse(d.getId(),d.getTitle(),d.getOriginalPrompt(),d.getDashboardType(),d.getCreatedAt().toString(),dashboard);}
}
