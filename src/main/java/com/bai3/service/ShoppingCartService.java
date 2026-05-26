package com.bai3.service;

import com.bai3.entity.CartItem;
import com.bai3.entity.Product;
import com.bai3.entity.ShoppingCart;
import com.bai3.repository.CartRepository;
import com.bai3.repository.ProductRepository;

import java.util.ArrayList;
import java.util.Optional;

public class ShoppingCartService {

    private final ProductRepository productRepository;

    private final CartRepository cartRepository;

    public ShoppingCartService(
            ProductRepository productRepository,
            CartRepository cartRepository) {

        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
    }

    public void addProductToCart(String userId,
                                 String productId,
                                 int quantity) {

        if (quantity <= 0) {

            throw new IllegalArgumentException(
                    "Số lượng phải lớn hơn 0");
        }


        Product product =
                productRepository.findById(productId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Không tìm thấy sản phẩm"));

        if (quantity > product.getStockQuantity()) {

            throw new IllegalStateException(
                    "Không đủ tồn kho");
        }

        ShoppingCart cart =
                cartRepository.findByUserId(userId)
                        .orElseGet(() ->
                                new ShoppingCart(
                                        userId,
                                        new ArrayList<>()));

        CartItem item =
                new CartItem(product, quantity);

        cart.getItems().add(item);


        cartRepository.save(cart);
    }

    public void updateProductQuantity(
            String userId,
            String productId,
            int newQuantity) {

        if (newQuantity <= 0) {

            throw new IllegalArgumentException(
                    "Số lượng phải lớn hơn 0");
        }

        Product product =
                productRepository.findById(productId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Không tìm thấy sản phẩm"));

        if (newQuantity > product.getStockQuantity()) {

            throw new IllegalStateException(
                    "Không đủ tồn kho");
        }

        ShoppingCart cart =
                cartRepository.findByUserId(userId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Không tìm thấy giỏ hàng"));

        for (CartItem item : cart.getItems()) {

            if (item.getProduct()
                    .getId()
                    .equals(productId)) {

                item.setQuantity(newQuantity);
            }
        }

        cartRepository.save(cart);
    }

    public void removeProductFromCart(
            String userId,
            String productId) {

        ShoppingCart cart =
                cartRepository.findByUserId(userId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Không tìm thấy giỏ hàng"));

        cart.getItems().removeIf(item ->
                item.getProduct()
                        .getId()
                        .equals(productId));

        cartRepository.save(cart);
    }
}
