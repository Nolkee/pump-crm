package edu.cju.pms.repository;

import edu.cju.pms.entity.sys.AiChatLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AiChatLogRepository extends JpaRepository<AiChatLog, Long> {
    List<AiChatLog> findTop30ByOrderByCreatedAtDesc();
    List<AiChatLog> findTop20BySceneOrderByCreatedAtDesc(String scene);
}
