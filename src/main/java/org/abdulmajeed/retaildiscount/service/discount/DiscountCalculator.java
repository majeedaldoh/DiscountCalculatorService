package org.abdulmajeed.retaildiscount.service.discount;

import lombok.extern.slf4j.Slf4j;
import org.abdulmajeed.retaildiscount.dto.BillResponse;
import org.abdulmajeed.retaildiscount.model.Bill;
import org.abdulmajeed.retaildiscount.model.Customer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Slf4j
@Component
public class DiscountCalculator {

    private final List<DiscountStrategy> strategies;

    @Autowired
    public DiscountCalculator(List<DiscountStrategy> strategies) {
        this.strategies = strategies;
    }

    public BillResponse calculateDiscount(Bill bill) {
        Customer customer = bill.getCustomer();

        double subTotal = bill.calculateSubTotal();
        double nonGroceryTotal = bill.calculateNonGroceryTotal();

        DiscountStrategy bestStrategy = strategies.stream()
                .filter(strategy -> strategy.isApplicable(customer))
                .max(Comparator.comparing(strategy -> strategy.getDiscountRate(customer)))
                .orElse(null);

        double percentageDiscount = 0.0;

        if (bestStrategy != null) {
            double rate = bestStrategy.getDiscountRate(customer);
            percentageDiscount = nonGroceryTotal * rate;
            log.info("Applying strategy={} rate={}% nonGroceryTotal={} percentageDiscount={}",
                    bestStrategy.getClass().getSimpleName(),
                    rate * 100,
                    nonGroceryTotal,
                    percentageDiscount);
        } else {
            log.info("No percentage discount strategy applicable for customer types={}",
                    customer.getCustomerTypes());
        }

        double fixedDiscount = (int) (subTotal / 100) * 5;
        double totalDiscount = fixedDiscount + percentageDiscount;
        double netPayable = subTotal - totalDiscount;

        log.info("Discount summary: subTotal={} fixedDiscount={} percentageDiscount={} totalDiscount={} netPayable={}",
                subTotal, fixedDiscount, percentageDiscount, totalDiscount, netPayable);

        BillResponse response = new BillResponse();
        response.setSubTotal(subTotal);
        response.setDiscount(totalDiscount);
        response.setNetPayable(netPayable);

        return response;
    }
}
