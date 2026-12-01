package com.larkspan.erp.orders.messaging;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import javax.ejb.Singleton;

import com.larkspan.erp.orders.ws.types.OrderStatusReport;

/**
 * Partners poll GetOrderStatus every few minutes per open order; caching the
 * answer keeps that off the ERP database. An entry is dropped when the order's
 * invoice is posted, which is the only change a partner can observe.
 */
@Singleton
public class StatusCache {

    private final ConcurrentMap<String, OrderStatusReport> reports = new ConcurrentHashMap<String, OrderStatusReport>();

    public OrderStatusReport get(String orderNumber) {
        return reports.get(orderNumber);
    }

    public void put(OrderStatusReport report) {
        reports.put(report.getOrderNumber(), report);
    }

    public void forget(String orderNumber) {
        reports.remove(orderNumber);
    }
}
