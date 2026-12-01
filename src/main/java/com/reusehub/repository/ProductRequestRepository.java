package com.reusehub.repository;

import com.reusehub.entity.ProductRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRequestRepository
        extends JpaRepository<ProductRequest, Long> {

    List<ProductRequest> findByRequesterId(Long requesterId);

    List<ProductRequest> findByProductSellerId(Long sellerId);

    boolean existsByProduct_IdAndRequester_IdAndRequestTypeAndRequestStatus(
            Long productId,
            Long requesterId,
            String requestType,
            String requestStatus
    );
    List<ProductRequest> findByProduct_IdAndRequestStatus(
            Long productId, String requestStatus);
}