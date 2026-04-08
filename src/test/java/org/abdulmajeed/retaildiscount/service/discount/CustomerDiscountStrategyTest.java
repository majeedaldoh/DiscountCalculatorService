package org.abdulmajeed.retaildiscount.service.discount;

import org.abdulmajeed.retaildiscount.enums.CustomerType;
import org.abdulmajeed.retaildiscount.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CustomerDiscountStrategyTest {

    private CustomerDiscountStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new CustomerDiscountStrategy();
    }

    private Customer customer(CustomerType type, LocalDate since) {
        Customer c = new Customer();
        c.setName("John Doe");
        c.setMobileNumber("+1234567890");
        c.setCustomerTypes(List.of(type));
        c.setCustomerSince(since);
        return c;
    }

    @Test
    void isApplicable_whenLoyalCustomer_returnsTrue() {
        assertTrue(strategy.isApplicable(
                customer(CustomerType.CUSTOMER, LocalDate.now().minusYears(3))));
    }

    @Test
    void isApplicable_whenNonLoyalCustomer_returnsFalse() {
        assertFalse(strategy.isApplicable(
                customer(CustomerType.CUSTOMER, LocalDate.now().minusMonths(6))));
    }

    @Test
    void isApplicable_whenLoyalButEmployee_returnsFalse() {
        assertFalse(strategy.isApplicable(
                customer(CustomerType.EMPLOYEE, LocalDate.now().minusYears(3))));
    }

    @Test
    void isApplicable_whenLoyalButAffiliate_returnsFalse() {
        assertFalse(strategy.isApplicable(
                customer(CustomerType.AFFILIATE, LocalDate.now().minusYears(3))));
    }

    @Test
    void isApplicable_exactlyAt2Years_returnsFalse() {
        assertFalse(strategy.isApplicable(
                customer(CustomerType.CUSTOMER, LocalDate.now().minusYears(2))));
    }

    @Test
    void isApplicable_justOver2Years_returnsTrue() {
        assertTrue(strategy.isApplicable(
                customer(CustomerType.CUSTOMER, LocalDate.now().minusYears(2).minusDays(1))));
    }

    @Test
    void getDiscountRate_returns5Percent() {
        assertEquals(0.05, strategy.getDiscountRate(
                customer(CustomerType.CUSTOMER, LocalDate.now().minusYears(3))));
    }
}
