package com.resume.analyzer.controller;

import com.resume.analyzer.dto.CourseProgressDTO;
import com.resume.analyzer.service.CourseProgressService;
import com.resume.analyzer.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/course-progress")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class CourseProgressController {

    private final CourseProgressService courseProgressService;
    private final UserService userService;

    @GetMapping("/analysis/{analysisId}")
    public ResponseEntity<List<CourseProgressDTO>> getCourseProgressByAnalysis(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long analysisId) {
        Long userId = userService.getUserByEmail(userDetails.getUsername()).getId();
        List<CourseProgressDTO> progress = courseProgressService.getCourseProgressByAnalysis(userId, analysisId);
        return ResponseEntity.ok(progress);
    }

    @GetMapping("/user")
    public ResponseEntity<List<CourseProgressDTO>> getCourseProgressByUser(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = userService.getUserByEmail(userDetails.getUsername()).getId();
        List<CourseProgressDTO> progress = courseProgressService.getCourseProgressByUser(userId);
        return ResponseEntity.ok(progress);
    }

    @PostMapping
    public ResponseEntity<CourseProgressDTO> createCourseProgress(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam Long analysisId,
            @RequestParam String skillName,
            @RequestParam String courseName) {
        Long userId = userService.getUserByEmail(userDetails.getUsername()).getId();
        CourseProgressDTO progress = courseProgressService.createCourseProgress(userId, analysisId, skillName, courseName);
        return ResponseEntity.ok(progress);
    }

    @PostMapping("/{progressId}/certificate")
    public ResponseEntity<CourseProgressDTO> uploadCertificate(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long progressId,
            @RequestParam("file") MultipartFile file) throws IOException {
        Long userId = userService.getUserByEmail(userDetails.getUsername()).getId();
        CourseProgressDTO progress = courseProgressService.uploadCertificate(userId, progressId, file);
        return ResponseEntity.ok(progress);
    }

    @PutMapping("/{progressId}")
    public ResponseEntity<CourseProgressDTO> updateProgress(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long progressId,
            @RequestBody CourseProgressDTO update) {
        Long userId = userService.getUserByEmail(userDetails.getUsername()).getId();
        CourseProgressDTO progress = courseProgressService.updateProgress(
                userId, progressId, update.getCompletionPercentage(), update.getCompletionStatus());
        return ResponseEntity.ok(progress);
    }

    @GetMapping("/overall/{analysisId}")
    public ResponseEntity<Integer> getOverallProgress(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long analysisId) {
        Long userId = userService.getUserByEmail(userDetails.getUsername()).getId();
        Integer overallProgress = courseProgressService.getOverallProgress(userId, analysisId);
        return ResponseEntity.ok(overallProgress);
    }

    @DeleteMapping("/{progressId}/certificate")
    public ResponseEntity<Void> deleteCertificate(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long progressId) {
        Long userId = userService.getUserByEmail(userDetails.getUsername()).getId();
        courseProgressService.deleteCertificate(userId, progressId);
        return ResponseEntity.ok().build();
    }
}
