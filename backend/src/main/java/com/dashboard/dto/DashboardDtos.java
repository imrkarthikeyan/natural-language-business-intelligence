package com.dashboard.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
public class DashboardDtos {
 public record GenerateRequest(@NotBlank String prompt,@NotBlank String dashboardType,LocalDate startDate,LocalDate endDate){}
 public record GeneratedSqlResponse(String sql,String explanation){}
 public record DashboardResponse(String title,String dashboardType,List<String> columns,List<Map<String,Object>> data,GeneratedSqlResponse generatedSql,long recordCount,long executionMs,Long promptId){}
 public record FeedbackRequest(@NotNull Long promptId,@NotNull Boolean isSatisfied,String feedback){}
 public record PromptResponse(Long id,String prompt,String dashboardType,Boolean isSatisfied,String feedback,String createTime,String generatedSql){}
 public record SaveDashboardRequest(@NotBlank String title,@NotBlank String originalPrompt,@NotBlank String dashboardType,Object dashboard){}
 public record SavedDashboardResponse(Long id,String title,String originalPrompt,String dashboardType,String createdAt,Object dashboard){}
}
