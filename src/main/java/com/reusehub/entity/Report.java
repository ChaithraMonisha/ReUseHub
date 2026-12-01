package com.reusehub.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reports")
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "reported_by", nullable = false)
    private AppUser reportedBy;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(nullable = false, length = 500)
    private String reason;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false, length = 30)
    private String reportStatus = "PENDING";

    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Report() {
    }

    public Long getId() { return id; }

    public AppUser getReportedBy() { return reportedBy; }
    public void setReportedBy(AppUser reportedBy) {
        this.reportedBy = reportedBy;
    }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getDescription() { return description; }
    public void setDescription(String description) {
        this.description = description;
    }

    public String getReportStatus() { return reportStatus; }
    public void setReportStatus(String reportStatus) {
        this.reportStatus = reportStatus;
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
}