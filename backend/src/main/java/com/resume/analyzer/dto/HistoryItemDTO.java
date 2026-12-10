package com.resume.analyzer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HistoryItemDTO {

    private Long analysisId;
    private String resumeFileName;
    private String jobTitle;
    private String companyName;
    private BigDecimal matchPercentage;
    private BigDecimal selectionProbability;
    private LocalDateTime analysisDate;
}
