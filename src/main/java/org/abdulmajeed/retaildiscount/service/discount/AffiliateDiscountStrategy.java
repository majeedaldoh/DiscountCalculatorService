package org.abdulmajeed.retaildiscount.service.discount;

import org.abdulmajeed.retaildiscount.model.Customer;
import org.abdulmajeed.retaildiscount.enums.CustomerType;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Optional;
import java.util.OptionalDouble;
@Component
public class AffiliateDiscountStrategy implements DiscountStrategy {

    public boolean isApplicable(Customer customer){
        return customer.getCustomerTypes().contains(CustomerType.AFFILIATE);
    };
    public double getDiscountRate(Customer customer) {
        return 0.20;
    }
}
