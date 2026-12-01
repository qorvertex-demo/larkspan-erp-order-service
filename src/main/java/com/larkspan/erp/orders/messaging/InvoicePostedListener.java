package com.larkspan.erp.orders.messaging;

import java.util.logging.Level;
import java.util.logging.Logger;

import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.MessageListener;

/**
 * erp-billing posts an InvoicePosted message once usp_PostInvoice has run. The
 * status the SOAP GetOrderStatus reports is cached, so the cached entry for
 * that order is dropped here and the next query reads the invoice.
 */
@MessageDriven(activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/jms/queue/InvoicePosted"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Queue"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge")
})
public class InvoicePostedListener implements MessageListener {

    private static final Logger LOG = Logger.getLogger(InvoicePostedListener.class.getName());

    @Inject
    private StatusCache statusCache;

    @Override
    public void onMessage(Message message) {
        try {
            String orderNumber = message.getStringProperty("orderNumber");
            if (orderNumber == null) {
                LOG.warning("InvoicePosted without an orderNumber property; ignored");
                return;
            }
            statusCache.forget(orderNumber);
            LOG.fine("invoice posted for " + orderNumber);
        } catch (JMSException e) {
            LOG.log(Level.SEVERE, "unreadable InvoicePosted message", e);
        }
    }
}
