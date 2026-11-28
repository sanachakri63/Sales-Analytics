package com.salesanalytics.entity;

import jakarta.persistence.*;

/** Maps the "customers" table. The primary key is the original Customer ID. */
@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @Column(name = "customer_id", length = 20)
    private String customerId;

    @Column(name = "customer_name", nullable = false, length = 100)
    private String customerName;

    @Column(name = "segment", nullable = false, length = 30)
    private String segment;

    protected Customer() { }

    public String getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public String getSegment() { return segment; }
}
