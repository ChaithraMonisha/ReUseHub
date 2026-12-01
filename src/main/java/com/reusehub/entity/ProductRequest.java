package com.reusehub.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "product_requests")
public class ProductRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne
    @JoinColumn(name = "requester_id", nullable = false)
    private AppUser requester;

    @Column(nullable = false, length = 30)
    private String requestType;

    @Column(length = 1000)
    private String message;

    @ManyToOne
    @JoinColumn(name = "offered_product_id")
    private Product offeredProduct;

    @Column(nullable = false, length = 30)
    private String requestStatus = "PENDING";

    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public ProductRequest() {
    }

    public Long getId() { return id; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public AppUser getRequester() { return requester; }
    public void setRequester(AppUser requester) { this.requester = requester; }

    public String getRequestType() { return requestType; }
    public void setRequestType(String requestType) { this.requestType = requestType; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Product getOfferedProduct() { return offeredProduct; }
    public void setOfferedProduct(Product offeredProduct) {
        this.offeredProduct = offeredProduct;
    }

    public String getRequestStatus() { return requestStatus; }
    public void setRequestStatus(String requestStatus) {
        this.requestStatus = requestStatus;
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
