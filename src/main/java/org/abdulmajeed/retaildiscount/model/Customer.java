package org.abdulmajeed.retaildiscount.model;

import lombok.Getter;
import lombok.Setter;
import org.abdulmajeed.retaildiscount.enums.CustomerType;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Setter
@Getter
public class Customer {
    List<CustomerType> customerTypes;
    LocalDate customerSince;

    public boolean isLoyal(){
        return customerSince != null &&
                customerSince.isBefore(LocalDate.now().minusYears(2));
    }
}
