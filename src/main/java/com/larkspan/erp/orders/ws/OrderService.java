package com.larkspan.erp.orders.ws;

import java.math.BigDecimal;

import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebResult;
import javax.jws.WebService;
import javax.jws.soap.SOAPBinding;

import com.larkspan.erp.orders.domain.OrderHeader;
import com.larkspan.erp.orders.messaging.StatusCache;
import com.larkspan.erp.orders.service.OrderIntake;
import com.larkspan.erp.orders.service.OrderRejected;
import com.larkspan.erp.orders.ws.types.OrderStatus;
import com.larkspan.erp.orders.ws.types.OrderStatusQuery;
import com.larkspan.erp.orders.ws.types.OrderStatusReport;
import com.larkspan.erp.orders.ws.types.OrderSubmission;
import com.larkspan.erp.orders.ws.types.SubmissionResult;

/**
 * The partner order interface since 2014, document/literal against
 * order-v1.xsd. The back-office (store-admin) submits phone orders through it
 * as well, with source BACKOFFICE.
 */
@Stateless
@WebService(serviceName = "OrderService",
        portName = "OrderServicePort",
        targetNamespace = "urn:larkspan:orders:v1",
        wsdlLocation = "WEB-INF/wsdl/OrderService.wsdl")
@SOAPBinding(parameterStyle = SOAPBinding.ParameterStyle.BARE)
public class OrderService {

    @Inject
    private OrderIntake intake;

    @Inject
    private StatusCache statusCache;

    @WebMethod(operationName = "SubmitOrder", action = "urn:larkspan:orders:v1/SubmitOrder")
    @WebResult(name = "SubmitOrderResult", targetNamespace = "urn:larkspan:orders:v1")
    public SubmissionResult submitOrder(
            @WebParam(name = "SubmitOrder", targetNamespace = "urn:larkspan:orders:v1") OrderSubmission submission)
            throws OrderRejected {
        String source = submission.getPartnerReference() == null ? "BACKOFFICE" : "PARTNER";
        OrderHeader order = intake.submit(submission, source);

        SubmissionResult result = new SubmissionResult();
        result.setOrderNumber(order.getOrderNumber());
        result.setStatus(OrderStatus.OPEN);
        result.setTotalAmount(order.getTotalAmount().setScale(2, BigDecimal.ROUND_HALF_UP));
        return result;
    }

    @WebMethod(operationName = "GetOrderStatus", action = "urn:larkspan:orders:v1/GetOrderStatus")
    @WebResult(name = "GetOrderStatusResult", targetNamespace = "urn:larkspan:orders:v1")
    public OrderStatusReport getOrderStatus(
            @WebParam(name = "GetOrderStatus", targetNamespace = "urn:larkspan:orders:v1") OrderStatusQuery query)
            throws OrderRejected {
        OrderStatusReport cached = statusCache.get(query.getOrderNumber());
        if (cached != null) {
            return cached;
        }
        OrderHeader order = intake.find(query.getOrderNumber());
        if (order == null) {
            throw new OrderRejected("Unknown order " + query.getOrderNumber() + ".");
        }
        OrderStatusReport report = new OrderStatusReport();
        report.setOrderNumber(order.getOrderNumber());
        report.setStatus(statusOf(order.getStatus()));
        report.setInvoiceNo(intake.invoiceFor(order));
        statusCache.put(report);
        return report;
    }

    static OrderStatus statusOf(char code) {
        switch (code) {
            case OrderHeader.INVOICED: return OrderStatus.INVOICED;
            case OrderHeader.CANCELLED: return OrderStatus.CANCELLED;
            default: return OrderStatus.OPEN;
        }
    }
}
