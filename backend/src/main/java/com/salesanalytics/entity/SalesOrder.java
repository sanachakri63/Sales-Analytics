package com.salesanalytics.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * Maps the "orders" table. Called SalesOrder because ORDER is a reserved SQL word
 * and "Order" would be confusing next to ORDER BY.
 */
@Entity
@Table(name = "orders")
public class SalesOrder {

    @Id
    @Column(name = "order_id", length = 20)
    private String orderId;

    @Column(name = "order_date", nullable = false)
    private LocalDate orderDate;

    @Column(name = "ship_date", nullable = false)
    private LocalDate shipDate;

    @Column(name = "ship_mode", nullable = false, length = 30)
    private String shipMode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "country", nullable = false, length = 50)
    private String country;

    @Column(name = "city", nullable = false, length = 100)
    private String city;

    @Column(name = "state", nullable = false, length = 50)
    private String state;

    @Column(name = "postal_code", length = 10)
    private String postalCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "region_id")
    private Region region;

    protected SalesOrder() { }

    public String getOrderId() { return orderId; }
    public LocalDate getOrderDate() { return orderDate; }
    public LocalDate getShipDate() { return shipDate; }
    public String getShipMode() { return shipMode; }
    public Customer getCustomer() { return customer; }
    public String getCountry() { return country; }
    public String getCity() { return city; }
    public String getState() { return state; }
    public String getPostalCode() { return postalCode; }
    public Region getRegion() { return region; }
}
