package ro.autodealer.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ro.autodealer.dto.request.CarFeatureRequest;
import ro.autodealer.dto.request.CarListingRequest;
import ro.autodealer.dto.response.CarFeatureResponse;
import ro.autodealer.dto.response.CarListingResponse;
import ro.autodealer.model.enums.CarStatus;
import ro.autodealer.model.enums.FeatureCategory;
import ro.autodealer.model.enums.FuelType;
import ro.autodealer.service.CarInventoryService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "1. Car Inventory & Features", description = "Manage showroom vehicles, optional features, and inventory analytics")
public class CarInventoryController {

    private final CarInventoryService carInventoryService;

    public CarInventoryController(CarInventoryService carInventoryService) {
        this.carInventoryService = carInventoryService;
    }

    @PostMapping("/cars")
    @Operation(summary = "Add a new vehicle to showroom inventory")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Vehicle created successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error (e.g. invalid VIN)"),
            @ApiResponse(responseCode = "409", description = "Duplicate VIN")
    })
    public ResponseEntity<CarListingResponse> createCar(@Valid @RequestBody CarListingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(carInventoryService.createCar(request));
    }

    @GetMapping("/cars")
    @Operation(summary = "List or filter showroom vehicles by brand, fuel type, status, price range, or keyword")
    public ResponseEntity<List<CarListingResponse>> searchCars(
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) FuelType fuelType,
            @RequestParam(required = false) CarStatus status,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String keyword) {
        return ResponseEntity.ok(
                carInventoryService.searchCars(brand, fuelType, status, minPrice, maxPrice, keyword));
    }

    @GetMapping("/cars/{id}")
    @Operation(summary = "Get vehicle details by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Vehicle found"),
            @ApiResponse(responseCode = "404", description = "Vehicle not found")
    })
    public ResponseEntity<CarListingResponse> getCarById(@PathVariable Long id) {
        return ResponseEntity.ok(carInventoryService.getCarById(id));
    }

    @PutMapping("/cars/{id}")
    @Operation(summary = "Update an existing vehicle listing")
    public ResponseEntity<CarListingResponse> updateCar(
            @PathVariable Long id,
            @Valid @RequestBody CarListingRequest request) {
        return ResponseEntity.ok(carInventoryService.updateCar(id, request));
    }

    @DeleteMapping("/cars/{id}")
    @Operation(summary = "Delete an unsold vehicle from inventory")
    public ResponseEntity<Void> deleteCar(@PathVariable Long id) {
        carInventoryService.deleteCar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/features")
    @Operation(summary = "Create a new optional car feature in catalog")
    public ResponseEntity<CarFeatureResponse> createFeature(@Valid @RequestBody CarFeatureRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(carInventoryService.createFeature(request));
    }

    @GetMapping("/features")
    @Operation(summary = "List optional car features, optionally filtered by category")
    public ResponseEntity<List<CarFeatureResponse>> getFeatures(
            @RequestParam(required = false) FeatureCategory category) {
        return ResponseEntity.ok(carInventoryService.getFeatures(category));
    }

    @PostMapping("/cars/{carId}/features/{featureId}")
    @Operation(summary = "Assign an optional feature to a vehicle (Many-to-Many)")
    public ResponseEntity<CarListingResponse> assignFeatureToCar(
            @PathVariable Long carId,
            @PathVariable Long featureId) {
        return ResponseEntity.ok(carInventoryService.assignFeatureToCar(carId, featureId));
    }

    @GetMapping("/cars/stats/by-status")
    @Operation(summary = "Count vehicles grouped by availability status (Native SQL)")
    public ResponseEntity<Map<String, Long>> getInventoryCountByStatus() {
        return ResponseEntity.ok(carInventoryService.getInventoryCountByStatus());
    }
}
