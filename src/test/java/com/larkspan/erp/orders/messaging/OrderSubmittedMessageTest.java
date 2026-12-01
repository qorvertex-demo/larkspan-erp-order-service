package com.larkspan.erp.orders.messaging;

import static org.junit.Assert.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.Test;

import com.larkspan.erp.orders.domain.OrderHeader;

public class OrderSubmittedMessageTest {

    @Test
    public void theMessageCarriesTheOrderAndItsLines() {
        OrderHeader order = new OrderHeader("E0001234", "C-000042", "PARTNER", LocalDateTime.of(2026, 3, 1, 9, 0));
        order.addLine("TNT-2P-GRN", 1, new BigDecimal("129.9"));
        order.addLine("STV-CMP-01", 2, new BigDecimal("24.50"));

        assertEquals("<OrderSubmitted orderNumber=\"E0001234\" customerNo=\"C-000042\" total=\"178.90\" source=\"PARTNER\">"
                + "<Line sku=\"TNT-2P-GRN\" quantity=\"1\" unitPrice=\"129.90\"/>"
                + "<Line sku=\"STV-CMP-01\" quantity=\"2\" unitPrice=\"24.50\"/>"
                + "</OrderSubmitted>", OrderSubmittedMessage.toXml(order));
    }

    @Test
    public void attributeValuesAreEscaped() {
        assertEquals("A&amp;B &lt;&quot;x&quot;&gt;", OrderSubmittedMessage.escape("A&B <\"x\">"));
    }
}
