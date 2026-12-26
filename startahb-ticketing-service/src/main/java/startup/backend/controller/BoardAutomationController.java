
package startup.backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import startup.backend.dto.AutomationExecutionResponse;
import startup.backend.dto.request.AutomationCreateRequest;
import startup.backend.dto.request.AutomationEnabledRequest;
import startup.backend.dto.response.AutomationResponse;
import startup.backend.dto.request.AutomationSetupRequest;
import startup.backend.service.BoardAutomationService;
import startup.backend.util.JwtTokenUtil;

import java.util.List;

@RestController
@RequestMapping("/api/boards/{boardId}/automations")
@RequiredArgsConstructor
public class BoardAutomationController {

    private final BoardAutomationService automationService;
    private final JwtTokenUtil jwtTokenUtil;

    @GetMapping
    public ResponseEntity<List<AutomationResponse>> getAutomations(
            @PathVariable Long boardId,
            HttpServletRequest request) {

        Long userId = jwtTokenUtil.getUserIdFromRequest(request);

        return ResponseEntity.ok(
                automationService.getAutomations(boardId, userId));
    }

    @GetMapping("/{automationId}")
    public ResponseEntity<AutomationResponse> getAutomation(
            @PathVariable Long boardId,
            @PathVariable Long automationId,
            HttpServletRequest request) {

        Long userId = jwtTokenUtil.getUserIdFromRequest(request);

        return ResponseEntity.ok(
                automationService.getAutomation(
                        boardId, automationId, userId));
    }

    @PostMapping
    public ResponseEntity<AutomationResponse> createAutomation(
            @PathVariable Long boardId,
            @Valid @RequestBody AutomationCreateRequest body,
            HttpServletRequest request) {

        Long userId = jwtTokenUtil.getUserIdFromRequest(request);

        AutomationResponse response =
                automationService.createAutomation(
                        boardId, userId, body);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @PatchMapping("/{automationId}/setup")
    public ResponseEntity<AutomationResponse> updateSetup(
            @PathVariable Long boardId,
            @PathVariable Long automationId,
            @Valid @RequestBody AutomationSetupRequest body,
            HttpServletRequest request) {

        Long userId = jwtTokenUtil.getUserIdFromRequest(request);

        return ResponseEntity.ok(
                automationService.updateSetup(
                        boardId,
                        automationId,
                        userId,
                        body.getConfigured()));
    }

    @PatchMapping("/{automationId}/enabled")
    public ResponseEntity<AutomationResponse> updateEnabled(
            @PathVariable Long boardId,
            @PathVariable Long automationId,
            @Valid @RequestBody AutomationEnabledRequest body,
            HttpServletRequest request) {

        Long userId = jwtTokenUtil.getUserIdFromRequest(request);

        return ResponseEntity.ok(
                automationService.updateEnabled(
                        boardId,
                        automationId,
                        userId,
                        body.getEnabled()));
    }


    @PostMapping("/{automationId}/executions/dry-run")
    public ResponseEntity<AutomationExecutionResponse> executeDryRun(
            @PathVariable Long boardId,
            @PathVariable Long automationId,
            HttpServletRequest request) {

        Long userId = jwtTokenUtil.getUserIdFromRequest(request);

        AutomationExecutionResponse response = automationService.executeDryRun(boardId, automationId, userId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{automationId}/executions")
    public ResponseEntity<List<AutomationExecutionResponse>>
    getExecutionHistory(
            @PathVariable Long boardId,
            @PathVariable Long automationId,
            HttpServletRequest request) {

        Long userId = jwtTokenUtil.getUserIdFromRequest(request);

        return ResponseEntity.ok(automationService.getExecutionHistory(boardId, automationId, userId));
    }

    @GetMapping("/{automationId}/executions/{executionId}")
    public ResponseEntity<AutomationExecutionResponse> getExecution(
            @PathVariable Long boardId,
            @PathVariable Long automationId,
            @PathVariable Long executionId,
            HttpServletRequest request) {

        Long userId = jwtTokenUtil.getUserIdFromRequest(request);

        return ResponseEntity.ok(automationService.getExecution(boardId, automationId, executionId, userId));
    }

}
