package org.abdulmajeed.retaildiscount.model;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.abdulmajeed.retaildiscount.enums.CustomerType;

import java.time.LocalDate;
import java.util.List;

@Setter
@Getter
public class Customer {
    @NotEmpty
    List<CustomerType> customerTypes;
    @NotNull
    LocalDate customerSince;

    public boolean isLoyal() {
        return customerSince != null &&
                customerSince.isBefore(LocalDate.now().minusYears(2));
    }
}
