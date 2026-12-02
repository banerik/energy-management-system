package ro.utcluj.ds.authservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.utcluj.ds.authservice.dto.*;
import ro.utcluj.ds.authservice.service.AuthService;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
@Tag(name = "Authentication Service", description = "Endpoints for user login, registration, and JWT validation")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "User login", description = "Authenticates user and returns JWT token with role claims")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO dto, HttpServletRequest request) {
        try {
            AuthResponseDTO response = authService.login(dto);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return buildError(HttpStatus.UNAUTHORIZED, request.getRequestURI(), e.getMessage(), "AUTH_CREDENTIALS_INVALID");
        }
    }

    @Operation(summary = "User registration", description = "Registers a new user, saves credentials, and returns JWT")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User registered successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error or username taken")
    })
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequestDTO dto, HttpServletRequest request) {
        try {
            AuthResponseDTO response = authService.register(dto);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return buildError(HttpStatus.BAD_REQUEST, request.getRequestURI(), e.getMessage(), "REGISTRATION_CONFLICT");
        }
    }

    @Operation(summary = "Validate JWT token", description = "Validates token and returns parsed claims for Traefik ForwardAuth and client validation")
    @RequestMapping(value = "/validate", method = {RequestMethod.GET, RequestMethod.HEAD, RequestMethod.OPTIONS})
    public ResponseEntity<?> validate(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Forwarded-Method", required = false) String fwdMethod,
            @RequestHeader(value = "X-Forwarded-Uri", required = false) String fwdUri,
            HttpServletRequest request) {

        String method = fwdMethod != null ? fwdMethod : request.getMethod();
        String uri = fwdUri != null ? fwdUri : request.getRequestURI();

        // allow pre-flight options requests
        if ("OPTIONS".equalsIgnoreCase(method)) {
            return ResponseEntity.ok().build();
        }

        // allow swagger endpoints without auth
        if (uri != null && (uri.contains("/swagger-ui") || uri.contains("/v3/api-docs") || uri.contains("/api-docs"))) {
            return ResponseEntity.ok().build();
        }

        // check bearer token
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return buildError(HttpStatus.UNAUTHORIZED, uri, "Authorization header is missing or malformed.", "UNAUTHORIZED");
        }

        String token = authHeader.substring(7);
        TokenValidationDTO validation = authService.validateToken(token);
        if (!validation.isValid()) {
            return buildError(HttpStatus.UNAUTHORIZED, uri, "Token is invalid or expired.", "TOKEN_INVALID");
        }

        // role-based authorization
        String role = validation.getRole().name();
        UUID userId = validation.getUserId();

        if (uri != null) {
            // admin only for user management
            if (uri.startsWith("/users") && !uri.startsWith("/users/swagger-ui") && !uri.startsWith("/users/v3/api-docs")) {
                if (!"ADMIN".equalsIgnoreCase(role)) {
                    return buildError(HttpStatus.FORBIDDEN, uri, "Admin privileges are required for user management.", "ACCESS_DENIED");
                }
            }

            // device routes permissions
            if (uri.startsWith("/devices")) {
                boolean isModifyMethod = "POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method) || "DELETE".equalsIgnoreCase(method);
                if (isModifyMethod && !"ADMIN".equalsIgnoreCase(role)) {
                    return buildError(HttpStatus.FORBIDDEN, uri, "Admin privileges are required for device modifications.", "ACCESS_DENIED");
                }

                // client can only view their own devices
                if (uri.startsWith("/devices/user/")) {
                    String requestedUserIdStr = uri.substring(uri.lastIndexOf("/") + 1);
                    if ("CLIENT".equalsIgnoreCase(role)) {
                        try {
                            UUID requestedUserId = UUID.fromString(requestedUserIdStr);
                            if (!requestedUserId.equals(userId)) {
                                return buildError(HttpStatus.FORBIDDEN, uri, "Access to other accounts is restricted.", "RESOURCE_FORBIDDEN");
                            }
                        } catch (IllegalArgumentException e) {
                            return buildError(HttpStatus.BAD_REQUEST, uri, "Invalid user ID format supplied.", "INVALID_UUID");
                        }
                    }
                }
            }
        }

        return ResponseEntity.ok()
                .header("X-User-Id", userId != null ? userId.toString() : "")
                .header("X-User-Role", role)
                .header("X-User-Name", validation.getUsername())
                .body(validation);
    }

    @Operation(summary = "Internal credential sync", description = "Internal endpoint called by user-service to sync credentials")
    @PostMapping("/internal/credentials")
    public ResponseEntity<Void> syncCredential(@RequestBody InternalCredentialDTO dto) {
        authService.saveInternalCredential(dto);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Internal credential delete", description = "Internal endpoint called by user-service when a user is deleted")
    @DeleteMapping("/internal/credentials/{id}")
    public ResponseEntity<Void> deleteCredential(@PathVariable UUID id) {
        authService.deleteInternalCredential(id);
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<ApiErrorResponse> buildError(HttpStatus status, String path, String message, String errorCode) {
        ApiErrorResponse error = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .path(path)
                .developerMessage(message)
                .errorCode(errorCode)
                .build();
        return ResponseEntity.status(status).body(error);
    }
}
