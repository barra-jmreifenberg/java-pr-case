package com.barra.interview.service;

import com.barra.interview.domain.Cart;
import com.barra.interview.domain.CartStatus;
import com.barra.interview.domain.Product;
import com.barra.interview.exception.BusinessRuleException;
import com.barra.interview.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
class CartServiceTest {

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductRepository productRepository;

    @Test
    void addingSameProductTwiceMergesQuantities() {
        Product product = productService.create(
                new Product("Widget", "A widget", new BigDecimal("10.00"), 100));

        Cart cart = cartService.createCart();
        cartService.addItem(cart.getId(), product.getId(), 2);
        Cart updated = cartService.addItem(cart.getId(), product.getId(), 3);

        assertEquals(1, updated.getItems().size());
        assertEquals(5, updated.getItems().get(0).getQuantity());
        assertEquals(new BigDecimal("50.00"), updated.getTotal());
    }

    @Test
    void addingMoreThanStockIsRejected() {
        Product product = productService.create(
                new Product("Scarce", "Limited stock", new BigDecimal("5.00"), 3));
        Cart cart = cartService.createCart();

        assertThrows(BusinessRuleException.class,
                () -> cartService.addItem(cart.getId(), product.getId(), 4));
    }

    @Test
    void checkoutDecrementsStockAndMarksCartCheckedOut() {
        Product product = productService.create(
                new Product("Gadget", "A gadget", new BigDecimal("20.00"), 10));
        Cart cart = cartService.createCart();
        cartService.addItem(cart.getId(), product.getId(), 4);

        Cart checkedOut = cartService.checkout(cart.getId());

        assertEquals(CartStatus.CHECKED_OUT, checkedOut.getStatus());
        assertEquals(6, productRepository.findById(product.getId()).orElseThrow().getStock());
    }

    @Test
    void checkoutEmptyCartIsRejected() {
        Cart cart = cartService.createCart();
        assertThrows(BusinessRuleException.class, () -> cartService.checkout(cart.getId()));
    }

    @Test
    void cannotModifyCheckedOutCart() {
        Product product = productService.create(
                new Product("Thing", "A thing", new BigDecimal("1.00"), 10));
        Cart cart = cartService.createCart();
        cartService.addItem(cart.getId(), product.getId(), 1);
        cartService.checkout(cart.getId());

        assertThrows(BusinessRuleException.class,
                () -> cartService.addItem(cart.getId(), product.getId(), 1));
    }
}
