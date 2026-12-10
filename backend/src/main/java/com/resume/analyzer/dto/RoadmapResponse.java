package com.resume.analyzer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoadmapResponse {

    private Long analysisId;
    private List<RoadmapItemDTO> roadmapItems;
    private Integer overallCompletionPercentage;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RoadmapItemDTO {
        private Long id;
        private String skillName;
        private Integer learningOrder;
        private String status;
        private Integer estimatedHours;
        private String difficultyLevel;
        private String learningResources;
        private String learningSteps;
        private Integer completionPercentage;
    }
}
