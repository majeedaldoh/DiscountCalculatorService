package org.abdulmajeed.retaildiscount.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.abdulmajeed.retaildiscount.model.Customer;
import org.abdulmajeed.retaildiscount.model.Item;

import java.util.List;
@Setter
@Getter
public class BillRequest {
    @Valid @NotNull
    Customer customer;
    @Valid @NotEmpty
    List<Item> items;
}
