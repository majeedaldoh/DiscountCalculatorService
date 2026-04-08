//package org.abdulmajeed.retaildiscount.conroller;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
//import org.abdulmajeed.retaildiscount.config.SecurityConfig;
//import org.abdulmajeed.retaildiscount.dto.BillRequest;
//import org.abdulmajeed.retaildiscount.dto.BillResponse;
//import org.abdulmajeed.retaildiscount.enums.CustomerType;
//import org.abdulmajeed.retaildiscount.enums.ItemCategory;
//import org.abdulmajeed.retaildiscount.model.Customer;
//import org.abdulmajeed.retaildiscount.model.Item;
//import org.abdulmajeed.retaildiscount.service.BillService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
//import org.springframework.context.annotation.Import;
//import org.springframework.http.MediaType;
//import org.springframework.test.context.bean.override.mockito.MockitoBean;
//import org.springframework.test.web.servlet.MockMvc;
//
//import java.time.LocalDate;
//import java.util.List;
//
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.when;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
//
//@WebMvcTest(BillController.class)
//@Import(SecurityConfig.class)
//class BillControllerTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @MockitoBean
//    private BillService billService;
//
//    private ObjectMapper objectMapper;
//
//    @BeforeEach
//    void setUp() {
//        objectMapper = new ObjectMapper();
//        objectMapper.registerModule(new JavaTimeModule());
//    }
//
//    private BillRequest validRequest() {
//        Customer customer = new Customer();
//        customer.setName("John Doe");
//        customer.setMobileNumber("+1234567890");
//        customer.setEmail("john@example.com");
//        customer.setCustomerTypes(List.of(CustomerType.EMPLOYEE));
//        customer.setCustomerSince(LocalDate.now().minusYears(1));
//
//        Item item = new Item();
//        item.setName("Laptop");
//        item.setPrice(200.0);
//        item.setQuantity(1);
//        item.setCategory(ItemCategory.NON_GROCERY);
//
//        BillRequest request = new BillRequest();
//        request.setCustomer(customer);
//        request.setItems(List.of(item));
//        return request;
//    }
//
//    @Test
//    void validRequest_returns200WithBillResponse() throws Exception {
//        BillResponse response = new BillResponse();
//        response.setSubTotal(200.0);
//        response.setDiscount(70.0);
//        response.setNetPayable(130.0);
//
//        when(billService.calculateNetPayable(any())).thenReturn(response);
//
//        mockMvc.perform(post("/api/netPayable")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(validRequest())))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.subTotal").value(200.0))
//                .andExpect(jsonPath("$.discount").value(70.0))
//                .andExpect(jsonPath("$.netPayable").value(130.0));
//    }
//
//    @Test
//    void missingCustomer_returns400() throws Exception {
//        BillRequest request = validRequest();
//        request.setCustomer(null);
//
//        mockMvc.perform(post("/api/netPayable")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isBadRequest());
//    }
//
//    @Test
//    void missingItems_returns400() throws Exception {
//        BillRequest request = validRequest();
//        request.setItems(null);
//
//        mockMvc.perform(post("/api/netPayable")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isBadRequest());
//    }
//
//    @Test
//    void emptyItems_returns400() throws Exception {
//        BillRequest request = validRequest();
//        request.setItems(List.of());
//
//        mockMvc.perform(post("/api/netPayable")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isBadRequest());
//    }
//
//    @Test
//    void itemWithBlankName_returns400() throws Exception {
//        BillRequest request = validRequest();
//        request.getItems().get(0).setName("");
//
//        mockMvc.perform(post("/api/netPayable")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isBadRequest());
//    }
//
//    @Test
//    void itemWithNegativePrice_returns400() throws Exception {
//        BillRequest request = validRequest();
//        request.getItems().get(0).setPrice(-10.0);
//
//        mockMvc.perform(post("/api/netPayable")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isBadRequest());
//    }
//
//    @Test
//    void itemWithZeroQuantity_returns400() throws Exception {
//        BillRequest request = validRequest();
//        request.getItems().get(0).setQuantity(0);
//
//        mockMvc.perform(post("/api/netPayable")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isBadRequest());
//    }
//
//    @Test
//    void emptyCustomerTypes_returns400() throws Exception {
//        BillRequest request = validRequest();
//        request.getCustomer().setCustomerTypes(List.of());
//
//        mockMvc.perform(post("/api/netPayable")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isBadRequest());
//    }
//
//    @Test
//    void missingCustomerSince_returns400() throws Exception {
//        BillRequest request = validRequest();
//        request.getCustomer().setCustomerSince(null);
//
//        mockMvc.perform(post("/api/netPayable")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isBadRequest());
//    }
//
//    @Test
//    void blankCustomerName_returns400() throws Exception {
//        BillRequest request = validRequest();
//        request.getCustomer().setName("");
//
//        mockMvc.perform(post("/api/netPayable")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isBadRequest());
//    }
//
//    @Test
//    void invalidMobileNumber_returns400() throws Exception {
//        BillRequest request = validRequest();
//        request.getCustomer().setMobileNumber("abc");
//
//        mockMvc.perform(post("/api/netPayable")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isBadRequest());
//    }
//
//    @Test
//    void invalidEmail_returns400() throws Exception {
//        BillRequest request = validRequest();
//        request.getCustomer().setEmail("not-an-email");
//
//        mockMvc.perform(post("/api/netPayable")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isBadRequest());
//    }
//}
