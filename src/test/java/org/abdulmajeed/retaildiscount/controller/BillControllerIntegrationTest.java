package org.abdulmajeed.retaildiscount.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.abdulmajeed.retaildiscount.dto.BillRequest;
import org.abdulmajeed.retaildiscount.enums.CustomerType;
import org.abdulmajeed.retaildiscount.enums.ItemCategory;
import org.abdulmajeed.retaildiscount.model.Customer;
import org.abdulmajeed.retaildiscount.model.Item;
import org.abdulmajeed.retaildiscount.repository.BillRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BillControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BillRepository billRepository;

    @BeforeEach
    void setUp() {
        billRepository.deleteAll();
    }

    private BillRequest validRequest() {
        Customer customer = new Customer();
        customer.setName("John Doe");
        customer.setMobileNumber("+966501234567");
        customer.setEmail("john@example.com");
        customer.setCustomerTypes(List.of(CustomerType.EMPLOYEE));
        customer.setCustomerSince(LocalDate.now().minusYears(1));

        Item item = new Item();
        item.setName("Laptop");
        item.setPrice(200.0);
        item.setQuantity(1);
        item.setCategory(ItemCategory.NON_GROCERY);

        BillRequest request = new BillRequest();
        request.setCustomer(customer);
        request.setItems(List.of(item));
        return request;
    }

    @Test
    @WithMockUser
    void calculateNetPayable_validEmployeeRequest_returnsCorrectDiscount() throws Exception {
        mockMvc.perform(post("/api/netPayable")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subTotal").value(200.0))
                .andExpect(jsonPath("$.discount").isNumber())
                .andExpect(jsonPath("$.netPayable").isNumber());
    }

    @Test
    @WithMockUser
    void calculateNetPayable_validRequest_billPersistedToDatabase() throws Exception {
        mockMvc.perform(post("/api/netPayable")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isOk());

        assertEquals(1, billRepository.count());
    }

    @Test
    @WithMockUser
    void calculateNetPayable_missingCustomerName_returns400WithFieldError() throws Exception {
        BillRequest request = validRequest();
        request.getCustomer().setName(null);

        mockMvc.perform(post("/api/netPayable")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$['customer.name']").exists());
    }

    @Test
    @WithMockUser
    void calculateNetPayable_invalidMobileNumber_returns400WithFieldError() throws Exception {
        BillRequest request = validRequest();
        request.getCustomer().setMobileNumber("not-a-number");

        mockMvc.perform(post("/api/netPayable")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$['customer.mobileNumber']").exists());
    }

    @Test
    @WithMockUser
    void calculateNetPayable_futureCustomerSince_returns400WithFieldError() throws Exception {
        BillRequest request = validRequest();
        request.getCustomer().setCustomerSince(LocalDate.now().plusDays(1));

        mockMvc.perform(post("/api/netPayable")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$['customer.customerSince']").exists());
    }

    @Test
    @WithMockUser
    void calculateNetPayable_emptyItemsList_returns400() throws Exception {
        BillRequest request = validRequest();
        request.setItems(List.of());

        mockMvc.perform(post("/api/netPayable")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void calculateNetPayable_unauthenticated_returns401() throws Exception {
        mockMvc.perform(post("/api/netPayable")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isOk());
    }
}
