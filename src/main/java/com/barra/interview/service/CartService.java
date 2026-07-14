package com.barra.interview.service;

import com.barra.interview.domain.Cart;
import com.barra.interview.domain.CartItem;
import com.barra.interview.domain.CartStatus;
import com.barra.interview.domain.Product;
import com.barra.interview.exception.BusinessRuleException;
import com.barra.interview.exception.ResourceNotFoundException;
import com.barra.interview.repository.CartRepository;
import com.barra.interview.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository, ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public Cart createCart() {
        return cartRepository.save(new Cart());
    }

    @Transactional(readOnly = true)
    public Cart getCart(Long cartId) {
        return cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart " + cartId + " not found"));
    }

    @Transactional
    public Cart addItem(Long cartId, Long productId, int quantity) {
        Cart cart = getActiveCart(cartId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product " + productId + " not found"));

        int alreadyInCart = cart.findItemForProduct(product)
                .map(CartItem::getQuantity)
                .orElse(0);
        if (alreadyInCart + quantity > product.getStock()) {
            throw new BusinessRuleException(
                    "Not enough stock for product " + productId + ": requested "
                            + (alreadyInCart + quantity) + ", available " + product.getStock());
        }

        cart.addItem(product, quantity);
        return cartRepository.save(cart);
    }

    @Transactional
    public Cart updateItemQuantity(Long cartId, Long itemId, int quantity) {
        Cart cart = getActiveCart(cartId);
        CartItem item = cart.findItem(itemId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Item " + itemId + " not found in cart " + cartId));

        if (quantity > item.getProduct().getStock()) {
            throw new BusinessRuleException(
                    "Not enough stock for product " + item.getProduct().getId()
                            + ": requested " + quantity + ", available " + item.getProduct().getStock());
        }

        item.setQuantity(quantity);
        return cartRepository.save(cart);
    }

    @Transactional
    public Cart removeItem(Long cartId, Long itemId) {
        Cart cart = getActiveCart(cartId);
        CartItem item = cart.findItem(itemId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Item " + itemId + " not found in cart " + cartId));
        cart.removeItem(item);
        return cartRepository.save(cart);
    }

    @Transactional
    public Cart checkout(Long cartId) {
        Cart cart = getActiveCart(cartId);
        if (cart.getItems().isEmpty()) {
            throw new BusinessRuleException("Cannot checkout an empty cart");
        }

        for (CartItem item : cart.getItems()) {
            Product product = item.getProduct();
            if (item.getQuantity() > product.getStock()) {
                throw new BusinessRuleException(
                        "Not enough stock for product " + product.getId()
                                + " during checkout: requested " + item.getQuantity()
                                + ", available " + product.getStock());
            }
            product.setStock(product.getStock() - item.getQuantity());
        }

        cart.markCheckedOut();
        return cartRepository.save(cart);
    }

    private Cart getActiveCart(Long cartId) {
        Cart cart = getCart(cartId);
        if (cart.getStatus() != CartStatus.ACTIVE) {
            throw new BusinessRuleException("Cart " + cartId + " is not active");
        }
        return cart;
    }
}
