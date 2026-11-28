package com.salesanalytics.entity;

import jakarta.persistence.*;

/**
 * Maps the "products" table.
 * productKey is our own surrogate key; productId is the original Superstore ID.
 */
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_key")
    private Integer productKey;

    @Column(name = "product_id", nullable = false, length = 30)
    private String productId;

    @Column(name = "product_name", nullable = false, length = 255)
    private String productName;

    /** Many products belong to one category (foreign key category_id). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id")
    private Category category;

    protected Product() { }

    public Integer getProductKey() { return productKey; }
    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public Category getCategory() { return category; }
}
