package org.abdulmajeed.retaildiscount.model;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.abdulmajeed.retaildiscount.enums.CustomerType;

import java.time.LocalDate;
import java.util.List;

@Setter
@Getter
public class Customer {
    @NotBlank
    private String name;

    @NotBlank
    @Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "Invalid mobile number")
    private String mobileNumber;

    @Email
    private String email;

    @NotEmpty
    List<CustomerType> customerTypes;

    @NotNull
    @PastOrPresent(message = "customerSince cannot be a future date")
    LocalDate customerSince;

    public boolean isLoyal() {
        return customerSince != null &&
                customerSince.isBefore(LocalDate.now().minusYears(2));
    }
}
