package com.resume.analyzer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestResultDTO {

    private Long testId;
    private String skillTopic;
    private Integer totalQuestions;
    private Integer correctAnswers;
    private BigDecimal score;
    private String difficultyLevel;
    private LocalDateTime testDate;
}
