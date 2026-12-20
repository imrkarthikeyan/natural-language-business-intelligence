package com.dashboard.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name = "nlpd_prompt")
public class NlpdPrompt {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name="user_id") private Long userId;
    @Column(name="company_id") private Long companyId;
    @Column(columnDefinition="TEXT") private String prompt;
    @Column(name="dashboard_type") private String dashboardType;
    @Column(name="generated_sql", columnDefinition="TEXT") private String generatedSql;
    @Column(name="is_satisfied") private Boolean satisfied;
    @Column(columnDefinition="TEXT") private String feedback;
    @Column(name="create_time") private Instant createTime = Instant.now();

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Long getUserId(){return userId;} public void setUserId(Long userId){this.userId=userId;}
    public Long getCompanyId(){return companyId;} public void setCompanyId(Long companyId){this.companyId=companyId;}
    public String getPrompt(){return prompt;} public void setPrompt(String prompt){this.prompt=prompt;}
    public String getDashboardType(){return dashboardType;} public void setDashboardType(String dashboardType){this.dashboardType=dashboardType;}
    public String getGeneratedSql(){return generatedSql;} public void setGeneratedSql(String generatedSql){this.generatedSql=generatedSql;}
    public Boolean getSatisfied(){return satisfied;} public void setSatisfied(Boolean satisfied){this.satisfied=satisfied;}
    public String getFeedback(){return feedback;} public void setFeedback(String feedback){this.feedback=feedback;}
    public Instant getCreateTime(){return createTime;} public void setCreateTime(Instant createTime){this.createTime=createTime;}
}
