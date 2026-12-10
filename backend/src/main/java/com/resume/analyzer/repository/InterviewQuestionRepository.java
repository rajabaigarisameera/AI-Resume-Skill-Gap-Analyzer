package com.resume.analyzer.repository;

import com.resume.analyzer.entity.InterviewQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterviewQuestionRepository extends JpaRepository<InterviewQuestion, Long> {
    List<InterviewQuestion> findBySkillTopicAndDifficultyLevel(String skillTopic, String difficultyLevel);
    List<InterviewQuestion> findBySkillTopic(String skillTopic);
    List<InterviewQuestion> findByCategory(String category);
    List<InterviewQuestion> findByCategoryAndDifficultyLevel(String category, String difficultyLevel);
    List<InterviewQuestion> findByCategoryAndSkillTopic(String category, String skillTopic);
    List<InterviewQuestion> findByCategoryAndSkillTopicAndDifficultyLevel(String category, String skillTopic, String difficultyLevel);
}
