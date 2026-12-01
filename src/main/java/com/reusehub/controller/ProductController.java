package com.reusehub.controller;

import com.reusehub.entity.Product;
import com.reusehub.service.ProductService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Display Add Product page
    @GetMapping("/new")
    public String showAddProductPage(Model model) {

        model.addAttribute("product", new Product());
        model.addAttribute("categories",
                productService.getAllCategories());

        return "add-product";
    }

    // Save new product
    @PostMapping("/save")
    public String saveProduct(
            @ModelAttribute Product product,
            @RequestParam("categoryId") Long categoryId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            productService.addProduct(
                    product,
                    authentication.getName(),
                    categoryId
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Your product has been listed successfully!"
            );

            return "redirect:/products/my-listings";

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );

            return "redirect:/products/new";
        }
    }
    @GetMapping("/my-listings")
    public String myListings(
            Authentication authentication,
            Model model) {

        model.addAttribute("products",
                productService.getProductsBySeller(
                        authentication.getName()));

        return "my-listings";
    }
    @GetMapping("/{id}")
    public String viewProduct(@PathVariable Long id, Model model) {

        Product product = productService.getProductById(id);

        model.addAttribute("product", product);

        return "product-details";
    }
}