package com.example.Start_up_crm_client_service.controller;

import com.example.Start_up_crm_client_service.dto.ApiResponse;
import com.example.Start_up_crm_client_service.dto.PolicyDocumentResponse;
import com.example.Start_up_crm_client_service.dto.PolicyStatusUpdateRequest;
import com.example.Start_up_crm_client_service.exception.PolicyNotFoundException;
import com.example.Start_up_crm_client_service.exception.PolicyStorageException;
import com.example.Start_up_crm_client_service.security.JwtPrincipal;
import com.example.Start_up_crm_client_service.service.PolicyDocumentService;
import com.example.Start_up_crm_client_service.service.PolicyFilePayload;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.net.URLEncoder;
import java.util.List;
import java.util.Set;

/**
 * Policies Repository backend APIs.
 *
 * Base path "/api/v1/permissions/policies" is already:
 *  - routed by the API Gateway (route[33]: Path=/api/v1/permissions/**)
 *  - secured by the existing WebSecurityConfig
 *      (.requestMatchers("/api/v1/permissions/**").hasAnyAuthority("ROLE_USER","ROLE_EMP","ROLE_ADMIN","ROLE_ORG"))
 *
 * So NO changes were required in the Gateway or WebSecurityConfig — every
 * authenticated employee/HR/admin request already reaches this controller,
 * and unauthenticated requests are already rejected (401) upstream.
 *
 * This controller is fully self-contained: its own exception handling lives
 * here (no shared GlobalExceptionHandler file touched).
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/permissions/policies")
@RequiredArgsConstructor
public class PolicyDocumentController {

    private static final Set<String> PRIVILEGED_AUTHORITIES = Set.of("ROLE_ORG", "ROLE_ADMIN");

    private final PolicyDocumentService policyDocumentService;

    // ── Scenario 1: Retrieve Policy Documents (employees) ──────────────
    @GetMapping
    public ResponseEntity<ApiResponse<List<PolicyDocumentResponse>>> getPublishedPolicies(HttpServletRequest request) {
        List<PolicyDocumentResponse> policies = absolutize(policyDocumentService.getPublishedPolicies(), request);
        return ResponseEntity.ok(ApiResponse.success("Policy documents retrieved successfully", policies, 200));
    }

    // ── HR/Admin management listing (all statuses) ─────────────────────
    @GetMapping("/admin/all")
    @PreAuthorize("hasAnyAuthority('ROLE_ORG','ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<List<PolicyDocumentResponse>>> getAllPoliciesForAdmin(HttpServletRequest request) {
        List<PolicyDocumentResponse> policies = absolutize(policyDocumentService.getAllPoliciesForAdmin(), request);
        return ResponseEntity.ok(ApiResponse.success("All policy documents retrieved successfully", policies, 200));
    }

    // ── Scenario 2: View Policy Document (stream inline) ────────────────
    @GetMapping("/{id}/view")
    public ResponseEntity<Resource> viewPolicy(@PathVariable Long id, Authentication authentication) {
        boolean privileged = isPrivileged(authentication);
        PolicyFilePayload payload = policyDocumentService.getPolicyForView(id, privileged);
        return streamFile(payload, false);
    }

    // ── Scenario 3: Download Policy Document ─────────────────────────────
    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadPolicy(@PathVariable Long id, Authentication authentication) {
        boolean privileged = isPrivileged(authentication);
        PolicyFilePayload payload = policyDocumentService.getPolicyForDownload(id, privileged);
        return streamFile(payload, true);
    }

    // ── HR upload (manual storage) ───────────────────────────────────────
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyAuthority('ROLE_ORG','ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<PolicyDocumentResponse>> uploadPolicy(
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("category") String category,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam("file") MultipartFile file,
            Authentication authentication,
            HttpServletRequest request) {

        String uploadedBy = resolveUsername(authentication);
        PolicyDocumentResponse created = policyDocumentService.uploadPolicy(
                title, description, category, status, file, uploadedBy);
        created = absolutize(created, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Policy document uploaded successfully", created, 201));
    }

    // ── HR manage: publish / archive / revert to draft ──────────────────
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyAuthority('ROLE_ORG','ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<PolicyDocumentResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody PolicyStatusUpdateRequest requestBody,
            HttpServletRequest request) {

        PolicyDocumentResponse updated = absolutize(
                policyDocumentService.updateStatus(id, requestBody.getStatus()), request);
        return ResponseEntity.ok(ApiResponse.success("Policy document status updated successfully", updated, 200));
    }

    // ── HR manage: delete ────────────────────────────────────────────────
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ORG','ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deletePolicy(@PathVariable Long id) {
        policyDocumentService.deletePolicy(id);
        return ResponseEntity.ok(ApiResponse.success("Policy document deleted successfully", null, 200));
    }

    // ── Local exception handling (scoped to this controller only) ───────

    @ExceptionHandler(PolicyNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(PolicyNotFoundException ex) {
        log.warn("Policy not found / not accessible: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(ex.getMessage(), HttpStatus.NOT_FOUND.value()));
    }

    @ExceptionHandler(PolicyStorageException.class)
    public ResponseEntity<ApiResponse<Void>> handleStorageError(PolicyStorageException ex) {
        log.error("Policy storage error: {}", ex.getMessage());
        HttpStatus httpStatus = ex.getMessage() != null
                && (ex.getMessage().contains("required")
                    || ex.getMessage().contains("Unsupported")
                    || ex.getMessage().contains("exceeds")
                    || ex.getMessage().contains("empty")
                    || ex.getMessage().contains("Invalid"))
                ? HttpStatus.BAD_REQUEST
                : HttpStatus.INTERNAL_SERVER_ERROR;
        return ResponseEntity.status(httpStatus).body(ApiResponse.error(ex.getMessage(), httpStatus.value()));
    }

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(org.springframework.security.access.AccessDeniedException ex) {
        log.warn("Access denied on policies endpoint: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error("You are not authorized to perform this action", HttpStatus.FORBIDDEN.value()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception ex) {
        log.error("Unexpected error in Policies Repository API", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("An unexpected error occurred while processing the policy document request",
                        HttpStatus.INTERNAL_SERVER_ERROR.value()));
    }

    // ── Helpers ────────────────────────────────────────────────────────

    private ResponseEntity<Resource> streamFile(PolicyFilePayload payload, boolean asAttachment) {
        String disposition = asAttachment ? "attachment" : "inline";
        String encodedFileName = URLEncoder.encode(payload.getOriginalFileName(), StandardCharsets.UTF_8)
                .replace("+", "%20");

        MediaType mediaType;
        try {
            mediaType = MediaType.parseMediaType(payload.getContentType());
        } catch (Exception e) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        disposition + "; filename=\"" + payload.getOriginalFileName() + "\"; filename*=UTF-8''" + encodedFileName)
                .contentLength(payload.getFileSizeBytes())
                .body(payload.getResource());
    }

    private boolean isPrivileged(Authentication authentication) {
        if (authentication == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(PRIVILEGED_AUTHORITIES::contains);
    }

    private String resolveUsername(Authentication authentication) {
        if (authentication == null) {
            return "unknown";
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof JwtPrincipal jwt) {
            return jwt.getUsername();
        }
        return principal.toString();
    }

    /**
     * Rewrites the relative downloadUrl/viewUrl produced by the service layer
     * into an absolute URL, honoring X-Forwarded-* headers set by the API
     * Gateway so links work correctly whether the request came in through
     * the gateway (port 8888) or directly against this service (port 8088).
     */
    private List<PolicyDocumentResponse> absolutize(List<PolicyDocumentResponse> policies, HttpServletRequest request) {
        String base = resolveExternalBaseUrl(request);
        return policies.stream().map(p -> withAbsoluteUrls(p, base)).toList();
    }

    private PolicyDocumentResponse absolutize(PolicyDocumentResponse policy, HttpServletRequest request) {
        return withAbsoluteUrls(policy, resolveExternalBaseUrl(request));
    }

    private PolicyDocumentResponse withAbsoluteUrls(PolicyDocumentResponse policy, String base) {
        policy.setDownloadUrl(base + policy.getDownloadUrl());
        policy.setViewUrl(base + policy.getViewUrl());
        return policy;
    }

    private String resolveExternalBaseUrl(HttpServletRequest request) {
        String proto = firstNonBlank(request.getHeader("X-Forwarded-Proto"), request.getScheme());
        String host = firstNonBlank(request.getHeader("X-Forwarded-Host"), request.getServerName());
        String port = request.getHeader("X-Forwarded-Port");

        if (host != null && host.contains(":")) {
            // X-Forwarded-Host may already include the port.
            return proto + "://" + host;
        }

        String resolvedPort = firstNonBlank(port, String.valueOf(request.getServerPort()));
        boolean defaultPort = ("http".equalsIgnoreCase(proto) && "80".equals(resolvedPort))
                || ("https".equalsIgnoreCase(proto) && "443".equals(resolvedPort));

        return defaultPort ? proto + "://" + host : proto + "://" + host + ":" + resolvedPort;
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}
