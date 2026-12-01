package com.reusehub.controller;

import com.reusehub.entity.AppUser;
import com.reusehub.repository.AppUserRepository;
import com.reusehub.service.ProductRequestService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/product-requests")
public class ProductRequestController {

    private final ProductRequestService requestService;
    private final AppUserRepository userRepository;

    public ProductRequestController(
            ProductRequestService requestService,
            AppUserRepository userRepository) {
        this.requestService = requestService;
        this.userRepository = userRepository;
    }

    @PostMapping("/send/{productId}")
    public String sendRequest(
            @PathVariable Long productId,
            @RequestParam(required = false) String message,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {
            if (principal == null) {
                return "redirect:/login";
            }

            requestService.sendRequest(
                    principal.getName(), productId, message);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Your request has been sent successfully!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/products/" + productId;
    }

    @GetMapping("/received")
    public String receivedRequests(
            Principal principal, Model model) {

        if (principal == null) {
            return "redirect:/login";
        }

        AppUser seller = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Seller not found"));

        model.addAttribute("requests",
                requestService.getReceivedRequests(seller.getId()));

        return "received-exchange-requests";
    }

    @GetMapping("/my-requests")
    public String myRequests(
            Principal principal, Model model) {

        if (principal == null) {
            return "redirect:/login";
        }

        AppUser requester = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        model.addAttribute("requests",
                requestService.getMyRequests(requester.getId()));

        return "my-product-requests";
    }

    @PostMapping("/update/{requestId}")
    public String updateRequest(
            @PathVariable Long requestId,
            @RequestParam String status,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        if (principal == null) {
            return "redirect:/login";
        }

        try {
            requestService.updateRequestStatus(
                    requestId, principal.getName(), status);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Request updated successfully!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/product-requests/received";
    }

    @PostMapping("/complete/{productId}")
    public String completeProduct(
            @PathVariable Long productId,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        if (principal == null) {
            return "redirect:/login";
        }

        try {
            requestService.markProductCompleted(
                    productId, principal.getName());

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Product marked as completed!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/products/my-listings";
    }
    @PostMapping("/admin/update/{requestId}")
    public String updateRequestStatusByAdmin(
            @PathVariable Long requestId,
            @RequestParam String status,
            Principal principal) {

        AppUser admin = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!"ADMIN".equalsIgnoreCase(admin.getRole())) {
            throw new RuntimeException("Access denied");
        }

        requestService.updateRequestStatusByAdmin(requestId, status);

        return "redirect:/admin/dashboard#requests";
    }
}