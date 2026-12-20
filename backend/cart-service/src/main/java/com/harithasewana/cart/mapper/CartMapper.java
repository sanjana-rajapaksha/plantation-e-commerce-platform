package com.harithasewana.cart.mapper;

import com.harithasewana.cart.dto.response.CartItemResponse;
import com.harithasewana.cart.dto.response.CartResponse;
import com.harithasewana.cart.entity.Cart;
import com.harithasewana.cart.entity.CartItem;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CartMapper {

    public CartResponse toCartResponse(Cart cart) {

        CartResponse response = new CartResponse();

        response.setId(cart.getId());
        response.setCustomerId(cart.getCustomerId());

        List<CartItemResponse> items = cart.getItems()
                .stream()
                .map(this::toCartItemResponse)
                .toList();

        response.setItems(items);
        response.setCreatedAt(cart.getCreatedAt());
        response.setUpdatedAt(cart.getUpdatedAt());

        return response;
    }

    public CartItemResponse toCartItemResponse(CartItem cartItem) {

        CartItemResponse response = new CartItemResponse();

        response.setId(cartItem.getId());
        response.setProductId(cartItem.getProductId());
        response.setQuantity(cartItem.getQuantity());

        return response;
    }
}
