package com.resume.analyzer.controller;

import com.resume.analyzer.dto.AnalysisRequest;
import com.resume.analyzer.dto.AnalysisResponse;
import com.resume.analyzer.dto.DashboardDataDTO;
import com.resume.analyzer.service.AnalysisService;
import com.resume.analyzer.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analysis")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class AnalysisController {

    private final AnalysisService analysisService;
    private final UserService userService;

    @PostMapping("/analyze")
    public ResponseEntity<AnalysisResponse> analyzeResume(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AnalysisRequest request) {
        Long userId = userService.getUserByEmail(userDetails.getUsername()).getId();
        AnalysisResponse response = analysisService.analyzeResume(userId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/dashboard/{analysisId}")
    public ResponseEntity<DashboardDataDTO> getDashboardData(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long analysisId) {
        Long userId = userService.getUserByEmail(userDetails.getUsername()).getId();
        DashboardDataDTO data = analysisService.getDashboardData(userId, analysisId);
        return ResponseEntity.ok(data);
    }
}
