package com.resume.analyzer.service;

import com.resume.analyzer.dto.RoadmapResponse;
import com.resume.analyzer.entity.LearningRoadmap;
import com.resume.analyzer.entity.ResumeAnalysis;
import com.resume.analyzer.entity.UserProgress;
import com.resume.analyzer.exception.ResourceNotFoundException;
import com.resume.analyzer.repository.LearningRoadmapRepository;
import com.resume.analyzer.repository.ResumeAnalysisRepository;
import com.resume.analyzer.repository.UserProgressRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RoadmapService {

    private final LearningRoadmapRepository learningRoadmapRepository;
    private final ResumeAnalysisRepository analysisRepository;
    private final UserProgressRepository userProgressRepository;
    private final ObjectMapper objectMapper;

    public RoadmapResponse getRoadmap(Long userId, Long analysisId) {
        System.out.println("=== ROADMAP API DEBUG ===");
        System.out.println("Fetching roadmap for userId: " + userId + ", analysisId: " + analysisId);
        
        ResumeAnalysis analysis = analysisRepository.findByUserIdAndId(userId, analysisId)
                .orElseThrow(() -> new ResourceNotFoundException("Analysis not found"));

        System.out.println("Analysis found: " + analysis.getId());
        
        List<LearningRoadmap> roadmaps = learningRoadmapRepository.findByAnalysisIdOrderByLearningOrderAsc(analysisId);
        System.out.println("Number of roadmap items found: " + roadmaps.size());
        
        List<RoadmapResponse.RoadmapItemDTO> roadmapItems = new ArrayList<>();

        for (LearningRoadmap roadmap : roadmaps) {
            System.out.println("Processing roadmap item: " + roadmap.getSkillName());
            RoadmapResponse.RoadmapItemDTO item = new RoadmapResponse.RoadmapItemDTO();
            item.setId(roadmap.getId());
            item.setSkillName(roadmap.getSkillName());
            item.setLearningOrder(roadmap.getLearningOrder());
            item.setStatus(roadmap.getStatus());
            item.setEstimatedHours(roadmap.getEstimatedHours());
            item.setDifficultyLevel(roadmap.getDifficultyLevel());
            item.setCompletionPercentage(roadmap.getCompletionPercentage());
            
            // Return learning resources as JSON string (not parsed)
            item.setLearningResources(roadmap.getLearningResources());
            System.out.println("Learning resources for " + roadmap.getSkillName() + ": " + roadmap.getLearningResources());
            
            // Return learning steps
            item.setLearningSteps(roadmap.getLearningSteps());
            System.out.println("Learning steps for " + roadmap.getSkillName() + ": " + (roadmap.getLearningSteps() != null ? roadmap.getLearningSteps().substring(0, Math.min(100, roadmap.getLearningSteps().length())) : "null"));

            roadmapItems.add(item);
        }

        // Calculate overall completion
        int totalItems = roadmaps.size();
        int totalCompletion = roadmaps.stream()
                .mapToInt(LearningRoadmap::getCompletionPercentage)
                .sum();
        int overallCompletion = totalItems > 0 ? totalCompletion / totalItems : 0;

        RoadmapResponse response = new RoadmapResponse();
        response.setAnalysisId(analysisId);
        response.setRoadmapItems(roadmapItems);
        response.setOverallCompletionPercentage(overallCompletion);

        System.out.println("Roadmap response prepared with " + roadmapItems.size() + " items");
        return response;
    }

    @Transactional
    public void updateRoadmapItemStatus(Long userId, Long roadmapItemId, String status, Integer completionPercentage) {
        LearningRoadmap roadmap = learningRoadmapRepository.findById(roadmapItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Roadmap item not found"));

        // Verify user owns this roadmap
        if (!roadmap.getAnalysis().getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized access");
        }

        roadmap.setStatus(status);
        roadmap.setCompletionPercentage(completionPercentage != null ? completionPercentage : 
                "COMPLETED".equals(status) ? 100 : 0);
        learningRoadmapRepository.save(roadmap);

        // Update user progress
        UserProgress progress = userProgressRepository.findByUserIdAndSkillName(
                userId, roadmap.getSkillName()).orElse(new UserProgress());

        progress.setUser(roadmap.getAnalysis().getUser());
        progress.setAnalysis(roadmap.getAnalysis());
        progress.setSkillName(roadmap.getSkillName());
        progress.setStatus(status);
        progress.setCompletionPercentage(roadmap.getCompletionPercentage());
        userProgressRepository.save(progress);
    }
}
