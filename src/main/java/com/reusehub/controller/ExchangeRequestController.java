package com.reusehub.controller;

import com.reusehub.service.ExchangeRequestService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/exchange")
public class ExchangeRequestController {

    private final ExchangeRequestService exchangeService;

    public ExchangeRequestController(ExchangeRequestService exchangeService) {
        this.exchangeService = exchangeService;
    }

    @PostMapping("/send/{productId}")
    public String sendRequest(
            @PathVariable Long productId,
            @RequestParam String message,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            exchangeService.sendRequest(
                    authentication.getName(), productId, message);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Exchange request sent successfully!");

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/products/" + productId;
    }

    @GetMapping("/my-requests")
    public String myRequests(Authentication authentication, Model model) {

        model.addAttribute("requests",
                exchangeService.getMyRequests(authentication.getName()));

        return "my-exchange-requests";
    }

    @GetMapping("/received")
    public String receivedRequests(Authentication authentication, Model model) {

        model.addAttribute("requests",
                exchangeService.getReceivedRequests(authentication.getName()));

        return "received-exchange-requests";
    }

    // SELLER: ACCEPT OR REJECT REQUEST

    @PostMapping("/update/{requestId}")
    public String updateStatus(
            @PathVariable Long requestId,
            @RequestParam String status,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            exchangeService.updateRequestStatus(
                    requestId, authentication.getName(), status);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Exchange request updated successfully!");

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/exchange/received";
    }

    // ADMIN: ACCEPT OR REJECT REQUEST

    @PostMapping("/admin/update/{requestId}")
    public String adminUpdateStatus(
            @PathVariable Long requestId,
            @RequestParam String status,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        boolean isAdmin = authentication != null &&
                authentication.getAuthorities().stream()
                        .anyMatch(authority ->
                                authority.getAuthority().equals("ROLE_ADMIN") ||
                                        authority.getAuthority().equals("ADMIN"));

        if (!isAdmin) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "You are not authorized to manage requests.");

            return "redirect:/dashboard";
        }

        try {
            exchangeService.updateRequestStatusByAdmin(requestId, status);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Exchange request status updated successfully!");

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/admin/dashboard#requests";
    }
}