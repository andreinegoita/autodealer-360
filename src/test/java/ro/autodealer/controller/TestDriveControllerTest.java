package ro.autodealer.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ro.autodealer.dto.request.CompleteTestDriveRequest;
import ro.autodealer.dto.request.TestDriveRequest;
import ro.autodealer.dto.response.TestDriveResponse;
import ro.autodealer.exception.BusinessRuleException;
import ro.autodealer.exception.GlobalExceptionHandler;
import ro.autodealer.model.enums.TestDriveStatus;
import ro.autodealer.service.TestDriveService;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TestDriveController.class)
@Import(GlobalExceptionHandler.class)
class TestDriveControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TestDriveService testDriveService;

    @Test
    void scheduleTestDrive_shouldReturn201() throws Exception {
        TestDriveRequest req = new TestDriveRequest(1L, 1L, 1L, LocalDateTime.now().plusDays(3), 45);
        when(testDriveService.scheduleTestDrive(any())).thenReturn(sampleResponse(TestDriveStatus.SCHEDULED, null));

        mockMvc.perform(post("/api/test-drives")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SCHEDULED"));
    }

    @Test
    void scheduleTestDrive_shouldReturn409OnTimeConflict() throws Exception {
        TestDriveRequest req = new TestDriveRequest(1L, 1L, 1L, LocalDateTime.now().plusDays(3), 45);
        when(testDriveService.scheduleTestDrive(any()))
                .thenThrow(new BusinessRuleException("Conflicting test drive slot"));

        mockMvc.perform(post("/api/test-drives")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Conflicting test drive slot"));
    }

    @Test
    void listGetCompleteCancelTestDrive_shouldWork() throws Exception {
        when(testDriveService.getTestDrives(TestDriveStatus.SCHEDULED, null, null))
                .thenReturn(List.of(sampleResponse(TestDriveStatus.SCHEDULED, null)));
        when(testDriveService.getTestDriveById(1L))
                .thenReturn(sampleResponse(TestDriveStatus.SCHEDULED, null));
        when(testDriveService.completeTestDrive(eq(1L), any()))
                .thenReturn(sampleResponse(TestDriveStatus.COMPLETED, "Excellent acceleration."));
        when(testDriveService.cancelTestDrive(1L))
                .thenReturn(sampleResponse(TestDriveStatus.CANCELLED, null));

        mockMvc.perform(get("/api/test-drives").param("status", "SCHEDULED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        mockMvc.perform(get("/api/test-drives/1"))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/test-drives/1/complete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CompleteTestDriveRequest("Excellent acceleration."))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        mockMvc.perform(patch("/api/test-drives/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    private TestDriveResponse sampleResponse(TestDriveStatus status, String notes) {
        return new TestDriveResponse(1L, 1L, "Andrei Popescu", 1L, "BMW 330e xDrive (2024)",
                1L, "Mihai Ionescu", LocalDateTime.now().plusDays(3), 45, status, notes);
    }
}
