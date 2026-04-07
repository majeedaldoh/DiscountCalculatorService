package org.abdulmajeed.retaildiscount;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})

public class RetailDiscountApplication {

    public static void main(String[] args) {
        SpringApplication.run(RetailDiscountApplication.class, args);
    }

}
