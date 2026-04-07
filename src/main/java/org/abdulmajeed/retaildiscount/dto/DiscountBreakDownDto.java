package org.abdulmajeed.retaildiscount.dto;

import lombok.Getter;
import lombok.Setter;
import org.abdulmajeed.retaildiscount.enums.CustomerType;
@Setter
@Getter
public class DiscountBreakDownDto {
    CustomerType discountPercentageType;
    double discountPercentageAmount;
    double fixedDiscountAmount;
}
