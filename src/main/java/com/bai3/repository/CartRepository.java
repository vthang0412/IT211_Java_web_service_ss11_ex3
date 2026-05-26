package com.bai3.repository;

import com.bai3.entity.ShoppingCart;

import java.util.Optional;

public interface CartRepository {

    Optional<ShoppingCart> findByUserId(String userId);

    ShoppingCart save(ShoppingCart cart);
}
