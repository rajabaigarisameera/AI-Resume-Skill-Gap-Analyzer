package com.resume.analyzer.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "learning_roadmaps")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LearningRoadmap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "analysis_id", nullable = false)
    private ResumeAnalysis analysis;

    @Column(nullable = false)
    private String skillName;

    @Column(name = "learning_order", nullable = false)
    private Integer learningOrder;

    private String status = "NOT_STARTED";

    @Column(name = "estimated_hours")
    private Integer estimatedHours;

    @Column(name = "difficulty_level")
    private String difficultyLevel;

    @Column(columnDefinition = "TEXT")
    private String learningResources;

    @Column(columnDefinition = "TEXT")
    private String learningSteps;

    @Column(name = "completion_percentage")
    private Integer completionPercentage = 0;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
