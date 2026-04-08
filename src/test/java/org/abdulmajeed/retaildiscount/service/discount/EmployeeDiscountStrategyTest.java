package org.abdulmajeed.retaildiscount.service.discount;

import org.abdulmajeed.retaildiscount.enums.CustomerType;
import org.abdulmajeed.retaildiscount.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeDiscountStrategyTest {

    private EmployeeDiscountStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new EmployeeDiscountStrategy();
    }

    private Customer customer(CustomerType type) {
        Customer c = new Customer();
        c.setName("John Doe");
        c.setMobileNumber("+1234567890");
        c.setCustomerTypes(List.of(type));
        c.setCustomerSince(LocalDate.now().minusYears(1));
        return c;
    }

    @Test
    void isApplicable_whenEmployee_returnsTrue() {
        assertTrue(strategy.isApplicable(customer(CustomerType.EMPLOYEE)));
    }

    @Test
    void isApplicable_whenAffiliate_returnsFalse() {
        assertFalse(strategy.isApplicable(customer(CustomerType.AFFILIATE)));
    }

    @Test
    void isApplicable_whenCustomer_returnsFalse() {
        assertFalse(strategy.isApplicable(customer(CustomerType.CUSTOMER)));
    }

    @Test
    void isApplicable_whenNone_returnsFalse() {
        assertFalse(strategy.isApplicable(customer(CustomerType.NONE)));
    }

    @Test
    void getDiscountRate_returns30Percent() {
        assertEquals(0.30, strategy.getDiscountRate(customer(CustomerType.EMPLOYEE)));
    }
}
