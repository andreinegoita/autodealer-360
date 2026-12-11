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
import ro.autodealer.dto.request.CompleteTestDriveRequest;
import ro.autodealer.dto.request.TestDriveRequest;
import ro.autodealer.dto.response.TestDriveResponse;
import ro.autodealer.model.enums.TestDriveStatus;
import ro.autodealer.service.TestDriveService;

import java.util.List;

@RestController
@RequestMapping("/api/test-drives")
@Tag(name = "4. Test Drives", description = "Schedule, complete, and cancel customer test drives with conflict detection")
public class TestDriveController {

    private final TestDriveService testDriveService;

    public TestDriveController(TestDriveService testDriveService) {
        this.testDriveService = testDriveService;
    }

    @PostMapping
    @Operation(summary = "Schedule a new test drive with automatic vehicle & advisor overlap detection")
    public ResponseEntity<TestDriveResponse> scheduleTestDrive(@Valid @RequestBody TestDriveRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(testDriveService.scheduleTestDrive(request));
    }

    @GetMapping
    @Operation(summary = "List test drives with optional status, customerId, or carId filter")
    public ResponseEntity<List<TestDriveResponse>> getTestDrives(
            @RequestParam(required = false) TestDriveStatus status,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long carId) {
        return ResponseEntity.ok(testDriveService.getTestDrives(status, customerId, carId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get test drive details by ID")
    public ResponseEntity<TestDriveResponse> getTestDriveById(@PathVariable Long id) {
        return ResponseEntity.ok(testDriveService.getTestDriveById(id));
    }

    @PatchMapping("/{id}/complete")
    @Operation(summary = "Mark a scheduled test drive as COMPLETED and store customer feedback")
    public ResponseEntity<TestDriveResponse> completeTestDrive(
            @PathVariable Long id,
            @Valid @RequestBody CompleteTestDriveRequest request) {
        return ResponseEntity.ok(testDriveService.completeTestDrive(id, request));
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancel a scheduled test drive")
    public ResponseEntity<TestDriveResponse> cancelTestDrive(@PathVariable Long id) {
        return ResponseEntity.ok(testDriveService.cancelTestDrive(id));
    }
}
