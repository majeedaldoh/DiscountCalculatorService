package org.abdulmajeed.retaildiscount.service;

import org.abdulmajeed.retaildiscount.dto.BillRequest;
import org.abdulmajeed.retaildiscount.dto.BillResponse;
import org.abdulmajeed.retaildiscount.enums.CustomerType;
import org.abdulmajeed.retaildiscount.enums.ItemCategory;
import org.abdulmajeed.retaildiscount.model.Bill;
import org.abdulmajeed.retaildiscount.model.Customer;
import org.abdulmajeed.retaildiscount.model.Item;
import org.abdulmajeed.retaildiscount.repository.BillRepository;
import org.abdulmajeed.retaildiscount.service.discount.DiscountCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BillServiceTest {

    @Mock
    private DiscountCalculator discountCalculator;
    @Mock
    private BillRepository billRepository;

    private BillService billService;

    @BeforeEach
    void setUp() {
        billService = new BillService(discountCalculator, billRepository);
    }

    private BillRequest buildRequest() {
        Customer customer = new Customer();
        customer.setName("John Doe");
        customer.setMobileNumber("+1234567890");
        customer.setEmail("john@example.com");
        customer.setCustomerTypes(List.of(CustomerType.EMPLOYEE));
        customer.setCustomerSince(LocalDate.now().minusYears(1));

        Item item = new Item();
        item.setName("Laptop");
        item.setPrice(200.0);
        item.setQuantity(1);
        item.setCategory(ItemCategory.NON_GROCERY);

        BillRequest request = new BillRequest();
        request.setCustomer(customer);
        request.setItems(List.of(item));
        return request;
    }

    @Test
    void calculateNetPayable_returnsBillResponseFromCalculator() {
        BillResponse expected = new BillResponse();
        expected.setSubTotal(200.0);
        expected.setDiscount(70.0);
        expected.setNetPayable(130.0);

        when(discountCalculator.calculateDiscount(any(Bill.class))).thenReturn(expected);

        BillResponse result = billService.calculateNetPayable(buildRequest());

        assertEquals(200.0, result.getSubTotal());
        assertEquals(70.0, result.getDiscount());
        assertEquals(130.0, result.getNetPayable());
    }

    @Test
    void calculateNetPayable_savesBillWithCorrectValues() {
        BillResponse discountResult = new BillResponse();
        discountResult.setSubTotal(200.0);
        discountResult.setDiscount(70.0);
        discountResult.setNetPayable(130.0);

        when(discountCalculator.calculateDiscount(any(Bill.class))).thenReturn(discountResult);

        billService.calculateNetPayable(buildRequest());

        ArgumentCaptor<Bill> captor = ArgumentCaptor.forClass(Bill.class);
        verify(billRepository).save(captor.capture());

        Bill saved = captor.getValue();
        assertEquals(200.0, saved.getSubtotal());
        assertEquals(70.0, saved.getTotalDiscount());
        assertEquals(130.0, saved.getNetPayable());
        assertNotNull(saved.getCreatedAt());
    }


    @Test
    void calculateNetPayable_savesToRepositoryExactlyOnce() {
        when(discountCalculator.calculateDiscount(any(Bill.class))).thenReturn(new BillResponse());
        billService.calculateNetPayable(buildRequest());
        verify(billRepository, times(1)).save(any(Bill.class));
    }

    @Test
    void calculateNetPayable_passesCustomerAndItemsToCalculator() {
        when(discountCalculator.calculateDiscount(any(Bill.class))).thenReturn(new BillResponse());

        BillRequest request = buildRequest();
        billService.calculateNetPayable(request);

        ArgumentCaptor<Bill> captor = ArgumentCaptor.forClass(Bill.class);
        verify(discountCalculator).calculateDiscount(captor.capture());

        Bill passedBill = captor.getValue();
        assertEquals(request.getCustomer(), passedBill.getCustomer());
        assertEquals(request.getItems(), passedBill.getItems());
    }
}
