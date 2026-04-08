package org.abdulmajeed.retaildiscount.service.discount;

import org.abdulmajeed.retaildiscount.dto.BillResponse;
import org.abdulmajeed.retaildiscount.enums.CustomerType;
import org.abdulmajeed.retaildiscount.enums.ItemCategory;
import org.abdulmajeed.retaildiscount.model.Bill;
import org.abdulmajeed.retaildiscount.model.Customer;
import org.abdulmajeed.retaildiscount.model.Item;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DiscountCalculatorTest {

    private DiscountCalculator discountCalculator;

    @BeforeEach
    void setUp() {
        discountCalculator = new DiscountCalculator(List.of(
                new EmployeeDiscountStrategy(),
                new AffiliateDiscountStrategy(),
                new CustomerDiscountStrategy()
        ));
    }

    // --- Helpers ---

    private Customer customer(CustomerType type, boolean loyal) {
        Customer c = new Customer();
        c.setName("John Doe");
        c.setMobileNumber("+1234567890");
        c.setEmail("john@example.com");
        c.setCustomerTypes(List.of(type));
        c.setCustomerSince(loyal
                ? LocalDate.now().minusYears(3)
                : LocalDate.now().minusMonths(6));
        return c;
    }

    private Customer customerWithTypes(List<CustomerType> types, boolean loyal) {
        Customer c = new Customer();
        c.setName("Jane Doe");
        c.setMobileNumber("+9876543210");
        c.setCustomerTypes(types);
        c.setCustomerSince(loyal
                ? LocalDate.now().minusYears(3)
                : LocalDate.now().minusMonths(6));
        return c;
    }

    private Item item(double price, int qty, ItemCategory category) {
        Item i = new Item();
        i.setName("item");
        i.setPrice(price);
        i.setQuantity(qty);
        i.setCategory(category);
        return i;
    }

    private Bill bill(Customer customer, List<Item> items) {
        Bill b = new Bill();
        b.setCustomer(customer);
        b.setItems(items);
        return b;
    }

    // --- Employee (30%) ---

    @Test
    void employee_gets_30_percent_on_nonGrocery() {
        // $200 non-grocery: 30% = $60, fixed = $10 → total $70, net $130
        BillResponse r = discountCalculator.calculateDiscount(
                bill(customer(CustomerType.EMPLOYEE, false),
                        List.of(item(100, 2, ItemCategory.NON_GROCERY))));

        assertEquals(200.0, r.getSubTotal());
        assertEquals(70.0, r.getDiscount());
        assertEquals(130.0, r.getNetPayable());
    }

    @Test
    void employee_percentage_discount_does_not_apply_to_grocery() {
        // $200 all grocery: no percentage, fixed = $10, net $190
        BillResponse r = discountCalculator.calculateDiscount(
                bill(customer(CustomerType.EMPLOYEE, false),
                        List.of(item(100, 2, ItemCategory.GROCERY))));

        assertEquals(200.0, r.getSubTotal());
        assertEquals(10.0, r.getDiscount());
        assertEquals(190.0, r.getNetPayable());
    }

    @Test
    void employee_mixed_bill_percentage_only_on_nonGrocery() {
        // $100 grocery + $100 non-grocery = $200
        // 30% of $100 non-grocery = $30, fixed = $10 → total $40, net $160
        BillResponse r = discountCalculator.calculateDiscount(
                bill(customer(CustomerType.EMPLOYEE, false),
                        List.of(
                                item(100, 1, ItemCategory.GROCERY),
                                item(100, 1, ItemCategory.NON_GROCERY))));

        assertEquals(200.0, r.getSubTotal());
        assertEquals(40.0, r.getDiscount());
        assertEquals(160.0, r.getNetPayable());
    }

    // --- Affiliate (10%) ---

    @Test
    void affiliate_gets_10_percent_on_nonGrocery() {
        // $200 non-grocery: 10% = $20, fixed = $10 → total $30, net $170
        BillResponse r = discountCalculator.calculateDiscount(
                bill(customer(CustomerType.AFFILIATE, false),
                        List.of(item(100, 2, ItemCategory.NON_GROCERY))));

        assertEquals(200.0, r.getSubTotal());
        assertEquals(30.0, r.getDiscount());
        assertEquals(170.0, r.getNetPayable());
    }

    @Test
    void affiliate_percentage_discount_does_not_apply_to_grocery() {
        BillResponse r = discountCalculator.calculateDiscount(
                bill(customer(CustomerType.AFFILIATE, false),
                        List.of(item(100, 2, ItemCategory.GROCERY))));

        assertEquals(10.0, r.getDiscount());
        assertEquals(190.0, r.getNetPayable());
    }

    // --- Loyal customer (5%, >2 years) ---

    @Test
    void loyalCustomer_gets_5_percent_on_nonGrocery() {
        // $200 non-grocery: 5% = $10, fixed = $10 → total $20, net $180
        BillResponse r = discountCalculator.calculateDiscount(
                bill(customer(CustomerType.CUSTOMER, true),
                        List.of(item(100, 2, ItemCategory.NON_GROCERY))));

        assertEquals(200.0, r.getSubTotal());
        assertEquals(20.0, r.getDiscount());
        assertEquals(180.0, r.getNetPayable());
    }

    @Test
    void nonLoyalCustomer_gets_no_percentage_discount() {
        BillResponse r = discountCalculator.calculateDiscount(
                bill(customer(CustomerType.CUSTOMER, false),
                        List.of(item(100, 2, ItemCategory.NON_GROCERY))));

        assertEquals(10.0, r.getDiscount());
        assertEquals(190.0, r.getNetPayable());
    }

    @Test
    void customerJustUnder2Years_gets_no_loyalty_discount() {
        Customer c = new Customer();
        c.setName("John Doe");
        c.setMobileNumber("+1234567890");
        c.setCustomerTypes(List.of(CustomerType.CUSTOMER));
        c.setCustomerSince(LocalDate.now().minusYears(2).plusDays(1));

        BillResponse r = discountCalculator.calculateDiscount(
                bill(c, List.of(item(100, 2, ItemCategory.NON_GROCERY))));

        assertEquals(10.0, r.getDiscount());
    }

    @Test
    void customerExactly2Years_gets_no_loyalty_discount() {
        Customer c = new Customer();
        c.setName("John Doe");
        c.setMobileNumber("+1234567890");
        c.setCustomerTypes(List.of(CustomerType.CUSTOMER));
        c.setCustomerSince(LocalDate.now().minusYears(2));

        BillResponse r = discountCalculator.calculateDiscount(
                bill(c, List.of(item(100, 2, ItemCategory.NON_GROCERY))));

        assertEquals(10.0, r.getDiscount());
    }

    // --- No applicable discount ---

    @Test
    void noneType_gets_only_fixed_discount() {
        BillResponse r = discountCalculator.calculateDiscount(
                bill(customer(CustomerType.NONE, false),
                        List.of(item(100, 2, ItemCategory.NON_GROCERY))));

        assertEquals(200.0, r.getSubTotal());
        assertEquals(10.0, r.getDiscount());
        assertEquals(190.0, r.getNetPayable());
    }

    // --- Best strategy wins (only one percentage discount) ---

    @Test
    void employeeWhoIsAlsoAffiliate_gets_employee_rate() {
        // 30% of $200 = $60, fixed = $10 → $70
        BillResponse r = discountCalculator.calculateDiscount(
                bill(customerWithTypes(List.of(CustomerType.EMPLOYEE, CustomerType.AFFILIATE), true),
                        List.of(item(100, 2, ItemCategory.NON_GROCERY))));

        assertEquals(70.0, r.getDiscount());
        assertEquals(130.0, r.getNetPayable());
    }

    @Test
    void affiliateWhoIsLoyalCustomer_gets_affiliate_rate() {
        // 10% of $200 = $20, fixed = $10 → $30
        BillResponse r = discountCalculator.calculateDiscount(
                bill(customerWithTypes(List.of(CustomerType.AFFILIATE, CustomerType.CUSTOMER), true),
                        List.of(item(100, 2, ItemCategory.NON_GROCERY))));

        assertEquals(30.0, r.getDiscount());
        assertEquals(170.0, r.getNetPayable());
    }

    // --- Fixed discount ($5 per $100) ---

    @Test
    void billBelow100_getsNoFixedDiscount() {
        BillResponse r = discountCalculator.calculateDiscount(
                bill(customer(CustomerType.NONE, false),
                        List.of(item(99, 1, ItemCategory.GROCERY))));

        assertEquals(99.0, r.getSubTotal());
        assertEquals(0.0, r.getDiscount());
        assertEquals(99.0, r.getNetPayable());
    }

    @Test
    void billExactly100_gets5FixedDiscount() {
        BillResponse r = discountCalculator.calculateDiscount(
                bill(customer(CustomerType.NONE, false),
                        List.of(item(100, 1, ItemCategory.GROCERY))));

        assertEquals(5.0, r.getDiscount());
        assertEquals(95.0, r.getNetPayable());
    }

    @Test
    void bill990_gets45FixedDiscount() {
        // int(990/100) * 5 = 9 * 5 = $45
        BillResponse r = discountCalculator.calculateDiscount(
                bill(customer(CustomerType.NONE, false),
                        List.of(item(990, 1, ItemCategory.GROCERY))));

        assertEquals(990.0, r.getSubTotal());
        assertEquals(45.0, r.getDiscount());
        assertEquals(945.0, r.getNetPayable());
    }

    @Test
    void bill290_gets10FixedDiscount() {
        BillResponse r = discountCalculator.calculateDiscount(
                bill(customer(CustomerType.NONE, false),
                        List.of(item(290, 1, ItemCategory.GROCERY))));

        assertEquals(10.0, r.getDiscount());
        assertEquals(280.0, r.getNetPayable());
    }
}
