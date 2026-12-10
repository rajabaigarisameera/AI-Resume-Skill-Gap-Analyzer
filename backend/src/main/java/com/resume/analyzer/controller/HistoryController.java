package com.resume.analyzer.controller;

import com.resume.analyzer.dto.HistoryItemDTO;
import com.resume.analyzer.service.HistoryService;
import com.resume.analyzer.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/history")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class HistoryController {

    private final HistoryService historyService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<HistoryItemDTO>> getUserHistory(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = userService.getUserByEmail(userDetails.getUsername()).getId();
        List<HistoryItemDTO> history = historyService.getUserHistory(userId);
        return ResponseEntity.ok(history);
    }
}
