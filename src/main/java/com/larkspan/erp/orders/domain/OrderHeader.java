package com.larkspan.erp.orders.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.Table;

/**
 * An order as the ERP records it. Status is a single letter, as it has been
 * since 2014: O open, I invoiced, X cancelled. Invoicing is erp-billing's job
 * (through usp_PostInvoice); this service only creates and reads orders.
 */
@Entity
@Table(name = "OrderHeader", schema = "erp")
@NamedQuery(name = "OrderHeader.byNumber",
        query = "SELECT h FROM OrderHeader h WHERE h.orderNumber = :orderNumber")
public class OrderHeader {

    public static final char OPEN = 'O';
    public static final char INVOICED = 'I';
    public static final char CANCELLED = 'X';

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "OrderId")
    private Integer orderId;

    @Column(name = "OrderNumber", nullable = false, unique = true, length = 20)
    private String orderNumber;

    @Column(name = "CustomerNo", nullable = false, length = 20)
    private String customerNo;

    @Column(name = "OrderDate", nullable = false)
    private LocalDateTime orderDate;

    @Column(name = "Status", nullable = false, length = 1)
    private char status = OPEN;

    @Column(name = "TotalAmount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "SourceSystem", nullable = false, length = 10)
    private String sourceSystem;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("lineNumber")
    private List<OrderLine> lines = new ArrayList<OrderLine>();

    protected OrderHeader() {
    }

    public OrderHeader(String orderNumber, String customerNo, String sourceSystem, LocalDateTime orderDate) {
        this.orderNumber = orderNumber;
        this.customerNo = customerNo;
        this.sourceSystem = sourceSystem;
        this.orderDate = orderDate;
    }

    public OrderLine addLine(String sku, int quantity, BigDecimal unitPrice) {
        OrderLine line = new OrderLine(this, (short) (lines.size() + 1), sku, quantity, unitPrice);
        lines.add(line);
        totalAmount = totalAmount.add(unitPrice.multiply(BigDecimal.valueOf(quantity)));
        return line;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public String getCustomerNo() {
        return customerNo;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public char getStatus() {
        return status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getSourceSystem() {
        return sourceSystem;
    }

    public List<OrderLine> getLines() {
        return lines;
    }
}
