package org.abdulmajeed.retaildiscount.service;

import org.abdulmajeed.retaildiscount.dto.BillResponse;
import org.abdulmajeed.retaildiscount.repository.BillRepository;
import org.abdulmajeed.retaildiscount.service.discount.DiscountStrategy;
import org.abdulmajeed.retaildiscount.model.Bill;
import org.abdulmajeed.retaildiscount.service.discount.DiscountCalculator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BillService {

    @Autowired
    public DiscountCalculator discountCalculator;
    @Autowired
    private final BillRepository billRepository;

    public BillService(DiscountCalculator discountCalculator, BillRepository billRepository) {
        this.discountCalculator = discountCalculator;
        this.billRepository = billRepository;
    }

    public BillResponse calculateNetPayable(Bill bill){
        BillResponse billResponse = this.discountCalculator.calculateDiscount(bill);
        bill.setSubtotal(billResponse.getSubTotal());
        bill.setNetPayable(billResponse.getNetPayable());
        bill.setTotalDiscount(billResponse.getSubTotal());

        this.billRepository.save(bill);

        return billResponse;
    }
}
