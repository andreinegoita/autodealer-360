package ro.autodealer.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ro.autodealer.dto.request.SalesAdvisorRequest;
import ro.autodealer.dto.response.SalesAdvisorResponse;
import ro.autodealer.model.enums.AdvisorDepartment;
import ro.autodealer.service.SalesAdvisorService;

import java.util.List;

@RestController
@RequestMapping("/api/advisors")
@Tag(name = "3. Sales Advisors", description = "Manage showroom sales advisors, departments, and commission rates")
public class SalesAdvisorController {

    private final SalesAdvisorService salesAdvisorService;

    public SalesAdvisorController(SalesAdvisorService salesAdvisorService) {
        this.salesAdvisorService = salesAdvisorService;
    }

    @PostMapping
    @Operation(summary = "Create a new sales advisor")
    public ResponseEntity<SalesAdvisorResponse> createAdvisor(@Valid @RequestBody SalesAdvisorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(salesAdvisorService.createAdvisor(request));
    }

    @GetMapping
    @Operation(summary = "List sales advisors with optional department and active filters")
    public ResponseEntity<List<SalesAdvisorResponse>> getAdvisors(
            @RequestParam(required = false) AdvisorDepartment department,
            @RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(salesAdvisorService.getAdvisors(department, active));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get sales advisor details by ID")
    public ResponseEntity<SalesAdvisorResponse> getAdvisorById(@PathVariable Long id) {
        return ResponseEntity.ok(salesAdvisorService.getAdvisorById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing sales advisor")
    public ResponseEntity<SalesAdvisorResponse> updateAdvisor(
            @PathVariable Long id,
            @Valid @RequestBody SalesAdvisorRequest request) {
        return ResponseEntity.ok(salesAdvisorService.updateAdvisor(id, request));
    }

    @PatchMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate a sales advisor using a transactional @Modifying query")
    public ResponseEntity<SalesAdvisorResponse> deactivateAdvisor(@PathVariable Long id) {
        return ResponseEntity.ok(salesAdvisorService.deactivateAdvisor(id));
    }
}
