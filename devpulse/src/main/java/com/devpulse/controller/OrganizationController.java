package com.devpulse.controller;

import com.devpulse.dto.ApiResponse;
import com.devpulse.entity.Organization;
import com.devpulse.service.OrganizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/organizations")
@RequiredArgsConstructor
public class OrganizationController {

    private final OrganizationService organizationService;

    @PostMapping
    public ResponseEntity<ApiResponse<Organization>> create(
            @RequestParam String name,
            @RequestParam String slug) {
        Organization org = organizationService.createOrganization(name, slug);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Organization created", org));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Organization>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok("Organizations fetched", organizationService.getAllOrganizations()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Organization>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Organization fetched", organizationService.getById(id)));
    }
}