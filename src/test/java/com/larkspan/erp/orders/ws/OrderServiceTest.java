package com.larkspan.erp.orders.ws;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import com.larkspan.erp.orders.ws.types.OrderStatus;

public class OrderServiceTest {

    @Test
    public void theErpStatusLetterMapsToTheSchemaEnum() {
        assertEquals(OrderStatus.OPEN, OrderService.statusOf('O'));
        assertEquals(OrderStatus.INVOICED, OrderService.statusOf('I'));
        assertEquals(OrderStatus.CANCELLED, OrderService.statusOf('X'));
    }
}
