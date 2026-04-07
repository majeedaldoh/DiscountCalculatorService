package org.abdulmajeed.retaildiscount.model;

import com.mongodb.lang.Nullable;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;
import org.abdulmajeed.retaildiscount.enums.ItemCategory;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Setter
@Getter
@Document(collation = "bills")
public class Bill {
    @Id
    private String id;
    private Customer customer;
    private List<Item> items;
    @Nullable
    private double subtotal;
    @Nullable
    private double totalDiscount;
    @Nullable
    private double netPayable;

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


