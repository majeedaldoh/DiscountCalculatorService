package org.abdulmajeed.retaildiscount.service.discount;

import org.abdulmajeed.retaildiscount.dto.BillResponse;
import org.abdulmajeed.retaildiscount.model.Bill;
import org.abdulmajeed.retaildiscount.model.Customer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Component
public class DiscountCalculator {

    private final List<DiscountStrategy> strategies;
    @Autowired
    public DiscountCalculator(List<DiscountStrategy> strategies){
        this.strategies = strategies;
    }

    public BillResponse calculateDiscount(Bill bill){

        Customer customer = bill.getCustomer();

        double subTotal = bill.calculateSubTotal();
        double nonGroceryTotal = bill.calculateNonGroceryTotal();


        DiscountStrategy bestStrategy = strategies.stream()
                .filter(strategy -> strategy.isApplicable(customer))
                .max(Comparator.comparing(strategy -> strategy.getDiscountRate(customer)))
                .orElse(null);

        double percentageDiscount = 0.0;

        if(bestStrategy != null){
            double rate = bestStrategy.getDiscountRate(customer);
            percentageDiscount = nonGroceryTotal * rate;
        }

        double fixedDiscount = (int) (subTotal / 100) * 5;
        double totalDiscount = fixedDiscount + percentageDiscount;
        double netPayable = subTotal - totalDiscount;

        BillResponse response = new BillResponse();
        response.setSubTotal(subTotal);
        response.setDiscount(totalDiscount);
        response.setNetPayable(netPayable);

        return response;
    }
}
