package com.resume.analyzer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InterviewQuestionDTO {

    private Long id;
    private String skillTopic;
    private String category;
    private String questionText;
    private String questionType;
    private String difficultyLevel;
    private List<String> options;
    private String correctAnswer;
    private String explanation;
}
