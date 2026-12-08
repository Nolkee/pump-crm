package edu.cju.pms.entity.base;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pms_product")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** SINGLE_PUMP(单体设备) / SPARE_PART(备品备件) / COMPLETE_SET(设备成套) */
    @Column(nullable = false, length = 30)
    private String category;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, unique = true, length = 60)
    private String modelCode;

    /** 关键工况参数（用于销售降库筛选与AI智能选型） */
    private Double caliber;         // 口径(mm)
    private Double motorPower;      // 电机功率(kW)
    private Double flowRate;        // 流量(m3/h)
    private Double head;            // 扬程(m)

    @Column(length = 60)
    private String material;        // 过流/过滤材质

    private Double inletPressure;   // 入口压力(MPa)
    private Double outletPressure;  // 出口压力(MPa)

    @Column(columnDefinition = "TEXT")
    private String specs;

    @Column(precision = 14, scale = 2)
    private BigDecimal basePrice = BigDecimal.ZERO;

    private Double weight;          // 重量(kg)

    private Integer deliveryCycleDays = 30;

    @Column(length = 200)
    private String sampleDoc;       // 样本及其他相关资料

    private Integer stockQty = 0;

    private Boolean isStagnant = false;

    @Column(precision = 14, scale = 2)
    private BigDecimal stagnantPrice;

    /** AVAILABLE(可降库) / CLEARED(已降库成功，其他销售不可见) */
    @Column(length = 20)
    private String clearanceStatus = "AVAILABLE";

    private Long clearedContractId;

    @Column(length = 60)
    private String clearedBy;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getModelCode() { return modelCode; }
    public void setModelCode(String modelCode) { this.modelCode = modelCode; }
    public Double getCaliber() { return caliber; }
    public void setCaliber(Double caliber) { this.caliber = caliber; }
    public Double getMotorPower() { return motorPower; }
    public void setMotorPower(Double motorPower) { this.motorPower = motorPower; }
    public Double getFlowRate() { return flowRate; }
    public void setFlowRate(Double flowRate) { this.flowRate = flowRate; }
    public Double getHead() { return head; }
    public void setHead(Double head) { this.head = head; }
    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }
    public Double getInletPressure() { return inletPressure; }
    public void setInletPressure(Double inletPressure) { this.inletPressure = inletPressure; }
    public Double getOutletPressure() { return outletPressure; }
    public void setOutletPressure(Double outletPressure) { this.outletPressure = outletPressure; }
    public String getSpecs() { return specs; }
    public void setSpecs(String specs) { this.specs = specs; }
    public BigDecimal getBasePrice() { return basePrice; }
    public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }
    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }
    public Integer getDeliveryCycleDays() { return deliveryCycleDays; }
    public void setDeliveryCycleDays(Integer deliveryCycleDays) { this.deliveryCycleDays = deliveryCycleDays; }
    public String getSampleDoc() { return sampleDoc; }
    public void setSampleDoc(String sampleDoc) { this.sampleDoc = sampleDoc; }
    public Integer getStockQty() { return stockQty; }
    public void setStockQty(Integer stockQty) { this.stockQty = stockQty; }
    public Boolean getIsStagnant() { return isStagnant; }
    public void setIsStagnant(Boolean isStagnant) { this.isStagnant = isStagnant; }
    public BigDecimal getStagnantPrice() { return stagnantPrice; }
    public void setStagnantPrice(BigDecimal stagnantPrice) { this.stagnantPrice = stagnantPrice; }
    public String getClearanceStatus() { return clearanceStatus; }
    public void setClearanceStatus(String clearanceStatus) { this.clearanceStatus = clearanceStatus; }
    public Long getClearedContractId() { return clearedContractId; }
    public void setClearedContractId(Long clearedContractId) { this.clearedContractId = clearedContractId; }
    public String getClearedBy() { return clearedBy; }
    public void setClearedBy(String clearedBy) { this.clearedBy = clearedBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
