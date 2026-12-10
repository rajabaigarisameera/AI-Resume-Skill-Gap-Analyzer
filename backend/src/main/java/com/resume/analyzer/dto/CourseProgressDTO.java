package com.resume.analyzer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseProgressDTO {
    private Long id;
    private Long analysisId;
    private String skillName;
    private String courseName;
    private Integer completionPercentage;
    private String completionStatus;
    private String certificatePath;
    private LocalDateTime certificateUploadedAt;
    private LocalDateTime completedAt;
    private Integer estimatedHours;
    private String difficultyLevel;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
