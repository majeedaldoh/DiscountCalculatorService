package org.abdulmajeed.retaildiscount.service.discount;

import org.abdulmajeed.retaildiscount.model.Customer;

public interface DiscountStrategy {

    boolean isApplicable(Customer customer);

    double getDiscountRate(Customer customer);
}
