package com.larkspan.erp.orders.service;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.larkspan.erp.orders.ws.types.OrderLine;
import com.larkspan.erp.orders.ws.types.OrderSubmission;

/**
 * The checks a submission must pass before anything is written. Kept free of
 * the container so it can be tested on its own; the schema already enforces
 * the shapes (customer number, SKU pattern), these are the business rules.
 */
public final class SubmissionRules {

    /** The most units of one SKU a single partner order may ask for. */
    public static final int MAX_QUANTITY_PER_LINE = 500;

    private SubmissionRules() {
    }

    /** Every problem with the submission, in document order; empty when it is acceptable. */
    public static List<String> problems(OrderSubmission submission) {
        List<String> problems = new ArrayList<String>();
        if (submission.getLine().isEmpty()) {
            problems.add("An order needs at least one line.");
        }
        Set<String> seen = new HashSet<String>();
        for (int i = 0; i < submission.getLine().size(); i++) {
            OrderLine line = submission.getLine().get(i);
            String where = "Line " + (i + 1);
            if (!seen.add(line.getSku())) {
                problems.add(where + ": " + line.getSku() + " appears twice; send one line with the total quantity.");
            }
            BigInteger qty = line.getQuantity();
            if (qty == null || qty.signum() <= 0) {
                problems.add(where + ": quantity must be at least 1.");
            } else if (qty.compareTo(BigInteger.valueOf(MAX_QUANTITY_PER_LINE)) > 0) {
                problems.add(where + ": at most " + MAX_QUANTITY_PER_LINE + " units per line.");
            }
        }
        return problems;
    }

    /** The order number a new order gets once the database has assigned its id. */
    public static String orderNumber(int orderId) {
        return String.format("E%07d", orderId);
    }
}
