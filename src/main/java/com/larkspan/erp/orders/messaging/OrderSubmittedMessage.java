package com.larkspan.erp.orders.messaging;

import java.math.BigDecimal;

import com.larkspan.erp.orders.domain.OrderHeader;
import com.larkspan.erp.orders.domain.OrderLine;

/**
 * The body of an OrderSubmitted message. Plain XML, written by hand since 2014
 * and read by erp-billing and the order-events-bridge; neither side uses a
 * schema for it, so the element and attribute names here ARE the contract.
 *
 * <pre>
 * &lt;OrderSubmitted orderNumber="E0001234" customerNo="C-000042" total="129.90" source="PARTNER"&gt;
 *   &lt;Line sku="TNT-2P-GRN" quantity="1" unitPrice="129.90"/&gt;
 * &lt;/OrderSubmitted&gt;
 * </pre>
 */
public final class OrderSubmittedMessage {

    private OrderSubmittedMessage() {
    }

    public static String toXml(OrderHeader order) {
        StringBuilder xml = new StringBuilder(256);
        xml.append("<OrderSubmitted")
                .append(attr("orderNumber", order.getOrderNumber()))
                .append(attr("customerNo", order.getCustomerNo()))
                .append(attr("total", money(order.getTotalAmount())))
                .append(attr("source", order.getSourceSystem()))
                .append(">");
        for (OrderLine line : order.getLines()) {
            xml.append("<Line")
                    .append(attr("sku", line.getSku()))
                    .append(attr("quantity", Integer.toString(line.getQuantity())))
                    .append(attr("unitPrice", money(line.getUnitPrice())))
                    .append("/>");
        }
        return xml.append("</OrderSubmitted>").toString();
    }

    private static String money(BigDecimal amount) {
        return amount.setScale(2, BigDecimal.ROUND_HALF_UP).toPlainString();
    }

    private static String attr(String name, String value) {
        return " " + name + "=\"" + escape(value) + "\"";
    }

    static String escape(String value) {
        StringBuilder out = new StringBuilder(value.length());
        for (char c : value.toCharArray()) {
            switch (c) {
                case '&': out.append("&amp;"); break;
                case '<': out.append("&lt;"); break;
                case '>': out.append("&gt;"); break;
                case '"': out.append("&quot;"); break;
                default: out.append(c);
            }
        }
        return out.toString();
    }
}
