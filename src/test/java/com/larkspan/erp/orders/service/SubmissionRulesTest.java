package com.larkspan.erp.orders.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.math.BigInteger;
import java.util.List;

import org.junit.Test;

import com.larkspan.erp.orders.ws.types.OrderLine;
import com.larkspan.erp.orders.ws.types.OrderSubmission;

public class SubmissionRulesTest {

    private static OrderSubmission withLines(Object... skuQty) {
        OrderSubmission s = new OrderSubmission();
        s.setCustomerNo("C-000042");
        for (int i = 0; i < skuQty.length; i += 2) {
            OrderLine line = new OrderLine();
            line.setSku((String) skuQty[i]);
            line.setQuantity(BigInteger.valueOf((Integer) skuQty[i + 1]));
            s.getLine().add(line);
        }
        return s;
    }

    @Test
    public void anOrdinaryOrderIsAccepted() {
        assertTrue(SubmissionRules.problems(withLines("TNT-2P-GRN", 1, "STV-CMP-01", 2)).isEmpty());
    }

    @Test
    public void anEmptyOrderIsRefused() {
        assertEquals(1, SubmissionRules.problems(withLines()).size());
    }

    @Test
    public void aSkuTwiceIsRefusedAndNamed() {
        List<String> p = SubmissionRules.problems(withLines("TNT-2P-GRN", 1, "TNT-2P-GRN", 3));
        assertEquals(1, p.size());
        assertTrue(p.get(0), p.get(0).startsWith("Line 2: TNT-2P-GRN appears twice"));
    }

    @Test
    public void quantityIsBoundedBothWays() {
        assertEquals(1, SubmissionRules.problems(withLines("A", 0)).size());
        assertEquals(1, SubmissionRules.problems(withLines("A", SubmissionRules.MAX_QUANTITY_PER_LINE + 1)).size());
        assertTrue(SubmissionRules.problems(withLines("A", SubmissionRules.MAX_QUANTITY_PER_LINE)).isEmpty());
    }

    @Test
    public void orderNumbersArePaddedToSevenDigits() {
        assertEquals("E0001234", SubmissionRules.orderNumber(1234));
    }
}
