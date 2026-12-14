package com.gabriel.SpringEcom.controller;

import com.gabriel.SpringEcom.dto.CartDTO.CartItemRequestDTO;
import com.gabriel.SpringEcom.dto.CartDTO.CartResponseDTO;
import com.gabriel.SpringEcom.security.UserPrincipal;
import com.gabriel.SpringEcom.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<CartResponseDTO> getCart(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        CartResponseDTO response = cartService.getCart(
                userPrincipal.getUserId(), userPrincipal.getDisplayName(), userPrincipal.getEmail());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/add")
    public ResponseEntity<CartResponseDTO> addProductToCart(@RequestBody @Valid CartItemRequestDTO request, @AuthenticationPrincipal UserPrincipal userPrincipal) {
        CartResponseDTO updatedCart = cartService.addProduct(
                request, userPrincipal.getUserId(), userPrincipal.getDisplayName(), userPrincipal.getEmail());
        return ResponseEntity.ok(updatedCart);
    }

    @DeleteMapping("/item/{productId}")
    public ResponseEntity<Void> removeItemFromCart(@PathVariable Long productId, @AuthenticationPrincipal UserPrincipal userPrincipal) {
        cartService.removeItemFromCart(productId, userPrincipal.getUserId());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/items")
    public ResponseEntity<Void> clearCart(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        cartService.clearCart(userPrincipal.getUserId());
        return ResponseEntity.noContent().build();
    }

}
