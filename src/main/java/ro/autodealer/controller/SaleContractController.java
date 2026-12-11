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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ro.autodealer.dto.request.SaleContractRequest;
import ro.autodealer.dto.response.RevenueAnalyticsResponse;
import ro.autodealer.dto.response.SaleContractResponse;
import ro.autodealer.model.enums.ContractStatus;
import ro.autodealer.service.SaleContractService;

import java.util.List;

@RestController
@RequestMapping("/api/contracts")
@Tag(name = "5. Sale Contracts & Analytics", description = "Atomic vehicle sales, contract payments, and financial analytics")
public class SaleContractController {

    private final SaleContractService saleContractService;

    public SaleContractController(SaleContractService saleContractService) {
        this.saleContractService = saleContractService;
    }

    @PostMapping
    @Operation(summary = "Create and sign a vehicle sale contract (atomic transaction: contract 1:1 + SOLD status + cancel pending test drives)")
    public ResponseEntity<SaleContractResponse> createSaleContract(@Valid @RequestBody SaleContractRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(saleContractService.createSaleContract(request));
    }

    @GetMapping
    @Operation(summary = "List sale contracts with optional status and advisorId filters")
    public ResponseEntity<List<SaleContractResponse>> getContracts(
            @RequestParam(required = false) ContractStatus status,
            @RequestParam(required = false) Long advisorId) {
        return ResponseEntity.ok(saleContractService.getContracts(status, advisorId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get sale contract details by ID")
    public ResponseEntity<SaleContractResponse> getContractById(@PathVariable Long id) {
        return ResponseEntity.ok(saleContractService.getContractById(id));
    }

    @GetMapping("/car/{carId}")
    @Operation(summary = "Get sale contract associated with a specific car listing")
    public ResponseEntity<SaleContractResponse> getContractByCarId(@PathVariable Long carId) {
        return ResponseEntity.ok(saleContractService.getContractByCarId(carId));
    }

    @PatchMapping("/{id}/pay")
    @Operation(summary = "Confirm payment and transition contract status to PAID")
    public ResponseEntity<SaleContractResponse> markContractAsPaid(@PathVariable Long id) {
        return ResponseEntity.ok(saleContractService.markContractAsPaid(id));
    }

    @GetMapping("/analytics/revenue")
    @Operation(summary = "Get total paid contracts count, revenue, and advisor commissions (Native SQL)")
    public ResponseEntity<RevenueAnalyticsResponse> getRevenueAnalytics() {
        return ResponseEntity.ok(saleContractService.getRevenueAnalytics());
    }
}
