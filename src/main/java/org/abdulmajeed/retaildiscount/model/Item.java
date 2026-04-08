package org.abdulmajeed.retaildiscount.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import org.abdulmajeed.retaildiscount.enums.ItemCategory;

@Setter
@Getter
public class Item {
    @NotBlank
    private String name;
    @NotNull
    private ItemCategory category;
    @Positive
    private double price;
    @Positive
    private int quantity;
}
