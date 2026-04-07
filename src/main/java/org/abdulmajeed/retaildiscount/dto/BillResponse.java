package org.abdulmajeed.retaildiscount.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class BillResponse {
    private double subTotal;
    private double discount;
    private double netPayable;
}
