package com.resume.analyzer.repository;

import com.resume.analyzer.entity.UserProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserProgressRepository extends JpaRepository<UserProgress, Long> {
    List<UserProgress> findByUserIdOrderByLastUpdatedDesc(Long userId);
    List<UserProgress> findByUserIdAndAnalysisId(Long userId, Long analysisId);
    Optional<UserProgress> findByUserIdAndSkillName(Long userId, String skillName);
}
