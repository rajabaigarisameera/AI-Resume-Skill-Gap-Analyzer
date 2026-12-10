package com.resume.analyzer.controller;

import com.resume.analyzer.dto.ResumeUploadResponse;
import com.resume.analyzer.service.UserService;
import com.resume.analyzer.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class ResumeController {

    private final ResumeService resumeService;
    private final UserService userService;

    @PostMapping("/upload")
    public ResponseEntity<ResumeUploadResponse> uploadResume(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam("file") MultipartFile file) {
        Long userId = userService.getUserByEmail(userDetails.getUsername()).getId();
        ResumeUploadResponse response = resumeService.uploadResume(userId, file);
        return ResponseEntity.ok(response);
    }
}
