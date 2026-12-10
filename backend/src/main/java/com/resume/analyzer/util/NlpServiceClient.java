package com.resume.analyzer.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class NlpServiceClient {

    @Value("${nlp.service.url}")
    private String nlpServiceUrl;

    private final OkHttpClient httpClient = new OkHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String extractTextFromFile(String filePath) {
        try {
            java.nio.file.Path path = java.nio.file.Paths.get(filePath);
            if (!java.nio.file.Files.exists(path)) {
                System.err.println("File not found: " + filePath);
                return "";
            }

            // Read file as bytes
            byte[] fileBytes = java.nio.file.Files.readAllBytes(path);

            // Create multipart request body
            okhttp3.MultipartBody requestBody = new okhttp3.MultipartBody.Builder()
                    .setType(okhttp3.MultipartBody.FORM)
                    .addFormDataPart("file", path.getFileName().toString(),
                            RequestBody.create(fileBytes, MediaType.parse("application/octet-stream")))
                    .build();

            Request request = new Request.Builder()
                    .url(nlpServiceUrl + "/extract-text")
                    .post(requestBody)
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> result = objectMapper.readValue(
                            response.body().string(),
                            Map.class
                    );
                    return (String) result.get("text");
                }
            }
        } catch (IOException e) {
            // Fallback: try to read file directly if NLP service is not available
            System.err.println("NLP service not available, attempting direct file read: " + e.getMessage());
            return extractTextFromFileDirect(filePath);
        }
        return "";
    }

    private String extractTextFromFileDirect(String filePath) {
        try {
            java.nio.file.Path path = java.nio.file.Paths.get(filePath);
            if (java.nio.file.Files.exists(path)) {
                byte[] bytes = java.nio.file.Files.readAllBytes(path);
                String content = new String(bytes, java.nio.charset.StandardCharsets.UTF_8);

                // If it's a PDF or binary file, return a placeholder
                if (filePath.toLowerCase().endsWith(".pdf") || filePath.toLowerCase().endsWith(".docx")) {
                    return "[PDF/DOCX file - NLP service required for text extraction. Please provide skills manually in the job description.]";
                }

                return content;
            }
        } catch (Exception e) {
            System.err.println("Failed to read file directly: " + e.getMessage());
        }
        return "";
    }

    public Map<String, Object> parseResume(String text) {
        try {
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("text", text);

            RequestBody body = RequestBody.create(
                    objectMapper.writeValueAsString(requestBody),
                    MediaType.parse("application/json")
            );

            Request request = new Request.Builder()
                    .url(nlpServiceUrl + "/parse-resume")
                    .post(body)
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    return objectMapper.readValue(
                            response.body().string(),
                            Map.class
                    );
                }
            }
        } catch (IOException e) {
            System.err.println("NLP service not available: " + e.getMessage());
        }

        // Return default parsed data if NLP service is not available
        return getDefaultParsedData(text);
    }

    public Map<String, Object> analyzeResume(String resumeText, String jobDescription, String requiredSkills) {
        try {
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("resumeText", resumeText);
            requestBody.put("jobDescription", jobDescription);
            requestBody.put("requiredSkills", requiredSkills);

            RequestBody body = RequestBody.create(
                    objectMapper.writeValueAsString(requestBody),
                    MediaType.parse("application/json")
            );

            Request request = new Request.Builder()
                    .url(nlpServiceUrl + "/analyze")
                    .post(body)
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    return objectMapper.readValue(
                            response.body().string(),
                            Map.class
                    );
                }
            }
        } catch (IOException e) {
            System.err.println("NLP service not available: " + e.getMessage());
        }

        // Return default analysis if NLP service is not available
        return getDefaultAnalysis(resumeText, jobDescription, requiredSkills);
    }

    private Map<String, Object> getDefaultParsedData(String text) {
        Map<String, Object> data = new HashMap<>();
        data.put("skills", extractSkillsFromText(text));
        data.put("education", new ArrayList<>());
        data.put("experience", new ArrayList<>());
        data.put("projects", new ArrayList<>());
        data.put("certifications", new ArrayList<>());
        return data;
    }

    private Map<String, Object> getDefaultAnalysis(String resumeText, String jobDescription, String requiredSkills) {
        Map<String, Object> analysis = new HashMap<>();
        
        List<String> resumeSkills = extractSkillsFromText(resumeText);
        List<String> requiredSkillsList = extractSkillsFromText(requiredSkills);
        
        List<String> matchingSkills = new ArrayList<>();
        List<Map<String, String>> missingSkills = new ArrayList<>();
        
        for (String requiredSkill : requiredSkillsList) {
            if (resumeSkills.contains(requiredSkill.toLowerCase())) {
                matchingSkills.add(requiredSkill);
            } else {
                Map<String, String> missingSkill = new HashMap<>();
                missingSkill.put("skillName", requiredSkill);
                missingSkill.put("importanceLevel", "Medium");
                missingSkill.put("skillCategory", "Technical");
                missingSkills.add(missingSkill);
            }
        }
        
        double matchScore = requiredSkillsList.isEmpty() ? 0.0 : 
                (double) matchingSkills.size() / requiredSkillsList.size() * 100;
        
        analysis.put("matchingSkills", matchingSkills);
        analysis.put("missingSkills", missingSkills);
        analysis.put("matchScore", matchScore);
        
        return analysis;
    }

    private List<String> extractSkillsFromText(String text) {
        List<String> skills = new ArrayList<>();
        String[] commonSkills = {
                "java", "python", "javascript", "react", "spring", "sql", "mysql",
                "html", "css", "nodejs", "angular", "vue", "docker", "kubernetes",
                "aws", "azure", "git", "linux", "mongodb", "postgresql", "redis",
                "typescript", "graphql", "rest", "api", "microservices", "agile",
                "scrum", "jenkins", "ci/cd", "testing", "junit", "mockito"
        };
        
        String lowerText = text.toLowerCase();
        for (String skill : commonSkills) {
            if (lowerText.contains(skill)) {
                skills.add(skill);
            }
        }
        
        return skills;
    }
}
