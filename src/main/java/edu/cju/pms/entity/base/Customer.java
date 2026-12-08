package edu.cju.pms.entity.base;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "pms_customer")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String customerName;

    @Column(length = 200)
    private String address;

    private Long regionId;

    @Column(length = 60)
    private String regionName;

    @Column(length = 60)
    private String industry;

    /** 买方属性：国企/央企/民营/外资/设计院/总包商 */
    @Column(length = 40)
    private String buyerType;

    @Column(length = 40)
    private String invoicePhone;

    @Column(length = 200)
    private String invoiceAddress;

    @Column(length = 40)
    private String contactPhone;

    /** 信用等级：AAA / AA / A / B */
    @Column(length = 20)
    private String creditRating = "AA";

    @Column(columnDefinition = "TEXT")
    private String creditAnalysis;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public Long getRegionId() { return regionId; }
    public void setRegionId(Long regionId) { this.regionId = regionId; }
    public String getRegionName() { return regionName; }
    public void setRegionName(String regionName) { this.regionName = regionName; }
    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }
    public String getBuyerType() { return buyerType; }
    public void setBuyerType(String buyerType) { this.buyerType = buyerType; }
    public String getInvoicePhone() { return invoicePhone; }
    public void setInvoicePhone(String invoicePhone) { this.invoicePhone = invoicePhone; }
    public String getInvoiceAddress() { return invoiceAddress; }
    public void setInvoiceAddress(String invoiceAddress) { this.invoiceAddress = invoiceAddress; }
    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
    public String getCreditRating() { return creditRating; }
    public void setCreditRating(String creditRating) { this.creditRating = creditRating; }
    public String getCreditAnalysis() { return creditAnalysis; }
    public void setCreditAnalysis(String creditAnalysis) { this.creditAnalysis = creditAnalysis; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
