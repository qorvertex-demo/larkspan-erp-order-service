package com.larkspan.erp.orders.messaging;

import javax.annotation.Resource;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.jms.JMSContext;
import javax.jms.Topic;

import com.larkspan.erp.orders.domain.OrderHeader;

/**
 * Announces new orders on the OrderSubmitted topic. Two subscribers today:
 * erp-billing invoices the order, and the order-events-bridge copies it onto
 * Kafka so the 2023 services see legacy orders too.
 */
@ApplicationScoped
public class OrderEvents {

    @Inject
    private JMSContext jms;

    @Resource(lookup = "java:/jms/topic/OrderSubmitted")
    private Topic orderSubmitted;

    public void orderSubmitted(OrderHeader order) {
        jms.createProducer()
                .setProperty("orderNumber", order.getOrderNumber())
                .setProperty("source", order.getSourceSystem())
                .send(orderSubmitted, OrderSubmittedMessage.toXml(order));
    }
}
