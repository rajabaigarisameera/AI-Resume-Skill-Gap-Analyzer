package com.resume.analyzer.service;

import com.resume.analyzer.dto.HistoryItemDTO;
import com.resume.analyzer.entity.ResumeAnalysis;
import com.resume.analyzer.repository.ResumeAnalysisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HistoryService {

    private final ResumeAnalysisRepository analysisRepository;

    public List<HistoryItemDTO> getUserHistory(Long userId) {
        List<ResumeAnalysis> analyses = analysisRepository.findByUserIdOrderByAnalysisDateDesc(userId);
        List<HistoryItemDTO> historyItems = new ArrayList<>();

        for (ResumeAnalysis analysis : analyses) {
            HistoryItemDTO item = new HistoryItemDTO();
            item.setAnalysisId(analysis.getId());
            item.setResumeFileName(analysis.getResume().getFileName());
            item.setJobTitle(analysis.getJobDescription().getJobTitle());
            item.setCompanyName(analysis.getJobDescription().getCompanyName());
            item.setMatchPercentage(analysis.getMatchPercentage());
            item.setSelectionProbability(analysis.getSelectionProbability());
            item.setAnalysisDate(analysis.getAnalysisDate());
            historyItems.add(item);
        }

        return historyItems;
    }
}
