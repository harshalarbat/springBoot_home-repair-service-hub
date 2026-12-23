package edu.sst.homerepairservicehub.controller;

import edu.sst.homerepairservicehub.dto.RepairRequestCreateRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestPatchRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestReplaceRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestResponse;
import edu.sst.homerepairservicehub.service.RepairRequestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/listings")
public class RepairRequestController {

    private final RepairRequestService service;

    public RepairRequestController(RepairRequestService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<RepairRequestResponse> create(@Valid @RequestBody RepairRequestCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public ResponseEntity<List<RepairRequestResponse>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RepairRequestResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RepairRequestResponse> replace(@PathVariable Long id,
            @Valid @RequestBody RepairRequestReplaceRequest request) {
        return ResponseEntity.ok(service.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<RepairRequestResponse> patch(@PathVariable Long id,
            @RequestBody RepairRequestPatchRequest request) {
        return ResponseEntity.ok(service.patch(id, request));
    }

    @GetMapping("/search")
    public ResponseEntity<List<RepairRequestResponse>> searchByTag(@RequestParam String tag) {
        return ResponseEntity.ok(service.searchByTag(tag));
    }

    @GetMapping("/by-owner/{ownerId}")
    public ResponseEntity<List<RepairRequestResponse>> findByOwnerId(@PathVariable Long ownerId) {
        return ResponseEntity.ok(service.findByOwnerId(ownerId));
    }
}
