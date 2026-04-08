package org.abdulmajeed.retaildiscount.service.discount;

import org.abdulmajeed.retaildiscount.enums.CustomerType;
import org.abdulmajeed.retaildiscount.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AffiliateDiscountStrategyTest {

    private AffiliateDiscountStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new AffiliateDiscountStrategy();
    }

    private Customer customer(CustomerType type) {
        Customer c = new Customer();
        c.setName("Jane Doe");
        c.setMobileNumber("+1234567890");
        c.setCustomerTypes(List.of(type));
        c.setCustomerSince(LocalDate.now().minusYears(1));
        return c;
    }

    @Test
    void isApplicable_whenAffiliate_returnsTrue() {
        assertTrue(strategy.isApplicable(customer(CustomerType.AFFILIATE)));
    }

    @Test
    void isApplicable_whenEmployee_returnsFalse() {
        assertFalse(strategy.isApplicable(customer(CustomerType.EMPLOYEE)));
    }

    @Test
    void isApplicable_whenCustomer_returnsFalse() {
        assertFalse(strategy.isApplicable(customer(CustomerType.CUSTOMER)));
    }

    @Test
    void getDiscountRate_returns10Percent() {
        assertEquals(0.10, strategy.getDiscountRate(customer(CustomerType.AFFILIATE)));
    }
}
