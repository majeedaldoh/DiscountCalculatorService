package org.abdulmajeed.retaildiscount.model;

import lombok.Getter;
import lombok.Setter;
import org.abdulmajeed.retaildiscount.enums.ItemCategory;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
@Document(collection = "bills")
public class Bill {
    @Id
    private String id;
    private Customer customer;
    private List<Item> items;
    private double subtotal;
    private double totalDiscount;
    private double netPayable;
    private LocalDateTime createdAt = LocalDateTime.now();


    public double calculateSubTotal(){
        return this.items.stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();
    }

    public double calculateNonGroceryTotal(){
        return this.items.stream()
                .filter(item -> item.getCategory() == ItemCategory.NON_GROCERY)
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();
    }
}
