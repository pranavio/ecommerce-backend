package com.pranav.ecommers.userCart.controller;

import com.pranav.ecommers.userCart.DTO.CartItemRequest;
import com.pranav.ecommers.userCart.DTO.CartItemResponse;
import com.pranav.ecommers.userCart.entity.CartItem;
import com.pranav.ecommers.userCart.service.CartService;
//import com.pranav.ecommers.userCart.service.cartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;

    @PostMapping
    public ResponseEntity<String> addToCart(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody CartItemRequest request
    ) {
        String userEmail = userDetails.getUsername();
        if(!cartService.addToCart(userEmail, request)){
            return ResponseEntity.badRequest().body("Product Out of Stock or User not found or Product not found");
        }
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/items/{productID}")
    public ResponseEntity<Void> removeFromCart(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String productID
    ) {
        String userEmail = userDetails.getUsername();
        boolean deleteted =
                cartService.deleteItemFromCart(userEmail, Long.valueOf(productID));
        return
                deleteted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }


    @GetMapping
    public ResponseEntity<List< CartItemResponse>> getCartItems(
            @AuthenticationPrincipal UserDetails userDetails) {

        String userEmail = userDetails.getUsername();
        List<CartItemResponse> cartItems =
                cartService.getCart(userEmail)
                        .stream()
                        .map(CartItemResponse::new)
                        .toList();

        return ResponseEntity.ok(cartItems);
    }

}
