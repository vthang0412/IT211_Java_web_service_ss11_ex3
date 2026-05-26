package com.bai3.entity;

public class Product {

    private String id;

    private String name;

    private double price;

    private int stockQuantity;

    public Product(String id,
                   String name,
                   double price,
                   int stockQuantity) {

        this.id = id;
        this.name = name;
        this.price = price;
        this.stockQuantity = stockQuantity;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }
}
