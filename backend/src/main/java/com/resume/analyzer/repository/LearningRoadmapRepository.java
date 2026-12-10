package com.resume.analyzer.repository;

import com.resume.analyzer.entity.LearningRoadmap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LearningRoadmapRepository extends JpaRepository<LearningRoadmap, Long> {
    List<LearningRoadmap> findByAnalysisIdOrderByLearningOrderAsc(Long analysisId);
}
