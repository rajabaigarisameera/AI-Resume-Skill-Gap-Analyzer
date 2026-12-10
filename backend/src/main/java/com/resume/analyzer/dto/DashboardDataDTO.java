package com.resume.analyzer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDataDTO {

    private Long analysisId;
    private BigDecimal matchPercentage;
    private BigDecimal selectionProbability;
    private String competencyLevel;
    private List<String> matchingSkills;
    private List<MissingSkillDTO> missingSkills;
    private Map<String, Integer> skillDistribution;
    private Integer roadmapCompletionPercentage;
    private BigDecimal averageTestScore;
    private LocalDateTime analysisDate;
    private String jobTitle;
    private String companyName;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MissingSkillDTO {
        private String skillName;
        private String importanceLevel;
        private String skillCategory;
    }
}
