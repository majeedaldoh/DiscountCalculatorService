package org.abdulmajeed.retaildiscount.repository;

import org.abdulmajeed.retaildiscount.model.Bill;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BillRepository extends MongoRepository<Bill, String > {
}
