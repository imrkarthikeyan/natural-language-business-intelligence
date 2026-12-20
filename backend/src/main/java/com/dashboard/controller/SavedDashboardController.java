package com.dashboard.controller;
import com.dashboard.dto.DashboardDtos.*;
import com.dashboard.service.SavedDashboardService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/dashboards")
public class SavedDashboardController {
    private final SavedDashboardService dashboards;public SavedDashboardController(SavedDashboardService dashboards){this.dashboards=dashboards;}
    @PostMapping("/save") public ResponseEntity<SavedDashboardResponse> save(@Valid @RequestBody SaveDashboardRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(dashboards.save(r));}
    @GetMapping public List<SavedDashboardResponse> all(){return dashboards.all();}
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){dashboards.delete(id);return ResponseEntity.noContent().build();}
}
