package ro.autodealer.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ro.autodealer.dto.request.CarFeatureRequest;
import ro.autodealer.dto.request.CarListingRequest;
import ro.autodealer.dto.response.CarFeatureResponse;
import ro.autodealer.dto.response.CarListingResponse;
import ro.autodealer.exception.GlobalExceptionHandler;
import ro.autodealer.exception.ResourceNotFoundException;
import ro.autodealer.model.enums.CarStatus;
import ro.autodealer.model.enums.FeatureCategory;
import ro.autodealer.model.enums.FuelType;
import ro.autodealer.model.enums.TransmissionType;
import ro.autodealer.service.CarInventoryService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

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

@WebMvcTest(CarInventoryController.class)
@Import(GlobalExceptionHandler.class)
class CarInventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CarInventoryService carInventoryService;

    @Test
    void createCar_shouldReturn201WhenValid() throws Exception {
        CarListingRequest req = new CarListingRequest("WBA3A5C55DF358219", "BMW", "330e xDrive",
                2024, 12500, FuelType.PLUG_IN_HYBRID, TransmissionType.AUTOMATIC, 292, new BigDecimal("48500.00"));
        when(carInventoryService.createCar(any())).thenReturn(sampleResponse(1L));

        mockMvc.perform(post("/api/cars")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.brand").value("BMW"))
                .andExpect(jsonPath("$.vin").value("WBA3A5C55DF358219"));
    }

    @Test
    void createCar_shouldReturn400WhenVinInvalid() throws Exception {
        CarListingRequest invalidReq = new CarListingRequest("INVALID-VIN", "BMW", "330e",
                2024, 12500, FuelType.PLUG_IN_HYBRID, TransmissionType.AUTOMATIC, 292, new BigDecimal("48500.00"));

        mockMvc.perform(post("/api/cars")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidReq)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.vin").exists());
    }

    @Test
    void searchCars_shouldReturn200WithFilteredList() throws Exception {
        when(carInventoryService.searchCars(eq("BMW"), eq(FuelType.PLUG_IN_HYBRID), eq(CarStatus.AVAILABLE),
                any(), any(), any())).thenReturn(List.of(sampleResponse(1L)));

        mockMvc.perform(get("/api/cars")
                        .param("brand", "BMW")
                        .param("fuelType", "PLUG_IN_HYBRID")
                        .param("status", "AVAILABLE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].model").value("330e xDrive"));
    }

    @Test
    void getCarById_shouldReturn404WhenNotFound() throws Exception {
        when(carInventoryService.getCarById(99L)).thenThrow(new ResourceNotFoundException("CarListing", 99L));

        mockMvc.perform(get("/api/cars/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void updateCar_shouldReturn200() throws Exception {
        CarListingRequest req = new CarListingRequest("WBA3A5C55DF358219", "BMW", "330e xDrive",
                2024, 15000, FuelType.PLUG_IN_HYBRID, TransmissionType.AUTOMATIC, 292, new BigDecimal("46900.00"));
        when(carInventoryService.updateCar(eq(1L), any())).thenReturn(sampleResponse(1L));

        mockMvc.perform(put("/api/cars/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void deleteCar_shouldReturn204() throws Exception {
        doNothing().when(carInventoryService).deleteCar(1L);

        mockMvc.perform(delete("/api/cars/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void createAndAssignFeature_shouldWork() throws Exception {
        CarFeatureRequest featReq = new CarFeatureRequest("PANORAMIC_ROOF", "Panoramic Roof",
                FeatureCategory.COMFORT, new BigDecimal("1850.00"));
        when(carInventoryService.createFeature(any())).thenReturn(
                new CarFeatureResponse(1L, "PANORAMIC_ROOF", "Panoramic Roof", FeatureCategory.COMFORT, new BigDecimal("1850.00")));
        when(carInventoryService.getFeatures(FeatureCategory.COMFORT)).thenReturn(List.of(
                new CarFeatureResponse(1L, "PANORAMIC_ROOF", "Panoramic Roof", FeatureCategory.COMFORT, new BigDecimal("1850.00"))));
        when(carInventoryService.assignFeatureToCar(1L, 1L)).thenReturn(sampleResponse(1L));

        mockMvc.perform(post("/api/features")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(featReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("PANORAMIC_ROOF"));

        mockMvc.perform(get("/api/features").param("category", "COMFORT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("PANORAMIC_ROOF"));

        mockMvc.perform(post("/api/cars/1/features/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getInventoryStats_shouldReturnCountsMap() throws Exception {
        when(carInventoryService.getInventoryCountByStatus()).thenReturn(Map.of("AVAILABLE", 3L, "SOLD", 1L));

        mockMvc.perform(get("/api/cars/stats/by-status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.AVAILABLE").value(3))
                .andExpect(jsonPath("$.SOLD").value(1));
    }

    private CarListingResponse sampleResponse(Long id) {
        return new CarListingResponse(id, "WBA3A5C55DF358219", "BMW", "330e xDrive", 2024, 12500,
                FuelType.PLUG_IN_HYBRID, TransmissionType.AUTOMATIC, 292,
                new BigDecimal("48500.00"), BigDecimal.ZERO, new BigDecimal("48500.00"),
                CarStatus.AVAILABLE, LocalDateTime.now(), List.of());
    }
}
