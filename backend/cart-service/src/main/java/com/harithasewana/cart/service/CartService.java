
package com.harithasewana.cart.service;

import com.harithasewana.cart.dto.request.AddCartItemRequest;
import com.harithasewana.cart.dto.request.CreateCartRequest;
import com.harithasewana.cart.dto.request.UpdateCartItemRequest;
import com.harithasewana.cart.dto.response.CartResponse;
import com.harithasewana.cart.entity.Cart;
import com.harithasewana.cart.entity.CartItem;
import com.harithasewana.cart.exception.ResourceAlreadyExistsException;
import com.harithasewana.cart.mapper.CartMapper;
import com.harithasewana.cart.repository.CartItemRepository;
import com.harithasewana.cart.repository.CartRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.harithasewana.cart.exception.ResourceNotFoundException;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final CartMapper cartMapper;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            CartMapper cartMapper
    ) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.cartMapper = cartMapper;
    }


    public CartResponse createCart(CreateCartRequest request) {

        // Check whether the customer already has a cart
        if (cartRepository.existsByCustomerId(request.getCustomerId())) {
            throw new ResourceAlreadyExistsException(
                    "Cart already exists for this customer"
            );
        }

        // Create a new Cart entity
        Cart cart = new Cart();
        cart.setCustomerId(request.getCustomerId());
        cart.setItems(new ArrayList<>());

        // Save the cart to the database
        Cart savedCart = cartRepository.save(cart);

        // Convert the entity into a response DTO
        return cartMapper.toCartResponse(savedCart);
    }


    @Transactional(readOnly = true)
    public CartResponse getCartByCustomerId(Long customerId) {

        // Find the customer's cart
        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cart not found for customer ID: " + customerId
                ));

        // Convert Cart entity into response DTO
        return cartMapper.toCartResponse(cart);
    }


    public CartResponse addItemToCart(
            Long customerId,
            AddCartItemRequest request
    ) {

        // Find the customer's cart
        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cart not found for customer ID: " + customerId
                ));

        // Check whether the product already exists in the cart
        CartItem cartItem = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), request.getProductId())
                .orElse(null);

        if (cartItem != null) {

            // Increase the existing item's quantity
            cartItem.setQuantity(
                    cartItem.getQuantity() + request.getQuantity()
            );

        } else {

            // Create a new cart item
            cartItem = new CartItem();
            cartItem.setCart(cart);
            cartItem.setProductId(request.getProductId());
            cartItem.setQuantity(request.getQuantity());

            cart.getItems().add(cartItem);
        }

        // Save the updated cart
        Cart savedCart = cartRepository.save(cart);

        return cartMapper.toCartResponse(savedCart);
    }


    public CartResponse updateCartItemQuantity(
            Long customerId,
            Long productId,
            UpdateCartItemRequest request
    ) {

        // Find the customer's cart
        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cart not found for customer ID: " + customerId
                ));

        // Find the requested product inside the cart
        CartItem cartItem = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found in cart: " + productId
                ));

        // Update the quantity
        cartItem.setQuantity(request.getQuantity());

        // Save the updated cart item
        cartItemRepository.save(cartItem);

        return cartMapper.toCartResponse(cart);
    }

    public CartResponse removeItemFromCart(Long customerId, Long productId) {

        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cart not found for customer ID: " + customerId
                ));

        CartItem cartItem = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found in cart: " + productId
                ));

        cart.getItems().remove(cartItem);

        cartRepository.save(cart);

        return cartMapper.toCartResponse(cart);
    }


    public CartResponse clearCart(Long customerId) {

        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cart not found for customer ID: " + customerId
                ));

        cart.getItems().clear();

        Cart savedCart = cartRepository.save(cart);

        return cartMapper.toCartResponse(savedCart);
    }

}


