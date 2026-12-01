package com.larkspan.erp.orders.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import com.larkspan.erp.orders.domain.Customer;
import com.larkspan.erp.orders.domain.Item;
import com.larkspan.erp.orders.domain.OrderHeader;
import com.larkspan.erp.orders.messaging.OrderEvents;
import com.larkspan.erp.orders.ws.types.OrderLine;
import com.larkspan.erp.orders.ws.types.OrderSubmission;

/**
 * Takes an order into the ERP: checks the customer, prices every line from the
 * item master, writes erp.OrderHeader and erp.OrderLine, and announces
 * OrderSubmitted. The JMS send joins this transaction, so the message goes out
 * only if the order was written.
 */
@Stateless
public class OrderIntake {

    @PersistenceContext(unitName = "erp")
    private EntityManager em;

    @Inject
    private OrderEvents events;

    public OrderHeader submit(OrderSubmission submission, String sourceSystem) throws OrderRejected {
        List<String> problems = SubmissionRules.problems(submission);
        if (!problems.isEmpty()) {
            throw new OrderRejected(problems);
        }

        Customer customer = em.find(Customer.class, submission.getCustomerNo());
        if (customer == null) {
            throw new OrderRejected("Unknown customer " + submission.getCustomerNo() + ".");
        }
        if (customer.isCreditHold()) {
            throw new OrderRejected("Customer " + customer.getCustomerNo() + " is on credit hold.");
        }

        OrderHeader order = new OrderHeader("PENDING", customer.getCustomerNo(), sourceSystem, LocalDateTime.now());
        List<String> unknown = new ArrayList<String>();
        for (OrderLine line : submission.getLine()) {
            Item item = em.find(Item.class, line.getSku());
            if (item == null || !item.isActive()) {
                unknown.add(line.getSku());
                continue;
            }
            order.addLine(item.getSku(), line.getQuantity().intValue(), item.getListPrice());
        }
        if (!unknown.isEmpty()) {
            throw new OrderRejected("Not sold: " + String.join(", ", unknown) + ".");
        }

        em.persist(order);
        em.flush();
        // The number is derived from the identity value, so it is set after the insert.
        em.createQuery("UPDATE OrderHeader h SET h.orderNumber = :n WHERE h.orderId = :id")
                .setParameter("n", SubmissionRules.orderNumber(order.getOrderId()))
                .setParameter("id", order.getOrderId())
                .executeUpdate();
        em.refresh(order);

        events.orderSubmitted(order);
        return order;
    }

    public OrderHeader find(String orderNumber) {
        List<OrderHeader> found = em.createNamedQuery("OrderHeader.byNumber", OrderHeader.class)
                .setParameter("orderNumber", orderNumber)
                .getResultList();
        return found.isEmpty() ? null : found.get(0);
    }

    /** The invoice erp-billing posted for this order, if it has been invoiced. */
    public Integer invoiceFor(OrderHeader order) {
        List<?> rows = em.createNativeQuery("SELECT InvoiceNo FROM erp.Invoice WHERE OrderId = ?1")
                .setParameter(1, order.getOrderId())
                .getResultList();
        return rows.isEmpty() ? null : ((Number) rows.get(0)).intValue();
    }
}
