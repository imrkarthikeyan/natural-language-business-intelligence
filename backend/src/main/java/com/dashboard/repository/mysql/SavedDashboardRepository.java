package com.dashboard.repository.mysql;
import com.dashboard.model.SavedDashboard;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface SavedDashboardRepository extends JpaRepository<SavedDashboard,Long>{
    List<SavedDashboard> findByUserIdOrderByCreatedAtDesc(Long userId);
}
