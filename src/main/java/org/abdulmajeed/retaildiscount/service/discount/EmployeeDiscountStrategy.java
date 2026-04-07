package org.abdulmajeed.retaildiscount.service.discount;

import org.abdulmajeed.retaildiscount.model.Customer;
import org.abdulmajeed.retaildiscount.enums.CustomerType;
import org.springframework.stereotype.Component;

@Component
public class EmployeeDiscountStrategy implements DiscountStrategy {

    public boolean isApplicable(Customer customer){
        return customer.getCustomerTypes().contains(CustomerType.EMPLOYEE);
    }
    public double getDiscountRate(Customer customer) {
        return 0.30;
    }
}
