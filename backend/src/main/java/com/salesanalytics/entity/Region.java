package com.salesanalytics.entity;

import jakarta.persistence.*;

/** Maps the "regions" table. One object = one row. */
@Entity
@Table(name = "regions")
public class Region {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "region_id")
    private Integer regionId;

    @Column(name = "region_name", nullable = false, length = 50)
    private String regionName;

    protected Region() { }

    public Integer getRegionId() { return regionId; }
    public String getRegionName() { return regionName; }
}
