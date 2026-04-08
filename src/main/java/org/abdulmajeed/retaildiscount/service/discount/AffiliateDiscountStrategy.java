package org.abdulmajeed.retaildiscount.service.discount;

import org.abdulmajeed.retaildiscount.enums.CustomerType;
import org.abdulmajeed.retaildiscount.model.Customer;
import org.springframework.stereotype.Component;

@Component
public class AffiliateDiscountStrategy implements DiscountStrategy {

    public boolean isApplicable(Customer customer) {
        return customer.getCustomerTypes().contains(CustomerType.AFFILIATE);
    }

    public double getDiscountRate(Customer customer) {
        return 0.10;
    }
}
