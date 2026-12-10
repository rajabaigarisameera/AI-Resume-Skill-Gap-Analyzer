package com.resume.analyzer.controller;

import com.resume.analyzer.dto.RoadmapResponse;
import com.resume.analyzer.service.RoadmapService;
import com.resume.analyzer.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/roadmap")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class RoadmapController {

    private final RoadmapService roadmapService;
    private final UserService userService;

    @GetMapping("/{analysisId}")
    public ResponseEntity<RoadmapResponse> getRoadmap(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long analysisId) {
        Long userId = userService.getUserByEmail(userDetails.getUsername()).getId();
        RoadmapResponse response = roadmapService.getRoadmap(userId, analysisId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/item/{roadmapItemId}")
    public ResponseEntity<Void> updateRoadmapItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long roadmapItemId,
            @RequestBody Map<String, Object> updates) {
        Long userId = userService.getUserByEmail(userDetails.getUsername()).getId();
        String status = (String) updates.get("status");
        Integer completionPercentage = (Integer) updates.get("completionPercentage");
        roadmapService.updateRoadmapItemStatus(userId, roadmapItemId, status, completionPercentage);
        return ResponseEntity.ok().build();
    }
}
