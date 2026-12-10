package com.resume.analyzer.repository;

import com.resume.analyzer.entity.ResumeAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResumeAnalysisRepository extends JpaRepository<ResumeAnalysis, Long> {
    List<ResumeAnalysis> findByUserIdOrderByAnalysisDateDesc(Long userId);
    Optional<ResumeAnalysis> findByUserIdAndId(Long userId, Long id);
    List<ResumeAnalysis> findByResumeIdOrderByAnalysisDateDesc(Long resumeId);
}
