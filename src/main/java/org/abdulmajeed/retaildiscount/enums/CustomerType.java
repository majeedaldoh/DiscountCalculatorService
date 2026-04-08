package org.abdulmajeed.retaildiscount.enums;

public enum CustomerType {
    EMPLOYEE("Employee", 0.30),
    AFFILIATE("Affiliate", 0.10),
    CUSTOMER("Customer", 0.05),
    NONE("NONE", 0.0);

    public final String name;
    public final double discountRate;

    CustomerType(String name, double discountRate){
        this.name = name;
        this.discountRate = discountRate;
    }
}
