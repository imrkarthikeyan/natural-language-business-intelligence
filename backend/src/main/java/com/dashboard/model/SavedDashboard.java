package com.dashboard.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="saved_dashboards")
public class SavedDashboard {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="user_id") private Long userId;
    private String title;
    @Column(name="original_prompt", columnDefinition="TEXT") private String originalPrompt;
    @Column(name="dashboard_type") private String dashboardType;
    @Column(name="created_at") private Instant createdAt=Instant.now();
    @Column(name="dashboard_json", columnDefinition="JSON") private String dashboardJson;

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Long getUserId(){return userId;} public void setUserId(Long userId){this.userId=userId;}
    public String getTitle(){return title;} public void setTitle(String title){this.title=title;}
    public String getOriginalPrompt(){return originalPrompt;} public void setOriginalPrompt(String originalPrompt){this.originalPrompt=originalPrompt;}
    public String getDashboardType(){return dashboardType;} public void setDashboardType(String dashboardType){this.dashboardType=dashboardType;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant createdAt){this.createdAt=createdAt;}
    public String getDashboardJson(){return dashboardJson;} public void setDashboardJson(String dashboardJson){this.dashboardJson=dashboardJson;}
}
