package com.larkspan.erp.orders.domain;

import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

/** A customer account in the ERP. Read here; maintained by the back-office. */
@Entity
@Table(name = "Customer", schema = "erp")
public class Customer {

    @Id
    @Column(name = "CustomerNo", length = 20)
    private String customerNo;

    @Column(name = "Name", nullable = false)
    private String name;

    @Column(name = "CreditLimit", nullable = false, precision = 12, scale = 2)
    private BigDecimal creditLimit;

    @Column(name = "CreditHold", nullable = false)
    private boolean creditHold;

    @Column(name = "PaymentTerms", nullable = false, length = 10)
    private String paymentTerms;

    protected Customer() {
    }

    public Customer(String customerNo, String name, boolean creditHold) {
        this.customerNo = customerNo;
        this.name = name;
        this.creditHold = creditHold;
        this.creditLimit = BigDecimal.ZERO;
        this.paymentTerms = "NET30";
    }

    public String getCustomerNo() {
        return customerNo;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getCreditLimit() {
        return creditLimit;
    }

    public boolean isCreditHold() {
        return creditHold;
    }

    public String getPaymentTerms() {
        return paymentTerms;
    }
}
