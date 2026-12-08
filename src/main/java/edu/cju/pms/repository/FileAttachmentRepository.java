package edu.cju.pms.repository;

import edu.cju.pms.entity.sys.FileAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FileAttachmentRepository extends JpaRepository<FileAttachment, Long> {
    List<FileAttachment> findByBizTypeAndBizIdOrderByCreatedAtDesc(String bizType, Long bizId);
    List<FileAttachment> findByBizTypeOrderByCreatedAtDesc(String bizType);
}
