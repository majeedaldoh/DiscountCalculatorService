package org.abdulmajeed.retaildiscount.service.discount;

import org.abdulmajeed.retaildiscount.model.Customer;
import org.springframework.stereotype.Component;

import java.util.OptionalDouble;

@Component
public interface DiscountStrategy {

    boolean isApplicable(Customer customer);

    double getDiscountRate(Customer customer);
}
