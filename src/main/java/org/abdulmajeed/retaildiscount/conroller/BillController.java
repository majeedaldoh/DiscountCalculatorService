package org.abdulmajeed.retaildiscount.conroller;

import jakarta.validation.Valid;
import org.abdulmajeed.retaildiscount.dto.BillRequest;
import org.abdulmajeed.retaildiscount.dto.BillResponse;
import org.abdulmajeed.retaildiscount.service.BillService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class BillController {

    private final BillService billService;

    public BillController(BillService billService) {
        this.billService = billService;
    }

    @PostMapping("/netPayable")
    public ResponseEntity<BillResponse> calculateNetPayable(@Valid @RequestBody BillRequest billRequest) {
        return ResponseEntity.ok(billService.calculateNetPayable(billRequest));
    }
}
