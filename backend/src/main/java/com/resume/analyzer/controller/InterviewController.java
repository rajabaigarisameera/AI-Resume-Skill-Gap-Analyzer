package com.resume.analyzer.controller;

import com.resume.analyzer.dto.InterviewQuestionDTO;
import com.resume.analyzer.dto.TestResultDTO;
import com.resume.analyzer.dto.TestSubmissionDTO;
import com.resume.analyzer.service.InterviewService;
import com.resume.analyzer.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interview")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class InterviewController {

    private final InterviewService interviewService;
    private final UserService userService;

    @GetMapping("/questions")
    public ResponseEntity<List<InterviewQuestionDTO>> getQuestions(
            @RequestParam String category,
            @RequestParam(required = false) String skillTopic,
            @RequestParam(required = false) String difficultyLevel) {
        List<InterviewQuestionDTO> questions = interviewService.getQuestions(category, skillTopic, difficultyLevel);
        return ResponseEntity.ok(questions);
    }

    @PostMapping("/submit")
    public ResponseEntity<TestResultDTO> submitTest(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody TestSubmissionDTO submission) {
        Long userId = userService.getUserByEmail(userDetails.getUsername()).getId();
        TestResultDTO result = interviewService.submitTest(userId, submission);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/history")
    public ResponseEntity<List<TestResultDTO>> getTestHistory(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = userService.getUserByEmail(userDetails.getUsername()).getId();
        List<TestResultDTO> history = interviewService.getTestHistory(userId);
        return ResponseEntity.ok(history);
    }
}
