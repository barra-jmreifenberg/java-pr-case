package com.barra.interview.web;

import com.barra.interview.service.CartService;
import com.barra.interview.web.dto.AddItemRequest;
import com.barra.interview.web.dto.CartResponse;
import com.barra.interview.web.dto.UpdateItemRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/carts")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CartResponse create() {
        return CartResponse.from(cartService.createCart());
    }

    @GetMapping("/{cartId}")
    public CartResponse get(@PathVariable Long cartId) {
        return CartResponse.from(cartService.getCart(cartId));
    }

    @PostMapping("/{cartId}/items")
    public CartResponse addItem(@PathVariable Long cartId,
                                @Valid @RequestBody AddItemRequest request) {
        return CartResponse.from(
                cartService.addItem(cartId, request.productId(), request.quantity()));
    }

    @PutMapping("/{cartId}/items/{itemId}")
    public CartResponse updateItem(@PathVariable Long cartId,
                                   @PathVariable Long itemId,
                                   @Valid @RequestBody UpdateItemRequest request) {
        return CartResponse.from(
                cartService.updateItemQuantity(cartId, itemId, request.quantity()));
    }

    @DeleteMapping("/{cartId}/items/{itemId}")
    public CartResponse removeItem(@PathVariable Long cartId, @PathVariable Long itemId) {
        return CartResponse.from(cartService.removeItem(cartId, itemId));
    }

    @PostMapping("/{cartId}/checkout")
    public CartResponse checkout(@PathVariable Long cartId) {
        return CartResponse.from(cartService.checkout(cartId));
    }
}
