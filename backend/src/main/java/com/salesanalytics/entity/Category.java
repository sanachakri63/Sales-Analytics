package com.salesanalytics.entity;

import jakarta.persistence.*;

/** Maps the "categories" table: one row per Category + Sub-Category pair. */
@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Integer categoryId;

    @Column(name = "category_name", nullable = false, length = 50)
    private String categoryName;

    @Column(name = "sub_category", nullable = false, length = 50)
    private String subCategory;

    protected Category() { }

    public Integer getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public String getSubCategory() { return subCategory; }
}
