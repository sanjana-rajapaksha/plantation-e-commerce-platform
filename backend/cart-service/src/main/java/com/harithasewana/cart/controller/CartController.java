package com.harithasewana.cart.controller;

import com.harithasewana.cart.dto.request.AddCartItemRequest;
import com.harithasewana.cart.dto.request.CreateCartRequest;
import com.harithasewana.cart.dto.request.UpdateCartItemRequest;
import com.harithasewana.cart.dto.response.CartResponse;
import com.harithasewana.cart.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/carts")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // Create a new cart
    @PostMapping
    public ResponseEntity<CartResponse> createCart(
            @Valid @RequestBody CreateCartRequest request
    ) {
        CartResponse response = cartService.createCart(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get cart by customer ID
    @GetMapping("/{customerId}")
    public ResponseEntity<CartResponse> getCart(
            @PathVariable Long customerId
    ) {
        return ResponseEntity.ok(
                cartService.getCartByCustomerId(customerId)
        );
    }

    // Add an item to cart
    @PostMapping("/{customerId}/items")
    public ResponseEntity<CartResponse> addItem(
            @PathVariable Long customerId,
            @Valid @RequestBody AddCartItemRequest request
    ) {
        return ResponseEntity.ok(
                cartService.addItemToCart(customerId, request)
        );
    }

    // Update cart item quantity
    @PutMapping("/{customerId}/items/{productId}")
    public ResponseEntity<CartResponse> updateItemQuantity(
            @PathVariable Long customerId,
            @PathVariable Long productId,
            @Valid @RequestBody UpdateCartItemRequest request
    ) {
        return ResponseEntity.ok(
                cartService.updateCartItemQuantity(
                        customerId, productId, request
                )
        );
    }

    // Remove a specific item
    @DeleteMapping("/{customerId}/items/{productId}")
    public ResponseEntity<CartResponse> removeItem(
            @PathVariable Long customerId,
            @PathVariable Long productId
    ) {
        return ResponseEntity.ok(
                cartService.removeItemFromCart(customerId, productId)
        );
    }

    // Clear the entire cart
    @DeleteMapping("/{customerId}/items")
    public ResponseEntity<CartResponse> clearCart(
            @PathVariable Long customerId
    ) {
        return ResponseEntity.ok(
                cartService.clearCart(customerId)
        );
    }
}
