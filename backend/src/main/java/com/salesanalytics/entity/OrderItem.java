package com.salesanalytics.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

/** Maps the "order_items" table: one row per line of the original CSV. */
@Entity
@Table(name = "order_items")
public class OrderItem {

    /** The original "Row ID" column from the CSV. */
    @Id
    @Column(name = "row_id")
    private Integer rowId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id")
    private SalesOrder order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_key")
    private Product product;

    @Column(name = "sales", nullable = false, precision = 12, scale = 4)
    private BigDecimal sales;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "discount", nullable = false, precision = 5, scale = 2)
    private BigDecimal discount;

    @Column(name = "profit", nullable = false, precision = 12, scale = 4)
    private BigDecimal profit;

    protected OrderItem() { }

    public Integer getRowId() { return rowId; }
    public SalesOrder getOrder() { return order; }
    public Product getProduct() { return product; }
    public BigDecimal getSales() { return sales; }
    public Integer getQuantity() { return quantity; }
    public BigDecimal getDiscount() { return discount; }
    public BigDecimal getProfit() { return profit; }
}
