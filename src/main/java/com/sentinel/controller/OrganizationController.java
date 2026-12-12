package com.sentinel.controller;

import com.sentinel.dto.*;
import com.sentinel.service.OrganizationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/organizations")
public class OrganizationController {

    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    @PostMapping
    public ResponseEntity<OrganizationResponse> createOrganization(@Valid @RequestBody OrganizationRequest request) {
        OrganizationResponse response = organizationService.createOrganization(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<OrganizationResponse>> getUserOrganizations() {
        List<OrganizationResponse> list = organizationService.getUserOrganizations();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrganizationResponse> getOrganizationById(@PathVariable Long id) {
        OrganizationResponse response = organizationService.getOrganizationById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/dashboard")
    public ResponseEntity<OrganizationDashboardResponse> getOrganizationDashboard(@PathVariable Long id) {
        OrganizationDashboardResponse response = organizationService.getOrganizationDashboard(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/members")
    public ResponseEntity<OrgMemberResponse> addMember(
            @PathVariable Long id,
            @Valid @RequestBody OrgMemberRequest request) {
        OrgMemberResponse response = organizationService.addMember(id, request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}/members")
    public ResponseEntity<List<OrgMemberResponse>> getMembers(@PathVariable Long id) {
        List<OrgMemberResponse> members = organizationService.getOrganizationMembers(id);
        return ResponseEntity.ok(members);
    }

    @DeleteMapping("/{id}/members/{userId}")
    public ResponseEntity<Map<String, Object>> removeMember(
            @PathVariable Long id,
            @PathVariable Long userId) {
        organizationService.removeMember(id, userId);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Member was removed from the organization"
        ));
    }

    @GetMapping("/{id}/keys")
    public ResponseEntity<List<ApiKeyResponse>> getOrganizationKeys(@PathVariable Long id) {
        List<ApiKeyResponse> keys = organizationService.getOrganizationKeys(id);
        return ResponseEntity.ok(keys);
    }
}

