package edu.cju.pms.entity.office;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "pms_company_notice")
public class CompanyNotice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String title;

    /** NEW_PRODUCT / TRAINING / POLICY */
    @Column(nullable = false, length = 30)
    private String category;

    @Column(length = 300)
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(length = 200)
    private String attachmentName;

    @Column(length = 50)
    private String publishDept;

    @Column(length = 50)
    private String publisherName;

    private Integer viewCount = 0;

    private LocalDateTime publishedAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getAttachmentName() { return attachmentName; }
    public void setAttachmentName(String attachmentName) { this.attachmentName = attachmentName; }
    public String getPublishDept() { return publishDept; }
    public void setPublishDept(String publishDept) { this.publishDept = publishDept; }
    public String getPublisherName() { return publisherName; }
    public void setPublisherName(String publisherName) { this.publisherName = publisherName; }
    public Integer getViewCount() { return viewCount; }
    public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }
    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }
}
