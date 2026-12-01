package com.reusehub.repository;

import com.reusehub.entity.ExchangeRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExchangeRequestRepository
        extends JpaRepository<ExchangeRequest, Long> {

    List<ExchangeRequest> findByRequester_Id(Long requesterId);

    List<ExchangeRequest> findByProduct_Seller_Id(Long sellerId);
}