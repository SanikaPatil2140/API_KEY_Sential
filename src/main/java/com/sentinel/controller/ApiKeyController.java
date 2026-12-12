package com.sentinel.controller;

import com.sentinel.dto.ApiKeyRenewalRequest;
import com.sentinel.dto.ApiKeyRequest;
import com.sentinel.dto.ApiKeyResponse;
import com.sentinel.dto.RenewalHistoryResponse;
import com.sentinel.entity.enums.Environment;
import com.sentinel.entity.enums.KeyStatus;
import com.sentinel.service.ApiKeyRenewalService;
import com.sentinel.service.ApiKeyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/keys")
public class ApiKeyController {

    private final ApiKeyService apiKeyService;
    private final ApiKeyRenewalService renewalService;

    public ApiKeyController(ApiKeyService apiKeyService, ApiKeyRenewalService renewalService) {
        this.apiKeyService = apiKeyService;
        this.renewalService = renewalService;
    }

    @PostMapping
    public ResponseEntity<ApiKeyResponse> createApiKey(@Valid @RequestBody ApiKeyRequest request) {
        ApiKeyResponse response = apiKeyService.createApiKey(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ApiKeyResponse>> getAllKeys(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Environment environment,
            @RequestParam(required = false) KeyStatus status,
            @RequestParam(defaultValue = "expirationDate") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        List<ApiKeyResponse> keys = apiKeyService.getUserApiKeys(query, environment, status, sortBy, sortDir);
        return ResponseEntity.ok(keys);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiKeyResponse> getKeyById(@PathVariable Long id) {
        ApiKeyResponse key = apiKeyService.getApiKeyById(id);
        return ResponseEntity.ok(key);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiKeyResponse> updateApiKey(
            @PathVariable Long id,
            @Valid @RequestBody ApiKeyRequest request) {
        ApiKeyResponse updated = apiKeyService.updateApiKey(id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteApiKey(@PathVariable Long id) {
        apiKeyService.deleteApiKey(id);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "API Key #" + id + " was deleted successfully"
        ));
    }

    @GetMapping("/expiring")
    public ResponseEntity<List<ApiKeyResponse>> getExpiringKeys(
            @RequestParam(defaultValue = "30") int days) {
        List<ApiKeyResponse> keys = apiKeyService.getExpiringKeys(days);
        return ResponseEntity.ok(keys);
    }

    @GetMapping("/expired")
    public ResponseEntity<List<ApiKeyResponse>> getExpiredKeys() {
        List<ApiKeyResponse> keys = apiKeyService.getExpiredKeys();
        return ResponseEntity.ok(keys);
    }

    @PostMapping("/{id}/renew")
    public ResponseEntity<ApiKeyResponse> renewApiKey(
            @PathVariable Long id,
            @Valid @RequestBody ApiKeyRenewalRequest request) {
        ApiKeyResponse renewed = renewalService.renewApiKey(id, request);
        return ResponseEntity.ok(renewed);
    }

    @GetMapping("/{id}/renewals")
    public ResponseEntity<List<RenewalHistoryResponse>> getRenewalsForKey(@PathVariable Long id) {
        List<RenewalHistoryResponse> history = renewalService.getRenewalsForKey(id);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/renewals/all")
    public ResponseEntity<List<RenewalHistoryResponse>> getAllUserRenewals() {
        List<RenewalHistoryResponse> history = renewalService.getAllUserRenewals();
        return ResponseEntity.ok(history);
    }
}
