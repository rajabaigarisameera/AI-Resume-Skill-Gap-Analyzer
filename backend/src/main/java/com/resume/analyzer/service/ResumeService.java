package com.resume.analyzer.service;

import com.resume.analyzer.dto.ResumeUploadResponse;
import com.resume.analyzer.entity.*;
import com.resume.analyzer.exception.ResourceNotFoundException;
import com.resume.analyzer.repository.*;
import com.resume.analyzer.util.NlpServiceClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final NlpServiceClient nlpServiceClient;
    private final ObjectMapper objectMapper;

    private static final String UPLOAD_DIR = "uploads/resumes/";

    @Transactional
    public ResumeUploadResponse uploadResume(Long userId, MultipartFile file) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));

            // Create upload directory if it doesn't exist
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Save file
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), filePath);

            // Extract text using NLP service
            String extractedText = nlpServiceClient.extractTextFromFile(filePath.toString());

            // Parse resume using NLP service
            Map<String, Object> parsedData = nlpServiceClient.parseResume(extractedText);

            // Save resume
            Resume resume = new Resume();
            resume.setUser(user);
            resume.setFileName(file.getOriginalFilename());
            resume.setFilePath(filePath.toString());
            resume.setFileType(file.getContentType());
            resume.setFileSize(file.getSize());
            resume.setExtractedText(extractedText);
            resume = resumeRepository.save(resume);

            // Save parsed data
            saveResumeData(resume, parsedData);

            // Build response
            ResumeUploadResponse response = new ResumeUploadResponse();
            response.setResumeId(resume.getId());
            response.setFileName(resume.getFileName());
            response.setExtractedText(extractedText);
            response.setSkills((List<String>) parsedData.get("skills"));
            response.setEducation(parseEducationList((List<Map<String, String>>) parsedData.get("education")));
            response.setExperience(parseExperienceList((List<Map<String, String>>) parsedData.get("experience")));
            response.setProjects(parseProjectList((List<Map<String, String>>) parsedData.get("projects")));
            response.setCertifications(parseCertificationList((List<Map<String, String>>) parsedData.get("certifications")));
            response.setCreatedAt(resume.getCreatedAt());

            return response;
        } catch (Exception e) {
            throw new RuntimeException("Failed to upload resume: " + e.getMessage(), e);
        }
    }

    private void saveResumeData(Resume resume, Map<String, Object> parsedData) {
        // Initialize lists if null
        if (resume.getSkillList() == null) {
            resume.setSkillList(new ArrayList<>());
        }
        if (resume.getEducationList() == null) {
            resume.setEducationList(new ArrayList<>());
        }
        if (resume.getExperienceList() == null) {
            resume.setExperienceList(new ArrayList<>());
        }
        if (resume.getProjectList() == null) {
            resume.setProjectList(new ArrayList<>());
        }
        if (resume.getCertificationList() == null) {
            resume.setCertificationList(new ArrayList<>());
        }

        // Save skills
        List<String> skills = (List<String>) parsedData.get("skills");
        if (skills != null) {
            for (String skill : skills) {
                ResumeSkill resumeSkill = new ResumeSkill();
                resumeSkill.setResume(resume);
                resumeSkill.setSkillName(skill);
                resumeSkill.setSkillCategory("Technical");
                resume.getSkillList().add(resumeSkill);
            }
        }

        // Save education
        List<Map<String, String>> education = (List<Map<String, String>>) parsedData.get("education");
        if (education != null) {
            for (Map<String, String> edu : education) {
                ResumeEducation resumeEducation = new ResumeEducation();
                resumeEducation.setResume(resume);
                resumeEducation.setInstitution(edu.get("institution"));
                resumeEducation.setDegree(edu.get("degree"));
                resumeEducation.setFieldOfStudy(edu.get("fieldOfStudy"));
                resumeEducation.setGrade(edu.get("grade"));
                resume.getEducationList().add(resumeEducation);
            }
        }

        // Save experience
        List<Map<String, String>> experience = (List<Map<String, String>>) parsedData.get("experience");
        if (experience != null) {
            for (Map<String, String> exp : experience) {
                ResumeExperience resumeExperience = new ResumeExperience();
                resumeExperience.setResume(resume);
                resumeExperience.setCompany(exp.get("company"));
                resumeExperience.setPosition(exp.get("position"));
                resumeExperience.setDescription(exp.get("description"));
                resume.getExperienceList().add(resumeExperience);
            }
        }

        // Save projects
        List<Map<String, String>> projects = (List<Map<String, String>>) parsedData.get("projects");
        if (projects != null) {
            for (Map<String, String> proj : projects) {
                ResumeProject resumeProject = new ResumeProject();
                resumeProject.setResume(resume);
                resumeProject.setProjectName(proj.get("projectName"));
                resumeProject.setDescription(proj.get("description"));
                resumeProject.setTechnologies(proj.get("technologies"));
                resume.getProjectList().add(resumeProject);
            }
        }

        // Save certifications
        List<Map<String, String>> certifications = (List<Map<String, String>>) parsedData.get("certifications");
        if (certifications != null) {
            for (Map<String, String> cert : certifications) {
                ResumeCertification resumeCertification = new ResumeCertification();
                resumeCertification.setResume(resume);
                resumeCertification.setCertificationName(cert.get("certificationName"));
                resumeCertification.setIssuingOrganization(cert.get("issuingOrganization"));
                resumeCertification.setCredentialId(cert.get("credentialId"));
                resume.getCertificationList().add(resumeCertification);
            }
        }

        resumeRepository.save(resume);
    }

    private List<ResumeUploadResponse.EducationDTO> parseEducationList(List<Map<String, String>> educationList) {
        List<ResumeUploadResponse.EducationDTO> result = new ArrayList<>();
        if (educationList != null) {
            for (Map<String, String> edu : educationList) {
                ResumeUploadResponse.EducationDTO dto = new ResumeUploadResponse.EducationDTO();
                dto.setInstitution(edu.get("institution"));
                dto.setDegree(edu.get("degree"));
                dto.setFieldOfStudy(edu.get("fieldOfStudy"));
                dto.setStartDate(edu.get("startDate"));
                dto.setEndDate(edu.get("endDate"));
                dto.setGrade(edu.get("grade"));
                result.add(dto);
            }
        }
        return result;
    }

    private List<ResumeUploadResponse.ExperienceDTO> parseExperienceList(List<Map<String, String>> experienceList) {
        List<ResumeUploadResponse.ExperienceDTO> result = new ArrayList<>();
        if (experienceList != null) {
            for (Map<String, String> exp : experienceList) {
                ResumeUploadResponse.ExperienceDTO dto = new ResumeUploadResponse.ExperienceDTO();
                dto.setCompany(exp.get("company"));
                dto.setPosition(exp.get("position"));
                dto.setStartDate(exp.get("startDate"));
                dto.setEndDate(exp.get("endDate"));
                dto.setDescription(exp.get("description"));
                result.add(dto);
            }
        }
        return result;
    }

    private List<ResumeUploadResponse.ProjectDTO> parseProjectList(List<Map<String, String>> projectList) {
        List<ResumeUploadResponse.ProjectDTO> result = new ArrayList<>();
        if (projectList != null) {
            for (Map<String, String> proj : projectList) {
                ResumeUploadResponse.ProjectDTO dto = new ResumeUploadResponse.ProjectDTO();
                dto.setProjectName(proj.get("projectName"));
                dto.setDescription(proj.get("description"));
                dto.setTechnologies(proj.get("technologies"));
                dto.setStartDate(proj.get("startDate"));
                dto.setEndDate(proj.get("endDate"));
                result.add(dto);
            }
        }
        return result;
    }

    private List<ResumeUploadResponse.CertificationDTO> parseCertificationList(List<Map<String, String>> certificationList) {
        List<ResumeUploadResponse.CertificationDTO> result = new ArrayList<>();
        if (certificationList != null) {
            for (Map<String, String> cert : certificationList) {
                ResumeUploadResponse.CertificationDTO dto = new ResumeUploadResponse.CertificationDTO();
                dto.setCertificationName(cert.get("certificationName"));
                dto.setIssuingOrganization(cert.get("issuingOrganization"));
                dto.setIssueDate(cert.get("issueDate"));
                dto.setExpirationDate(cert.get("expirationDate"));
                result.add(dto);
            }
        }
        return result;
    }

    public Resume getResumeById(Long resumeId) {
        return resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));
    }
}
