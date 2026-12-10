package com.resume.analyzer.repository;

import com.resume.analyzer.entity.CourseProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseProgressRepository extends JpaRepository<CourseProgress, Long> {

    List<CourseProgress> findByAnalysisId(Long analysisId);

    List<CourseProgress> findByUserId(Long userId);

    Optional<CourseProgress> findByAnalysisIdAndSkillName(Long analysisId, String skillName);

    List<CourseProgress> findByUserIdAndCompletionStatus(Long userId, String completionStatus);

    long countByUserIdAndCompletionStatus(Long userId, String completionStatus);
}
