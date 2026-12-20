package com.dashboard.controller;
import com.dashboard.dto.DashboardDtos.*;
import com.dashboard.service.*;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api/nlp-dashboard")
public class DashboardController {
    private final DashboardService dashboards;private final DbSchemaService schemas;
    public DashboardController(DashboardService dashboards,DbSchemaService schemas){this.dashboards=dashboards;this.schemas=schemas;}
    @PostMapping("/generate") public ResponseEntity<DashboardResponse> generate(@Valid @RequestBody GenerateRequest r){return ResponseEntity.ok(dashboards.generate(r));}
    @GetMapping("/get-recent-prompts") public List<PromptResponse> recent(){return dashboards.recent();}
    @PostMapping("/post-feedback") public ResponseEntity<Void> feedback(@Valid @RequestBody FeedbackRequest r){dashboards.feedback(r);return ResponseEntity.noContent().build();}
    @PostMapping("/clear-table-schema-cache") public ResponseEntity<Void> clear(){schemas.clear();return ResponseEntity.ok().build();}
}
