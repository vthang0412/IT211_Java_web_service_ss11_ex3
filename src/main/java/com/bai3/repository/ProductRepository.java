package com.bai3.repository;

import com.bai3.entity.Product;

import java.util.Optional;

public interface ProductRepository {

    Optional<Product> findById(String productId);
}
