package cn.cju.pumpcrm;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "product_attachment")
public class ProductAttachment extends RecordEntity {
    @NotNull
    @Column(name = "product_id", nullable = false)
    public Long productId;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", insertable = false, updatable = false)
    private Product product;

    @NotBlank
    @Size(max = 220)
    @Column(length = 220, nullable = false)
    public String filename;

    @JsonIgnore
    @Lob
    @Column(nullable = false)
    public byte[] content;
}
