package com.larkspan.erp.orders.domain;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.IdClass;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(name = "OrderLine", schema = "erp")
@IdClass(OrderLine.Key.class)
public class OrderLine {

    @Id
    @ManyToOne
    @JoinColumn(name = "OrderId")
    private OrderHeader order;

    @Id
    @Column(name = "LineNumber")
    private short lineNumber;

    @Column(name = "Sku", nullable = false, length = 32)
    private String sku;

    @Column(name = "Quantity", nullable = false)
    private int quantity;

    @Column(name = "UnitPrice", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    protected OrderLine() {
    }

    OrderLine(OrderHeader order, short lineNumber, String sku, int quantity, BigDecimal unitPrice) {
        this.order = order;
        this.lineNumber = lineNumber;
        this.sku = sku;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public short getLineNumber() {
        return lineNumber;
    }

    public String getSku() {
        return sku;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public static class Key implements Serializable {
        private static final long serialVersionUID = 1L;
        private Integer order;
        private short lineNumber;

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Key)) {
                return false;
            }
            Key k = (Key) o;
            return lineNumber == k.lineNumber && (order == null ? k.order == null : order.equals(k.order));
        }

        @Override
        public int hashCode() {
            return 31 * (order == null ? 0 : order.hashCode()) + lineNumber;
        }
    }
}
