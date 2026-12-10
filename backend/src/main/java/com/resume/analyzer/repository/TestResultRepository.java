package com.resume.analyzer.repository;

import com.resume.analyzer.entity.TestResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestResultRepository extends JpaRepository<TestResult, Long> {
    List<TestResult> findByUserIdOrderByTestDateDesc(Long userId);
    List<TestResult> findByAnalysisIdOrderByTestDateDesc(Long analysisId);
    List<TestResult> findByUserIdAndSkillTopic(Long userId, String skillTopic);
}
