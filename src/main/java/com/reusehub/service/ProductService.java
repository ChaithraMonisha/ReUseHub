package com.reusehub.service;

import com.reusehub.entity.AppUser;
import com.reusehub.entity.Category;
import com.reusehub.entity.Product;
import com.reusehub.repository.AppUserRepository;
import com.reusehub.repository.CategoryRepository;
import com.reusehub.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final AppUserRepository appUserRepository;

    public ProductService(ProductRepository productRepository,
                          CategoryRepository categoryRepository,
                          AppUserRepository appUserRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.appUserRepository = appUserRepository;
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Transactional
    public Product addProduct(Product product, String sellerEmail,
                              Long categoryId) {

        AppUser seller = appUserRepository.findByEmail(sellerEmail)
                .orElseThrow(() ->
                        new RuntimeException("Seller not found"));

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new RuntimeException("Category not found"));

        if (product.getProductName() == null ||
                product.getProductName().isBlank()) {
            throw new IllegalArgumentException("Product name is required");
        }

        if (product.getListingType() == null ||
                !List.of("SALE", "EXCHANGE", "DONATION")
                        .contains(product.getListingType())) {
            throw new IllegalArgumentException("Invalid listing type");
        }

        if (product.getProductCondition() == null ||
                !List.of("NEW", "LIKE_NEW", "GOOD", "FAIR")
                        .contains(product.getProductCondition())) {
            throw new IllegalArgumentException("Invalid product condition");
        }

        if ("SALE".equals(product.getListingType())) {
            if (product.getPrice() == null ||
                    product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Enter a valid price for sale");
            }
        } else {
            product.setPrice(BigDecimal.ZERO);
        }

        product.setSeller(seller);
        product.setCategory(category);
        product.setStatus("AVAILABLE");

        return productRepository.save(product);

    }public List<Product> getProductsBySeller(String sellerEmail) {

            AppUser seller = appUserRepository.findByEmail(sellerEmail)
                    .orElseThrow(() ->
                            new RuntimeException("Seller not found"));

            return productRepository.findBySellerId(seller.getId());

    }
    public List<Product> getAllAvailableProducts() {
        return productRepository.findByStatus("AVAILABLE");
    }
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Product not found"));
    }
}