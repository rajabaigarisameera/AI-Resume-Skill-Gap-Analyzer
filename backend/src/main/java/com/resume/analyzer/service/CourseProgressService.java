package com.resume.analyzer.service;

import com.resume.analyzer.dto.CourseProgressDTO;
import com.resume.analyzer.entity.CourseProgress;
import com.resume.analyzer.entity.ResumeAnalysis;
import com.resume.analyzer.entity.User;
import com.resume.analyzer.exception.ResourceNotFoundException;
import com.resume.analyzer.repository.CourseProgressRepository;
import com.resume.analyzer.repository.ResumeAnalysisRepository;
import com.resume.analyzer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseProgressService {

    private final CourseProgressRepository courseProgressRepository;
    private final ResumeAnalysisRepository analysisRepository;
    private final UserRepository userRepository;

    private static final String CERTIFICATE_UPLOAD_DIR = "uploads/certificates/";

    public List<CourseProgressDTO> getCourseProgressByAnalysis(Long userId, Long analysisId) {
        ResumeAnalysis analysis = analysisRepository.findByUserIdAndId(userId, analysisId)
                .orElseThrow(() -> new ResourceNotFoundException("Analysis not found"));
        return courseProgressRepository.findByAnalysisId(analysisId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<CourseProgressDTO> getCourseProgressByUser(Long userId) {
        return courseProgressRepository.findByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public CourseProgressDTO createCourseProgress(Long userId, Long analysisId, String skillName, String courseName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        ResumeAnalysis analysis = analysisRepository.findByUserIdAndId(userId, analysisId)
                .orElseThrow(() -> new ResourceNotFoundException("Analysis not found"));

        CourseProgress progress = new CourseProgress();
        progress.setAnalysis(analysis);
        progress.setUser(user);
        progress.setSkillName(skillName);
        progress.setCourseName(courseName);
        progress.setCompletionPercentage(0);
        progress.setCompletionStatus("NOT_STARTED");
        progress.setEstimatedHours(20);
        progress.setDifficultyLevel("Medium");

        return convertToDTO(courseProgressRepository.save(progress));
    }

    @Transactional
    public CourseProgressDTO uploadCertificate(Long userId, Long progressId, MultipartFile file) throws IOException {
        CourseProgress progress = courseProgressRepository.findById(progressId)
                .orElseThrow(() -> new ResourceNotFoundException("Course progress not found"));

        if (!progress.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized access");
        }

        // Create upload directory if it doesn't exist
        Path uploadPath = Paths.get(CERTIFICATE_UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Save file
        String fileName = progressId + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath);

        // Update progress
        progress.setCertificatePath(filePath.toString());
        progress.setCertificateUploadedAt(LocalDateTime.now());
        progress.setCompletionPercentage(100);
        progress.setCompletionStatus("COMPLETED");
        progress.setCompletedAt(LocalDateTime.now());

        return convertToDTO(courseProgressRepository.save(progress));
    }

    @Transactional
    public CourseProgressDTO updateProgress(Long userId, Long progressId, Integer completionPercentage, String status) {
        CourseProgress progress = courseProgressRepository.findById(progressId)
                .orElseThrow(() -> new ResourceNotFoundException("Course progress not found"));

        if (!progress.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized access");
        }

        progress.setCompletionPercentage(completionPercentage);
        progress.setCompletionStatus(status);

        if (completionPercentage == 100 && "COMPLETED".equals(status)) {
            progress.setCompletedAt(LocalDateTime.now());
        }

        return convertToDTO(courseProgressRepository.save(progress));
    }

    public Integer getOverallProgress(Long userId, Long analysisId) {
        List<CourseProgress> progressList = courseProgressRepository.findByAnalysisId(analysisId);
        if (progressList.isEmpty()) {
            return 0;
        }

        long completedCount = progressList.stream()
                .filter(p -> "COMPLETED".equals(p.getCompletionStatus()))
                .count();

        return (int) ((completedCount * 100) / progressList.size());
    }

    @Transactional
    public void deleteCertificate(Long userId, Long progressId) {
        CourseProgress progress = courseProgressRepository.findById(progressId)
                .orElseThrow(() -> new ResourceNotFoundException("Course progress not found"));

        if (!progress.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized access");
        }

        // Delete file if exists
        if (progress.getCertificatePath() != null) {
            try {
                Files.deleteIfExists(Paths.get(progress.getCertificatePath()));
            } catch (IOException e) {
                // Log error but continue
            }
        }

        progress.setCertificatePath(null);
        progress.setCertificateUploadedAt(null);
        progress.setCompletionPercentage(0);
        progress.setCompletionStatus("NOT_STARTED");
        progress.setCompletedAt(null);

        courseProgressRepository.save(progress);
    }

    private CourseProgressDTO convertToDTO(CourseProgress progress) {
        CourseProgressDTO dto = new CourseProgressDTO();
        dto.setId(progress.getId());
        dto.setAnalysisId(progress.getAnalysis().getId());
        dto.setSkillName(progress.getSkillName());
        dto.setCourseName(progress.getCourseName());
        dto.setCompletionPercentage(progress.getCompletionPercentage());
        dto.setCompletionStatus(progress.getCompletionStatus());
        dto.setCertificatePath(progress.getCertificatePath());
        dto.setCertificateUploadedAt(progress.getCertificateUploadedAt());
        dto.setCompletedAt(progress.getCompletedAt());
        dto.setEstimatedHours(progress.getEstimatedHours());
        dto.setDifficultyLevel(progress.getDifficultyLevel());
        dto.setCreatedAt(progress.getCreatedAt());
        dto.setUpdatedAt(progress.getUpdatedAt());
        return dto;
    }
}
