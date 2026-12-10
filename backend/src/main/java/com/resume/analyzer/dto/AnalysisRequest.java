package com.resume.analyzer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisRequest {

    @NotNull(message = "Resume ID is required")
    private Long resumeId;

    @NotBlank(message = "Job title is required")
    private String jobTitle;

    private String companyName;

    @NotBlank(message = "Job description is required")
    private String description;

    private String requiredSkills;
    private Integer requiredExperience;
    private String salaryRange;
    private String location;
    private String jobType;
}
