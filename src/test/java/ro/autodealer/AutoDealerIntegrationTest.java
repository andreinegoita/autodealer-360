package ro.autodealer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import ro.autodealer.dto.request.CarFeatureRequest;
import ro.autodealer.dto.request.CarListingRequest;
import ro.autodealer.dto.request.CustomerRequest;
import ro.autodealer.dto.request.SaleContractRequest;
import ro.autodealer.dto.request.SalesAdvisorRequest;
import ro.autodealer.dto.request.TestDriveRequest;
import ro.autodealer.model.enums.AdvisorDepartment;
import ro.autodealer.model.enums.FeatureCategory;
import ro.autodealer.model.enums.FuelType;
import ro.autodealer.model.enums.PaymentMethod;
import ro.autodealer.model.enums.TransmissionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AutoDealerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void endToEndDealershipFlow_shouldPersistRelationsEnforceRulesAndCommitTransactionAtomically() throws Exception {
        // 1. Create an optional feature
        CarFeatureRequest featureReq = new CarFeatureRequest(
                "MATRIX_LED", "HD Matrix LED Headlights", FeatureCategory.SAFETY, new BigDecimal("2000.00"));
        long featureId = extractId(mockMvc.perform(post("/api/features")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(featureReq)))
                .andExpect(status().isCreated())
                .andReturn());

        // 2. Create a car listing
        CarListingRequest carReq = new CarListingRequest(
                "WVWZZZ3CZWE123456", "Volkswagen", "Arteon R-Line", 2024, 5400,
                FuelType.PETROL, TransmissionType.AUTOMATIC, 320, new BigDecimal("48000.00"));
        long carId = extractId(mockMvc.perform(post("/api/cars")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(carReq)))
                .andExpect(status().isCreated())
                .andReturn());

        // 3. Attach optional feature to car (Many-to-Many)
        mockMvc.perform(post("/api/cars/{carId}/features/{featureId}", carId, featureId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.featuresTotalPrice").value(2000.00))
                .andExpect(jsonPath("$.totalConfiguredPrice").value(50000.00));

        // 4. Register a customer
        CustomerRequest customerReq = new CustomerRequest(
                "Alexandru", "Dumitru", "alex.dumitru@example.ro", "+40733555666", "RO-7654321");
        long customerId = extractId(mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(customerReq)))
                .andExpect(status().isCreated())
                .andReturn());

        // 5. Register a sales advisor
        SalesAdvisorRequest advisorReq = new SalesAdvisorRequest(
                "Radu Georgescu", "ADV-100", "radu.georgescu@autodealer360.ro",
                AdvisorDepartment.NEW_CARS, new BigDecimal("3.00"));
        long advisorId = extractId(mockMvc.perform(post("/api/advisors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(advisorReq)))
                .andExpect(status().isCreated())
                .andReturn());

        // 6. Schedule a test drive
        LocalDateTime slot = LocalDateTime.now().plusDays(5).withHour(11).withMinute(0).withSecond(0).withNano(0);
        TestDriveRequest tdReq = new TestDriveRequest(customerId, carId, advisorId, slot, 60);
        long testDriveId = extractId(mockMvc.perform(post("/api/test-drives")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tdReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SCHEDULED"))
                .andReturn());

        // 7. Verify overlapping test drive is rejected (409 Conflict)
        TestDriveRequest overlappingReq = new TestDriveRequest(customerId, carId, advisorId, slot.plusMinutes(30), 30);
        mockMvc.perform(post("/api/test-drives")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(overlappingReq)))
                .andExpect(status().isConflict());

        // 7b. Verify invalid discount (>25%) triggers conflict and leaves car AVAILABLE & test drive SCHEDULED
        SaleContractRequest invalidDiscountContract = new SaleContractRequest(
                carId, customerId, advisorId, new BigDecimal("20000.00"), PaymentMethod.CASH);
        mockMvc.perform(post("/api/contracts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDiscountContract)))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/cars/{id}", carId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("AVAILABLE"));

        mockMvc.perform(get("/api/test-drives/{id}", testDriveId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SCHEDULED"));

        // 8. Sign sale contract (atomic: creates 1:1 contract, marks car SOLD, cancels pending test drive!)
        SaleContractRequest contractReq = new SaleContractRequest(
                carId, customerId, advisorId, new BigDecimal("2000.00"), PaymentMethod.BANK_TRANSFER);
        long contractId = extractId(mockMvc.perform(post("/api/contracts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(contractReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.finalPrice").value(48000.00))
                .andExpect(jsonPath("$.advisorCommission").value(1440.00))
                .andReturn());

        // 9. Verify side effects of the atomic transaction
        mockMvc.perform(get("/api/cars/{id}", carId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SOLD"));

        mockMvc.perform(get("/api/test-drives/{id}", testDriveId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        // 10. Attempting to sell the same car again must fail (409 Conflict)
        mockMvc.perform(post("/api/contracts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(contractReq)))
                .andExpect(status().isConflict());

        // 11. Pay contract and verify Native SQL analytics
        mockMvc.perform(patch("/api/contracts/{id}/pay", contractId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"));

        mockMvc.perform(get("/api/contracts/analytics/revenue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paidContractsCount").value(1))
                .andExpect(jsonPath("$.totalPaidRevenue").value(48000.00))
                .andExpect(jsonPath("$.totalPaidCommissions").value(1440.00));

        mockMvc.perform(get("/api/cars/stats/by-status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.SOLD").value(1));

        // 12. Verify Swagger / OpenAPI docs endpoint and Web GUI are live
        MvcResult apiDocs = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(apiDocs.getResponse().getContentAsString()).contains("AutoDealer 360");

        MvcResult guiIndex = mockMvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(guiIndex.getResponse().getContentAsString()).contains("AutoDealer 360");
    }

    private long extractId(MvcResult result) throws Exception {
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.get("id").asLong();
    }
}
