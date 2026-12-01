package com.larkspan.erp.orders.domain;

import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

/** The ERP item master. Legacy orders are priced from ListPrice. */
@Entity
@Table(name = "Item", schema = "erp")
public class Item {

    @Id
    @Column(name = "Sku", length = 32)
    private String sku;

    @Column(name = "Description", nullable = false)
    private String description;

    @Column(name = "ListPrice", nullable = false, precision = 12, scale = 2)
    private BigDecimal listPrice;

    @Column(name = "Active", nullable = false)
    private boolean active;

    protected Item() {
    }

    public Item(String sku, BigDecimal listPrice, boolean active) {
        this.sku = sku;
        this.description = sku;
        this.listPrice = listPrice;
        this.active = active;
    }

    public String getSku() {
        return sku;
    }

    public BigDecimal getListPrice() {
        return listPrice;
    }

    public boolean isActive() {
        return active;
    }
}
