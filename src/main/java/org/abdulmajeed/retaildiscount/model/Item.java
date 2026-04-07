package org.abdulmajeed.retaildiscount.model;

import lombok.Getter;
import lombok.Setter;
import org.abdulmajeed.retaildiscount.enums.ItemCategory;

@Setter
@Getter
public class Item {
    private String name;
    private ItemCategory category;
    private double price;
    private int quantity;
}
