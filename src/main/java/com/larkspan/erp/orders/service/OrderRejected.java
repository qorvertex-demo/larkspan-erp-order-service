package com.larkspan.erp.orders.service;

import java.util.List;

import javax.ejb.ApplicationException;
import javax.xml.ws.WebFault;

/** A submission that cannot be taken. Reaches the caller as a SOAP fault. */
@ApplicationException(rollback = true)
@WebFault(name = "OrderRejected", targetNamespace = "urn:larkspan:orders:v1:faults")
public class OrderRejected extends Exception {

    private static final long serialVersionUID = 1L;

    public OrderRejected(String message) {
        super(message);
    }

    public OrderRejected(List<String> problems) {
        super(String.join(" ", problems));
    }
}
