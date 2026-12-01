package com.reusehub.service;

import com.reusehub.entity.AppUser;
import com.reusehub.entity.Product;
import com.reusehub.entity.Wishlist;
import com.reusehub.repository.AppUserRepository;
import com.reusehub.repository.ProductRepository;
import com.reusehub.repository.WishlistRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final AppUserRepository userRepository;
    private final ProductRepository productRepository;

    public WishlistService(
            WishlistRepository wishlistRepository,
            AppUserRepository userRepository,
            ProductRepository productRepository) {
        this.wishlistRepository = wishlistRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    public boolean addToWishlist(String email, Long productId) {

        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // Do not add the same product twice
        if (wishlistRepository.existsByUser_IdAndProduct_Id(
                user.getId(), productId)) {
            return false;
        }

        Wishlist wishlist = new Wishlist();
        wishlist.setUser(user);
        wishlist.setProduct(product);

        wishlistRepository.save(wishlist);
        return true;
    }

    public List<Wishlist> getMyWishlist(String email) {

        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return wishlistRepository.findByUser_Id(user.getId());
    }

    public void removeFromWishlist(String email, Long wishlistId) {

        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Wishlist wishlist = wishlistRepository.findById(wishlistId)
                .orElseThrow(() -> new RuntimeException("Wishlist item not found"));

        if (!wishlist.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You cannot remove another user's wishlist item");
        }

        wishlistRepository.delete(wishlist);
    }
}