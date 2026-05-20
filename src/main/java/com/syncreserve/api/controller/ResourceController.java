package com.syncreserve.api.controller;

import com.syncreserve.api.handler.ApiResponse;
import com.syncreserve.application.dto.ResourceRequest;
import com.syncreserve.application.dto.ResourceResponse;
import com.syncreserve.domain.model.ResourceCategory;
import com.syncreserve.domain.service.ResourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resources")
@RequiredArgsConstructor
@Tag(name = "Resources", description = "Endpoints for managing corporate resources (rooms, equipment, vehicles)")
@SecurityRequirement(name = "bearerAuth")
public class ResourceController {

    private final ResourceService resourceService;

    @GetMapping
    @Operation(summary = "List all active resources", description = "Returns a paginated list of active resources")
    public ResponseEntity<ApiResponse<Page<ResourceResponse>>> findAll(
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<ResourceResponse> resources = resourceService.findAll(pageable);
        return ResponseEntity.ok(ApiResponse.success(resources));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get resource by ID", description = "Returns details of a specific resource")
    public ResponseEntity<ApiResponse<ResourceResponse>> findById(@PathVariable Long id) {
        ResourceResponse response = resourceService.findById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "List resources by category", description = "Returns all active resources of a given category")
    public ResponseEntity<ApiResponse<List<ResourceResponse>>> findByCategory(
            @PathVariable ResourceCategory category) {
        List<ResourceResponse> resources = resourceService.findByCategory(category);
        return ResponseEntity.ok(ApiResponse.success(resources));
    }

    @PostMapping
    @Operation(summary = "Create a new resource", description = "Creates a new resource (ADMIN only)")
    public ResponseEntity<ApiResponse<ResourceResponse>> create(@Valid @RequestBody ResourceRequest request) {
        ResourceResponse response = resourceService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a resource", description = "Updates an existing resource (ADMIN only)")
    public ResponseEntity<ApiResponse<ResourceResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody ResourceRequest request) {
        ResourceResponse response = resourceService.update(id, request);
        return ResponseEntity.ok(ApiResponse.success("Resource updated", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a resource", description = "Soft deletes a resource (ADMIN only)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        resourceService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Resource deleted successfully", null));
    }
}