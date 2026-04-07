package org.abdulmajeed.retaildiscount.dto;

import lombok.Getter;
import lombok.Setter;
import org.abdulmajeed.retaildiscount.model.Customer;
import org.abdulmajeed.retaildiscount.model.Item;

import java.util.List;
@Setter
@Getter
public class BillRequest {
    Customer customer;
    List<Item> items;
}
