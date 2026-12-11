package ro.autodealer.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ro.autodealer.dto.request.SaleContractRequest;
import ro.autodealer.dto.response.RevenueAnalyticsResponse;
import ro.autodealer.dto.response.SaleContractResponse;
import ro.autodealer.exception.GlobalExceptionHandler;
import ro.autodealer.model.enums.ContractStatus;
import ro.autodealer.model.enums.PaymentMethod;
import ro.autodealer.service.SaleContractService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SaleContractController.class)
@Import(GlobalExceptionHandler.class)
class SaleContractControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private SaleContractService saleContractService;

    @Test
    void createListGetPayAndAnalytics_shouldReturnExpectedResponses() throws Exception {
        SaleContractRequest req = new SaleContractRequest(1L, 1L, 1L,
                new BigDecimal("1500.00"), PaymentMethod.LEASING);
        SaleContractResponse signed = sampleContract(ContractStatus.SIGNED);
        SaleContractResponse paid = sampleContract(ContractStatus.PAID);

        when(saleContractService.createSaleContract(any())).thenReturn(signed);
        when(saleContractService.getContracts(ContractStatus.SIGNED, null)).thenReturn(List.of(signed));
        when(saleContractService.getContractById(1L)).thenReturn(signed);
        when(saleContractService.getContractByCarId(1L)).thenReturn(signed);
        when(saleContractService.markContractAsPaid(1L)).thenReturn(paid);
        when(saleContractService.getRevenueAnalytics()).thenReturn(
                new RevenueAnalyticsResponse(1L, new BigDecimal("48500.00"), new BigDecimal("1697.50")));

        mockMvc.perform(post("/api/contracts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.contractNumber").value("AD-2026-1234ABCD"));

        mockMvc.perform(get("/api/contracts").param("status", "SIGNED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("SIGNED"));

        mockMvc.perform(get("/api/contracts/1"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/contracts/car/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.carListingId").value(1));

        mockMvc.perform(patch("/api/contracts/1/pay"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"));

        mockMvc.perform(get("/api/contracts/analytics/revenue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paidContractsCount").value(1))
                .andExpect(jsonPath("$.totalPaidRevenue").value(48500.00));
    }

    private SaleContractResponse sampleContract(ContractStatus status) {
        return new SaleContractResponse(1L, "AD-2026-1234ABCD", 1L, "BMW 330e xDrive (2024)",
                "WBA3A5C55DF358219", 1L, "Andrei Popescu", 1L, "Mihai Ionescu",
                new BigDecimal("48000.00"), new BigDecimal("2000.00"), new BigDecimal("1500.00"),
                new BigDecimal("48500.00"), new BigDecimal("1697.50"),
                PaymentMethod.LEASING, status, LocalDateTime.now());
    }
}
