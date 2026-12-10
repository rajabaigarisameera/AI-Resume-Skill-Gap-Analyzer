package com.resume.analyzer.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestSubmissionDTO {

    private Long analysisId;

    @NotNull(message = "Skill topic is required")
    private String skillTopic;

    @NotNull(message = "Answers are required")
    private Map<Long, String> answers;
}
