package com.reusehub.service;

import com.reusehub.entity.AppUser;
import com.reusehub.entity.Product;
import com.reusehub.entity.ProductRequest;
import com.reusehub.repository.AppUserRepository;
import com.reusehub.repository.ProductRepository;
import com.reusehub.repository.ProductRequestRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductRequestService {

    private final ProductRequestRepository requestRepository;
    private final ProductRepository productRepository;
    private final AppUserRepository userRepository;

    public ProductRequestService(
            ProductRequestRepository requestRepository,
            ProductRepository productRepository,
            AppUserRepository userRepository) {

        this.requestRepository = requestRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ProductRequest sendRequest(
            String email, Long productId, String message) {

        AppUser requester = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!"AVAILABLE".equalsIgnoreCase(product.getStatus())) {
            throw new RuntimeException("This product is no longer available");
        }

        if (product.getSeller().getId().equals(requester.getId())) {
            throw new RuntimeException("You cannot request your own product");
        }

        String requestType;

        switch (product.getListingType().toUpperCase()) {
            case "SALE":
                requestType = "PURCHASE";
                break;
            case "DONATION":
                requestType = "DONATION";
                break;
            case "EXCHANGE":
                requestType = "EXCHANGE";
                break;
            default:
                throw new RuntimeException("Invalid product listing type");
        }

        boolean alreadyRequested =
                requestRepository.existsByProduct_IdAndRequester_IdAndRequestTypeAndRequestStatus(
                        productId, requester.getId(), requestType, "PENDING");

        if (alreadyRequested) {
            throw new RuntimeException(
                    "You already have a pending request for this product");
        }

        ProductRequest request = new ProductRequest();
        request.setProduct(product);
        request.setRequester(requester);
        request.setRequestType(requestType);
        request.setMessage(message);
        request.setRequestStatus("PENDING");

        return requestRepository.save(request);
    }

    public List<ProductRequest> getMyRequests(Long userId) {
        return requestRepository.findByRequesterId(userId);
    }

    public List<ProductRequest> getReceivedRequests(Long sellerId) {
        return requestRepository.findByProductSellerId(sellerId);
    }
    @Transactional
    public void updateRequestStatus(
            Long requestId, String sellerEmail, String newStatus) {

        AppUser seller = userRepository.findByEmail(sellerEmail)
                .orElseThrow(() -> new RuntimeException("Seller not found"));

        ProductRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        Product product = request.getProduct();

        if (!product.getSeller().getId().equals(seller.getId())) {
            throw new RuntimeException("You are not authorized to update this request");
        }

        if (!"PENDING".equals(request.getRequestStatus())) {
            throw new RuntimeException("This request has already been processed");
        }

        if ("ACCEPTED".equalsIgnoreCase(newStatus)) {

            if (!"AVAILABLE".equalsIgnoreCase(product.getStatus())) {
                throw new RuntimeException("This product is no longer available");
            }

            request.setRequestStatus("ACCEPTED");
            product.setStatus("RESERVED");

            List<ProductRequest> otherRequests =
                    requestRepository.findByProduct_IdAndRequestStatus(
                            product.getId(), "PENDING");

            for (ProductRequest other : otherRequests) {
                if (!other.getId().equals(request.getId())) {
                    other.setRequestStatus("REJECTED");
                }
            }

            requestRepository.saveAll(otherRequests);
            productRepository.save(product);
            requestRepository.save(request);

        } else if ("REJECTED".equalsIgnoreCase(newStatus)) {

            request.setRequestStatus("REJECTED");
            requestRepository.save(request);

        } else {
            throw new RuntimeException("Invalid request status");
        }
    }
    @Transactional
    public void markProductCompleted(Long productId, String sellerEmail) {

        AppUser seller = userRepository.findByEmail(sellerEmail)
                .orElseThrow(() -> new RuntimeException("Seller not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!product.getSeller().getId().equals(seller.getId())) {
            throw new RuntimeException("You are not authorized to update this product");
        }

        if (!"RESERVED".equalsIgnoreCase(product.getStatus())) {
            throw new RuntimeException("Only reserved products can be completed");
        }

        product.setStatus("COMPLETED");
        productRepository.save(product);
    }
    @Transactional
    public void updateRequestStatusByAdmin(Long requestId, String newStatus) {

        ProductRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        Product product = request.getProduct();

        if (!"PENDING".equalsIgnoreCase(request.getRequestStatus())) {
            throw new RuntimeException("This request has already been processed");
        }

        if ("ACCEPTED".equalsIgnoreCase(newStatus)) {

            if (!"AVAILABLE".equalsIgnoreCase(product.getStatus())) {
                throw new RuntimeException("This product is no longer available");
            }

            request.setRequestStatus("ACCEPTED");
            product.setStatus("RESERVED");

            List<ProductRequest> otherRequests =
                    requestRepository.findByProduct_IdAndRequestStatus(
                            product.getId(), "PENDING");

            for (ProductRequest other : otherRequests) {
                if (!other.getId().equals(request.getId())) {
                    other.setRequestStatus("REJECTED");
                }
            }

            requestRepository.saveAll(otherRequests);
            productRepository.save(product);
            requestRepository.save(request);

        } else if ("REJECTED".equalsIgnoreCase(newStatus)) {

            request.setRequestStatus("REJECTED");
            requestRepository.save(request);

        } else {
            throw new RuntimeException("Invalid request status");
        }
    }
}