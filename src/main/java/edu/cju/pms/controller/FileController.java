package edu.cju.pms.controller;

import edu.cju.pms.common.AuthContext;
import edu.cju.pms.common.BizException;
import edu.cju.pms.common.Result;
import edu.cju.pms.entity.sys.FileAttachment;
import edu.cju.pms.repository.FileAttachmentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/files")
public class FileController {
    private final FileAttachmentRepository fileRepo;

    @Value("${app.upload-dir:./uploads}")
    private String uploadDir;

    public FileController(FileAttachmentRepository fileRepo) {
        this.fileRepo = fileRepo;
    }

    @PostMapping("/upload")
    public Result<FileAttachment> upload(@RequestParam("file") MultipartFile file,
                                         @RequestParam(value = "bizType", defaultValue = "GENERAL") String bizType,
                                         @RequestParam(value = "bizId", required = false) Long bizId) throws IOException {
        if (file.isEmpty()) throw new BizException("上传文件不能为空");
        Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(dir);
        String original = file.getOriginalFilename() == null ? "file.bin" : file.getOriginalFilename();
        String safeName = UUID.randomUUID().toString().substring(0, 8) + "_" + original.replaceAll("[^a-zA-Z0-9._\\-\\u4e00-\\u9fa5]", "_");
        Path target = dir.resolve(safeName);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        FileAttachment att = new FileAttachment();
        att.setBizType(bizType);
        att.setBizId(bizId);
        att.setFileName(original);
        att.setStoredPath(safeName);
        att.setFileSize(file.getSize());
        att.setContentType(file.getContentType());
        att.setUploadedBy(AuthContext.getCurrentRealName());
        return Result.ok(fileRepo.save(att));
    }

    @GetMapping
    public Result<List<FileAttachment>> list(@RequestParam String bizType,
                                             @RequestParam(required = false) Long bizId) {
        if (bizId != null) {
            return Result.ok(fileRepo.findByBizTypeAndBizIdOrderByCreatedAtDesc(bizType, bizId));
        }
        return Result.ok(fileRepo.findByBizTypeOrderByCreatedAtDesc(bizType));
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        FileAttachment att = fileRepo.findById(id).orElseThrow(() -> new BizException("附件不存在"));
        Path path = Paths.get(uploadDir).toAbsolutePath().normalize().resolve(att.getStoredPath());
        if (!Files.exists(path)) throw new BizException("磁盘附件文件不存在");
        String encoded = URLEncoder.encode(att.getFileName(), StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encoded)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new FileSystemResource(path));
    }
}
