package com.reusehub.controller;

import com.reusehub.service.WishlistService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @PostMapping("/add/{productId}")
    public String addToWishlist(@PathVariable Long productId,
                                Authentication authentication) {
        wishlistService.addToWishlist(authentication.getName(), productId);
        return "redirect:/wishlist";
    }

    @GetMapping
    public String viewWishlist(Authentication authentication, Model model) {
        model.addAttribute("wishlist",
                wishlistService.getMyWishlist(authentication.getName()));
        return "wishlist";
    }

    @PostMapping("/remove/{wishlistId}")
    public String removeFromWishlist(@PathVariable Long wishlistId,
                                     Authentication authentication) {
        wishlistService.removeFromWishlist(authentication.getName(), wishlistId);
        return "redirect:/wishlist";
    }
}