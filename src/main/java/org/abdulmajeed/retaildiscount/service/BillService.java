package org.abdulmajeed.retaildiscount.service;

import org.abdulmajeed.retaildiscount.dto.BillRequest;
import org.abdulmajeed.retaildiscount.dto.BillResponse;
import org.abdulmajeed.retaildiscount.model.Bill;
import org.abdulmajeed.retaildiscount.repository.BillRepository;
import org.abdulmajeed.retaildiscount.service.discount.DiscountCalculator;
import org.springframework.stereotype.Service;

@Service
public class BillService {

    private final DiscountCalculator discountCalculator;
    private final BillRepository billRepository;

    public BillService(DiscountCalculator discountCalculator, BillRepository billRepository) {
        this.discountCalculator = discountCalculator;
        this.billRepository = billRepository;
    }

    public BillResponse calculateNetPayable(BillRequest billRequest) {
        Bill bill = new Bill();
        bill.setCustomer(billRequest.getCustomer());
        bill.setItems(billRequest.getItems());

        BillResponse billResponse = discountCalculator.calculateDiscount(bill);

        bill.setSubtotal(billResponse.getSubTotal());
        bill.setNetPayable(billResponse.getNetPayable());
        bill.setTotalDiscount(billResponse.getDiscount());

        billRepository.save(bill);

        return billResponse;
    }
}
