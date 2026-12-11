package ro.autodealer.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ro.autodealer.dto.request.CustomerRequest;
import ro.autodealer.dto.response.CustomerResponse;
import ro.autodealer.exception.GlobalExceptionHandler;
import ro.autodealer.service.CustomerService;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerController.class)
@Import(GlobalExceptionHandler.class)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CustomerService customerService;

    @Test
    void createCustomer_shouldReturn201() throws Exception {
        CustomerRequest req = new CustomerRequest("Andrei", "Popescu",
                "andrei@example.ro", "+40722111222", "RO-1234567");
        when(customerService.createCustomer(any())).thenReturn(sampleResponse());

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("andrei@example.ro"));
    }

    @Test
    void createCustomer_shouldReturn400WhenDriverLicenseInvalid() throws Exception {
        CustomerRequest badReq = new CustomerRequest("Andrei", "Popescu",
                "andrei@example.ro", "+40722111222", "BAD");

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badReq)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.driverLicenseNumber").exists());
    }

    @Test
    void getCustomers_shouldReturnList() throws Exception {
        when(customerService.getCustomers("andrei")).thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get("/api/customers").param("keyword", "andrei"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName").value("Andrei"));
    }

    @Test
    void getUpdateDeleteCustomer_shouldReturnExpectedStatuses() throws Exception {
        when(customerService.getCustomerById(1L)).thenReturn(sampleResponse());
        when(customerService.updateCustomer(eq(1L), any())).thenReturn(sampleResponse());
        doNothing().when(customerService).deleteCustomer(1L);

        mockMvc.perform(get("/api/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        CustomerRequest req = new CustomerRequest("Andrei", "Popescu",
                "andrei@example.ro", "+40722111222", "RO-1234567");
        mockMvc.perform(put("/api/customers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/customers/1"))
                .andExpect(status().isNoContent());
    }

    private CustomerResponse sampleResponse() {
        return new CustomerResponse(1L, "Andrei", "Popescu", "andrei@example.ro",
                "+40722111222", "RO-1234567", LocalDateTime.now());
    }
}
