package com.reusehub.service;

import com.reusehub.entity.AppUser;
import com.reusehub.entity.ExchangeRequest;
import com.reusehub.entity.Product;
import com.reusehub.repository.AppUserRepository;
import com.reusehub.repository.ExchangeRequestRepository;
import com.reusehub.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExchangeRequestService {

    private final ExchangeRequestRepository requestRepository;
    private final AppUserRepository userRepository;
    private final ProductRepository productRepository;

    public ExchangeRequestService(
            ExchangeRequestRepository requestRepository,
            AppUserRepository userRepository,
            ProductRepository productRepository) {

        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    public void sendRequest(String email, Long productId, String message) {

        AppUser requester = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!"EXCHANGE".equals(product.getListingType())) {
            throw new RuntimeException("This product is not available for exchange");
        }

        if (product.getSeller().getId().equals(requester.getId())) {
            throw new RuntimeException("You cannot request your own product");
        }

        ExchangeRequest request = new ExchangeRequest();
        request.setRequester(requester);
        request.setProduct(product);
        request.setMessage(message);
        request.setStatus("PENDING");

        requestRepository.save(request);
    }

    public List<ExchangeRequest> getMyRequests(String email) {

        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return requestRepository.findByRequester_Id(user.getId());
    }

    public List<ExchangeRequest> getReceivedRequests(String email) {

        AppUser seller = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return requestRepository.findByProduct_Seller_Id(seller.getId());
    }

    // SELLER STATUS UPDATE

    public void updateRequestStatus(Long requestId, String email, String status) {

        AppUser seller = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ExchangeRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (!request.getProduct().getSeller().getId().equals(seller.getId())) {
            throw new RuntimeException("You cannot update this request");
        }

        validateAndUpdateStatus(request, status);
    }

    // ADMIN STATUS UPDATE

    public void updateRequestStatusByAdmin(Long requestId, String status) {

        ExchangeRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        validateAndUpdateStatus(request, status);
    }

    // COMMON STATUS VALIDATION

    private void validateAndUpdateStatus(
            ExchangeRequest request, String status) {

        if (!"ACCEPTED".equals(status) && !"REJECTED".equals(status)) {
            throw new RuntimeException("Invalid request status");
        }

        if (!"PENDING".equals(request.getStatus())) {
            throw new RuntimeException("This request has already been processed");
        }

        request.setStatus(status);
        requestRepository.save(request);
    }
}