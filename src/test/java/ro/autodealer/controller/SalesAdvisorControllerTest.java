package ro.autodealer.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ro.autodealer.dto.request.SalesAdvisorRequest;
import ro.autodealer.dto.response.SalesAdvisorResponse;
import ro.autodealer.exception.GlobalExceptionHandler;
import ro.autodealer.model.enums.AdvisorDepartment;
import ro.autodealer.service.SalesAdvisorService;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SalesAdvisorController.class)
@Import(GlobalExceptionHandler.class)
class SalesAdvisorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private SalesAdvisorService salesAdvisorService;

    @Test
    void createAndQueryAdvisors_shouldReturnExpectedResponses() throws Exception {
        SalesAdvisorRequest req = new SalesAdvisorRequest("Mihai Ionescu", "ADV-001",
                "mihai@autodealer360.ro", AdvisorDepartment.LUXURY, new BigDecimal("3.50"));
        SalesAdvisorResponse resp = new SalesAdvisorResponse(1L, "Mihai Ionescu", "ADV-001",
                "mihai@autodealer360.ro", AdvisorDepartment.LUXURY, new BigDecimal("3.50"), true);

        when(salesAdvisorService.createAdvisor(any())).thenReturn(resp);
        when(salesAdvisorService.getAdvisors(AdvisorDepartment.LUXURY, true)).thenReturn(List.of(resp));
        when(salesAdvisorService.getAdvisorById(1L)).thenReturn(resp);
        when(salesAdvisorService.updateAdvisor(eq(1L), any())).thenReturn(resp);

        mockMvc.perform(post("/api/advisors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employeeCode").value("ADV-001"));

        mockMvc.perform(get("/api/advisors").param("department", "LUXURY").param("active", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fullName").value("Mihai Ionescu"));

        mockMvc.perform(get("/api/advisors/1"))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/advisors/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());
    }

    @Test
    void deactivateAdvisor_shouldReturnInactiveAdvisor() throws Exception {
        SalesAdvisorResponse inactive = new SalesAdvisorResponse(1L, "Mihai Ionescu", "ADV-001",
                "mihai@autodealer360.ro", AdvisorDepartment.LUXURY, new BigDecimal("3.50"), false);
        when(salesAdvisorService.deactivateAdvisor(1L)).thenReturn(inactive);

        mockMvc.perform(patch("/api/advisors/1/deactivate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
    }
}
