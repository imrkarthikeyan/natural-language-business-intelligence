package com.dashboard.repository.mysql;
import com.dashboard.model.NlpdPrompt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PromptRepository extends JpaRepository<NlpdPrompt,Long>{
    List<NlpdPrompt> findTop5ByUserIdOrderByCreateTimeDesc(Long userId);
}
