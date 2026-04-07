package org.abdulmajeed.retaildiscount.conroller;

import org.abdulmajeed.retaildiscount.dto.BillResponse;
import org.abdulmajeed.retaildiscount.model.Bill;
import org.abdulmajeed.retaildiscount.service.BillService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class BillController {

    public BillService billService;
    @Autowired
    public BillController(BillService billService){
        this.billService = billService;
    }

    @PostMapping("/netPayable")
    public BillResponse calculateNetPayable(@RequestBody Bill bill){
        return this.billService.calculateNetPayable(bill);
    }
}
