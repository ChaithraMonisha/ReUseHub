package com.reusehub.controller;

import com.reusehub.entity.Category;
import com.reusehub.entity.Product;
import com.reusehub.entity.ProductRequest;
import com.reusehub.entity.ExchangeRequest;

import com.reusehub.repository.AppUserRepository;
import com.reusehub.repository.ProductRepository;
import com.reusehub.repository.CategoryRepository;
import com.reusehub.repository.ProductRequestRepository;
import com.reusehub.repository.ExchangeRequestRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AppUserRepository userRepository;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRequestRepository productRequestRepository;
    private final ExchangeRequestRepository exchangeRequestRepository;

    public AdminController(
            AppUserRepository userRepository,
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            ProductRequestRepository productRequestRepository,
            ExchangeRequestRepository exchangeRequestRepository) {

        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.productRequestRepository = productRequestRepository;
        this.exchangeRequestRepository = exchangeRequestRepository;
    }

    // ==============================
    // ADMIN DASHBOARD
    // ==============================

    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {

        List<Product> products = productRepository.findAll();

        List<ProductRequest> productRequests =
                productRequestRepository.findAll();

        List<ExchangeRequest> exchangeRequests =
                exchangeRequestRepository.findAll();

        var categories = categoryRepository.findAll();
        var users = userRepository.findAll();

        long totalRequests =
                productRequests.size() + exchangeRequests.size();

        long pendingRequests =
                productRequests.stream()
                        .filter(r -> "PENDING".equalsIgnoreCase(
                                r.getRequestStatus()))
                        .count()
                        +
                        exchangeRequests.stream()
                                .filter(r -> "PENDING".equalsIgnoreCase(
                                        r.getStatus()))
                                .count();

        long acceptedRequests =
                productRequests.stream()
                        .filter(r -> "ACCEPTED".equalsIgnoreCase(
                                r.getRequestStatus()))
                        .count()
                        +
                        exchangeRequests.stream()
                                .filter(r -> "ACCEPTED".equalsIgnoreCase(
                                        r.getStatus()))
                                .count();

        long rejectedRequests =
                productRequests.stream()
                        .filter(r -> "REJECTED".equalsIgnoreCase(
                                r.getRequestStatus()))
                        .count()
                        +
                        exchangeRequests.stream()
                                .filter(r -> "REJECTED".equalsIgnoreCase(
                                        r.getStatus()))
                                .count();

        model.addAttribute("totalUsers", userRepository.count());
        model.addAttribute("totalProducts", productRepository.count());
        model.addAttribute("totalCategories", categoryRepository.count());
        model.addAttribute("totalRequests", totalRequests);

        model.addAttribute("availableProducts",
                products.stream()
                        .filter(p -> "AVAILABLE".equalsIgnoreCase(p.getStatus()))
                        .count());

        model.addAttribute("soldProducts",
                products.stream()
                        .filter(p -> "SOLD".equalsIgnoreCase(p.getStatus()))
                        .count());

        model.addAttribute("hiddenProducts",
                products.stream()
                        .filter(p -> "HIDDEN".equalsIgnoreCase(p.getStatus()))
                        .count());

        model.addAttribute("pendingRequests", pendingRequests);
        model.addAttribute("acceptedRequests", acceptedRequests);
        model.addAttribute("rejectedRequests", rejectedRequests);

        // Category product statistics
        List<Map<String, Object>> categoryStats = new ArrayList<>();

        for (Category category : categories) {

            long productCount = products.stream()
                    .filter(p -> p.getCategory() != null
                            && p.getCategory().getId().equals(category.getId()))
                    .count();

            Map<String, Object> stats = new HashMap<>();

            stats.put("categoryName", category.getCategoryName());
            stats.put("productCount", productCount);

            categoryStats.add(stats);
        }

        model.addAttribute("categoryStats", categoryStats);

        model.addAttribute("products", products);
        model.addAttribute("users", users);
        model.addAttribute("categories", categories);

        // Both request collections for Admin Request Management
        model.addAttribute("productRequests", productRequests);
        model.addAttribute("exchangeRequests", exchangeRequests);

        // Keep old attribute for compatibility with existing admin.html
        model.addAttribute("requests", exchangeRequests);

        return "admin";
    }

    // ==============================
    // UPDATE PRODUCT STATUS
    // ==============================

    @PostMapping("/products/{id}/status")
    public String updateProductStatus(
            @PathVariable Long id,
            @RequestParam String status,
            RedirectAttributes redirectAttributes) {

        try {

            if (!List.of("AVAILABLE", "SOLD", "HIDDEN").contains(status)) {
                throw new RuntimeException("Invalid product status.");
            }

            Product product = productRepository.findById(id)
                    .orElseThrow(() ->
                            new RuntimeException("Product not found"));

            product.setStatus(status);
            productRepository.save(product);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Product status updated successfully!"
            );

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );
        }

        return "redirect:/admin/dashboard#products";
    }

    // ==============================
    // EDIT PRODUCT
    // ==============================

    @PostMapping("/products/{id}/update")
    public String updateProduct(
            @PathVariable Long id,
            @RequestParam String productName,
            @RequestParam(required = false) String description,
            @RequestParam Long categoryId,
            @RequestParam String productCondition,
            @RequestParam String listingType,
            @RequestParam(required = false) BigDecimal price,
            @RequestParam String location,
            @RequestParam(required = false) String imageUrl,
            @RequestParam String status,
            RedirectAttributes redirectAttributes) {

        try {

            Product product = productRepository.findById(id)
                    .orElseThrow(() ->
                            new RuntimeException("Product not found"));

            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() ->
                            new RuntimeException("Category not found"));

            if (productName == null || productName.trim().isEmpty()) {
                throw new RuntimeException("Product name is required.");
            }

            if (!List.of("NEW", "LIKE_NEW", "GOOD", "FAIR")
                    .contains(productCondition)) {
                throw new RuntimeException("Invalid product condition.");
            }

            if (!List.of("SALE", "EXCHANGE", "DONATION")
                    .contains(listingType)) {
                throw new RuntimeException("Invalid listing type.");
            }

            if (!List.of("AVAILABLE", "SOLD", "HIDDEN")
                    .contains(status)) {
                throw new RuntimeException("Invalid product status.");
            }

            if (location == null || location.trim().isEmpty()) {
                throw new RuntimeException("Product location is required.");
            }

            if ("SALE".equals(listingType)
                    && (price == null
                    || price.compareTo(BigDecimal.ZERO) <= 0)) {
                throw new RuntimeException("Enter a valid product price.");
            }

            product.setProductName(productName.trim());
            product.setDescription(description);
            product.setCategory(category);
            product.setProductCondition(productCondition);
            product.setListingType(listingType);
            product.setPrice("SALE".equals(listingType) ? price : null);
            product.setLocation(location.trim());
            product.setImageUrl(imageUrl);
            product.setStatus(status);

            productRepository.save(product);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Product updated successfully!"
            );

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );
        }

        return "redirect:/admin/dashboard#products";
    }

    // ==============================
    // ADD CATEGORY
    // ==============================

    @PostMapping("/categories/add")
    public String addCategory(
            @RequestParam String categoryName,
            @RequestParam String description,
            RedirectAttributes redirectAttributes) {

        String name = categoryName.trim();

        if (name.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Category name cannot be empty."
            );

            return "redirect:/admin/dashboard#categories";
        }

        boolean exists = categoryRepository.findAll()
                .stream()
                .anyMatch(c ->
                        c.getCategoryName().equalsIgnoreCase(name));

        if (exists) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Category already exists."
            );

            return "redirect:/admin/dashboard#categories";
        }

        Category category = new Category();

        category.setCategoryName(name);
        category.setDescription(description.trim());

        categoryRepository.save(category);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Category added successfully!"
        );

        return "redirect:/admin/dashboard#categories";
    }

    // ==============================
    // UPDATE CATEGORY
    // ==============================

    @PostMapping("/categories/{id}/update")
    public String updateCategory(
            @PathVariable Long id,
            @RequestParam String categoryName,
            @RequestParam String description,
            RedirectAttributes redirectAttributes) {

        String name = categoryName.trim();

        if (name.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Category name cannot be empty."
            );

            return "redirect:/admin/dashboard#categories";
        }

        boolean exists = categoryRepository.findAll()
                .stream()
                .anyMatch(c ->
                        !c.getId().equals(id)
                                && c.getCategoryName().equalsIgnoreCase(name));

        if (exists) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Another category already has this name."
            );

            return "redirect:/admin/dashboard#categories";
        }

        try {

            Category category = categoryRepository.findById(id)
                    .orElseThrow(() ->
                            new RuntimeException("Category not found"));

            category.setCategoryName(name);
            category.setDescription(description.trim());

            categoryRepository.save(category);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Category updated successfully!"
            );

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );
        }

        return "redirect:/admin/dashboard#categories";
    }

    // ==============================
    // DELETE CATEGORY
    // ==============================

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        if (productRepository.existsByCategory_Id(id)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Cannot delete this category because products are using it."
            );

            return "redirect:/admin/dashboard#categories";
        }

        categoryRepository.deleteById(id);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Category deleted successfully!"
        );

        return "redirect:/admin/dashboard#categories";
    }
}