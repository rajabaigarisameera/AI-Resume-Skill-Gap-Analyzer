package com.resume.analyzer.service;

import com.resume.analyzer.dto.*;
import com.resume.analyzer.entity.*;
import com.resume.analyzer.exception.ResourceNotFoundException;
import com.resume.analyzer.repository.*;
import com.resume.analyzer.util.NlpServiceClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AnalysisService {

    private final ResumeAnalysisRepository analysisRepository;
    private final ResumeRepository resumeRepository;
    private final JobDescriptionRepository jobDescriptionRepository;
    private final UserRepository userRepository;
    private final LearningRoadmapRepository learningRoadmapRepository;
    private final CourseProgressRepository courseProgressRepository;
    private final NlpServiceClient nlpServiceClient;

    @Transactional
    public AnalysisResponse analyzeResume(Long userId, AnalysisRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Resume resume = resumeRepository.findById(request.getResumeId())
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));

        // Validate inputs
        if (resume.getExtractedText() == null || resume.getExtractedText().isEmpty()) {
            throw new RuntimeException("Resume text could not be extracted. Please upload a text-based resume file (TXT) or ensure the NLP service is running.");
        }

        if (request.getDescription() == null || request.getDescription().isEmpty()) {
            throw new RuntimeException("Job description is required for analysis.");
        }

        // Save job description
        JobDescription jobDescription = new JobDescription();
        jobDescription.setUser(user);
        jobDescription.setJobTitle(request.getJobTitle());
        jobDescription.setCompanyName(request.getCompanyName());
        jobDescription.setDescription(request.getDescription());
        jobDescription.setRequiredSkills(request.getRequiredSkills());
        jobDescription.setRequiredExperience(request.getRequiredExperience());
        jobDescription.setSalaryRange(request.getSalaryRange());
        jobDescription.setLocation(request.getLocation());
        jobDescription.setJobType(request.getJobType());
        jobDescription = jobDescriptionRepository.save(jobDescription);

        // Perform analysis using NLP service
        Map<String, Object> analysisResult;
        try {
            analysisResult = nlpServiceClient.analyzeResume(
                    resume.getExtractedText(),
                    request.getDescription(),
                    request.getRequiredSkills()
            );
            System.out.println("=== NLP SERVICE RESPONSE ===");
            System.out.println("NLP Response: " + analysisResult);
            System.out.println("============================");
        } catch (Exception e) {
            // Fallback to actual data analysis if NLP service fails
            System.err.println("NLP service failed, using fallback analysis: " + e.getMessage());
            analysisResult = generateFallbackAnalysis(resume.getExtractedText(), request.getDescription(), request.getRequiredSkills());
        }

        // DEBUG LOGS
        System.out.println("=== ANALYSIS DEBUG LOGS ===");
        System.out.println("Resume Text Length: " + (resume.getExtractedText() != null ? resume.getExtractedText().length() : 0));
        System.out.println("Job Description: " + request.getDescription());
        System.out.println("Required Skills: " + request.getRequiredSkills());
        System.out.println("Analysis Result: " + analysisResult);
        System.out.println("Matching Skills: " + analysisResult.get("matchingSkills"));
        System.out.println("Missing Skills: " + analysisResult.get("missingSkills"));
        System.out.println("Match Score: " + analysisResult.get("matchScore"));
        System.out.println("==========================");

        // Calculate match percentage
        BigDecimal matchPercentage = calculateMatchPercentage(analysisResult);

        // Calculate selection probability
        BigDecimal selectionProbability = calculateSelectionProbability(
                matchPercentage,
                resume,
                request.getRequiredExperience()
        );

        // Determine competency level
        String competencyLevel = determineCompetencyLevel(matchPercentage, resume);

        // Save analysis
        ResumeAnalysis analysis = new ResumeAnalysis();
        analysis.setUser(user);
        analysis.setResume(resume);
        analysis.setJobDescription(jobDescription);
        analysis.setMatchPercentage(matchPercentage);
        analysis.setSelectionProbability(selectionProbability);
        analysis.setCompetencyLevel(competencyLevel);
        analysis = analysisRepository.save(analysis);

        // Save matching skills
        List<String> matchingSkills = (List<String>) analysisResult.get("matchingSkills");
        if (matchingSkills != null) {
            for (String skill : matchingSkills) {
                MatchingSkill matchingSkill = new MatchingSkill();
                matchingSkill.setAnalysis(analysis);
                matchingSkill.setSkillName(skill);
                matchingSkill.setMatchScore(BigDecimal.valueOf(100.0));
                matchingSkill.setSkillCategory("Technical");
                analysis.getMatchingSkills().add(matchingSkill);
            }
        }

        // Save missing skills
        List<Map<String, String>> missingSkillsData = (List<Map<String, String>>) analysisResult.get("missingSkills");
        List<AnalysisResponse.MissingSkillDTO> missingSkillsDTO = new ArrayList<>();
        if (missingSkillsData != null) {
            for (Map<String, String> skillData : missingSkillsData) {
                MissingSkill missingSkill = new MissingSkill();
                missingSkill.setAnalysis(analysis);
                missingSkill.setSkillName(skillData.get("skillName"));
                missingSkill.setImportanceLevel(skillData.getOrDefault("importanceLevel", "Medium"));
                missingSkill.setSkillCategory(skillData.getOrDefault("skillCategory", "Technical"));
                analysis.getMissingSkills().add(missingSkill);

                AnalysisResponse.MissingSkillDTO dto = new AnalysisResponse.MissingSkillDTO();
                dto.setSkillName(skillData.get("skillName"));
                dto.setImportanceLevel(skillData.getOrDefault("importanceLevel", "Medium"));
                dto.setSkillCategory(skillData.getOrDefault("skillCategory", "Technical"));
                missingSkillsDTO.add(dto);
            }
        }

        // DEBUG LOGS - Roadmap Generation
        System.out.println("Missing Skills Data: " + missingSkillsData);
        System.out.println("Missing Skills Count: " + (missingSkillsData != null ? missingSkillsData.size() : 0));

        // Generate learning roadmap
        generateLearningRoadmap(analysis, missingSkillsData);

        // Generate course progress entries for missing skills
        generateCourseProgress(analysis, missingSkillsData);

        analysisRepository.save(analysis);

        // Build response
        AnalysisResponse response = new AnalysisResponse();
        response.setAnalysisId(analysis.getId());
        response.setMatchPercentage(matchPercentage);
        response.setSelectionProbability(selectionProbability);
        response.setCompetencyLevel(competencyLevel);
        response.setMatchingSkills(matchingSkills);
        response.setMissingSkills(missingSkillsDTO);
        response.setAnalysisDate(analysis.getAnalysisDate());

        return response;
    }

    private BigDecimal calculateMatchPercentage(Map<String, Object> analysisResult) {
        Double matchScore = (Double) analysisResult.getOrDefault("matchScore", 0.0);
        return BigDecimal.valueOf(matchScore).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateSelectionProbability(BigDecimal matchPercentage, Resume resume, Integer requiredExperience) {
        // Base probability from match percentage
        BigDecimal probability = matchPercentage.multiply(BigDecimal.valueOf(0.7));

        // Add bonus for experience
        int experienceCount = resume.getExperienceList() != null ? resume.getExperienceList().size() : 0;
        if (requiredExperience != null && experienceCount >= requiredExperience) {
            probability = probability.add(BigDecimal.valueOf(10.0));
        }

        // Add bonus for certifications
        int certificationCount = resume.getCertificationList() != null ? resume.getCertificationList().size() : 0;
        probability = probability.add(BigDecimal.valueOf(certificationCount * 2.0));

        // Cap at 100
        if (probability.compareTo(BigDecimal.valueOf(100)) > 0) {
            probability = BigDecimal.valueOf(100);
        }

        return probability.setScale(2, RoundingMode.HALF_UP);
    }

    private String determineCompetencyLevel(BigDecimal matchPercentage, Resume resume) {
        if (matchPercentage.compareTo(BigDecimal.valueOf(80)) >= 0) {
            return "Advanced";
        } else if (matchPercentage.compareTo(BigDecimal.valueOf(60)) >= 0) {
            return "Intermediate";
        } else if (matchPercentage.compareTo(BigDecimal.valueOf(40)) >= 0) {
            return "Beginner";
        } else {
            return "Novice";
        }
    }

    private void generateLearningRoadmap(ResumeAnalysis analysis, List<Map<String, String>> missingSkills) {
        System.out.println("=== ROADMAP GENERATION DEBUG ===");
        System.out.println("Generating roadmap for analysis ID: " + analysis.getId());
        System.out.println("Number of missing skills: " + (missingSkills != null ? missingSkills.size() : "null"));
        
        if (missingSkills == null || missingSkills.isEmpty()) {
            System.out.println("No missing skills to generate roadmap");
            return;
        }

        int order = 1;
        for (Map<String, String> skillData : missingSkills) {
            String skillName = skillData.get("skillName");
            System.out.println("Generating roadmap for skill: " + skillName);
            
            LearningRoadmap roadmap = new LearningRoadmap();
            roadmap.setAnalysis(analysis);
            roadmap.setSkillName(skillName);
            roadmap.setLearningOrder(order++);
            roadmap.setStatus("NOT_STARTED");
            roadmap.setDifficultyLevel(skillData.getOrDefault("importanceLevel", "Medium"));
            roadmap.setLearningResources(generateLearningResources(skillName));
            roadmap.setCompletionPercentage(0);
            
            // Generate personalized learning path based on skill
            String learningPath = generatePersonalizedLearningPath(skillName);
            roadmap.setLearningSteps(learningPath);
            System.out.println("Learning steps generated for " + skillName + ": " + learningPath.substring(0, Math.min(100, learningPath.length())));
            
            roadmap.setEstimatedHours(calculateEstimatedHours(skillName, skillData.getOrDefault("importanceLevel", "Medium")));
            System.out.println("Estimated hours for " + skillName + ": " + roadmap.getEstimatedHours());
            
            analysis.getLearningRoadmaps().add(roadmap);
            System.out.println("Roadmap item added for " + skillName);
        }
        
        System.out.println("Roadmap generation completed. Total items: " + analysis.getLearningRoadmaps().size());
    }

    private String generatePersonalizedLearningPath(String skillName) {
        String skillLower = skillName.toLowerCase();
        
        if (skillLower.contains("java")) {
            return "Why Learn Java:\nJava is a fundamental programming language used in enterprise applications, Android development, and backend systems. It's essential for most software development roles.\n\nPrerequisites:\n- Basic understanding of programming concepts\n- Knowledge of variables, loops, and functions\n\nLearning Path:\nStep 1 - Master Java fundamentals (syntax, data types, operators)\nStep 2 - Understand Object-Oriented Programming (OOP) concepts\nStep 3 - Learn Java Collections Framework\nStep 4 - Master exception handling and file I/O\nStep 5 - Learn multithreading and concurrency\nStep 6 - Practice with real-world projects\nStep 7 - Prepare for Java certification\n\nEstimated Duration: 6-8 weeks\n\nPractice Projects:\n- Build a Library Management System\n- Create a Banking Application\n- Develop a Chat Application\n\nInterview Topics:\n- OOP Concepts (Encapsulation, Inheritance, Polymorphism, Abstraction)\n- Java Collections (List, Set, Map)\n- Exception Handling (try-catch-finally, custom exceptions)\n- Multithreading (Thread class, Runnable interface, synchronization)\n- Java 8+ Features (Streams, Lambdas, Optional)\n- Memory Management (Garbage Collection, Heap vs Stack)\n- Design Patterns (Singleton, Factory, Observer)";
        } else if (skillLower.contains("spring") || skillLower.contains("spring boot")) {
            return "Why Learn Spring Boot:\nSpring Boot is the most popular framework for building Java-based enterprise applications. It's essential for microservices architecture and backend development.\n\nPrerequisites:\n- Strong Java fundamentals\n- Understanding of OOP concepts\n- Basic knowledge of web development\n\nLearning Path:\nStep 1 - Understand Spring Framework fundamentals\nStep 2 - Learn Spring Boot basics and auto-configuration\nStep 3 - Master RESTful API development\nStep 4 - Learn Spring Data JPA for database operations\nStep 5 - Implement Spring Security for authentication\nStep 6 - Learn Spring Boot testing\nStep 7 - Deploy Spring Boot applications\n\nEstimated Duration: 4-6 weeks\n\nPractice Projects:\n- Build a RESTful API for a task management system\n- Create a microservice for user authentication\n- Develop an e-commerce backend\n\nInterview Topics:\n- Spring Boot Auto-configuration\n- Dependency Injection and IoC Container\n- Spring MVC and REST Controllers\n- Spring Data JPA and Hibernate\n- Spring Security (Authentication, Authorization)\n- Spring Boot Actuator\n- Microservices with Spring Boot";
        } else if (skillLower.contains("docker")) {
            return "Why Learn Docker:\nDocker is essential for containerization, which is the standard for modern application deployment. It's crucial for DevOps and cloud-native development.\n\nPrerequisites:\n- Basic Linux command line knowledge\n- Understanding of application deployment\n- Knowledge of networking basics\n\nLearning Path:\nStep 1 - Understand containerization concepts\nStep 2 - Install Docker and learn basic commands\nStep 3 - Create Dockerfiles for applications\nStep 4 - Build and manage Docker images\nStep 5 - Use Docker Compose for multi-container apps\nStep 6 - Learn Docker networking and volumes\nStep 7 - Implement Docker in CI/CD pipelines\n\nEstimated Duration: 2-3 weeks\n\nPractice Projects:\n- Containerize a Spring Boot application\n- Create a multi-tier application with Docker Compose\n- Set up a development environment with Docker\n\nInterview Topics:\n- Docker Images vs Containers\n- Dockerfile commands (FROM, RUN, COPY, CMD, ENTRYPOINT)\n- Docker Compose and multi-container applications\n- Docker Networking (bridge, host, overlay networks)\n- Docker Volumes and data persistence\n- Docker Registry and image management\n- Container orchestration concepts";
        } else if (skillLower.contains("aws")) {
            return "Why Learn AWS:\nAmazon Web Services is the leading cloud platform. AWS skills are critical for cloud architecture, deployment, and modern application development.\n\nPrerequisites:\n- Basic understanding of cloud computing\n- Knowledge of networking fundamentals\n- Familiarity with Linux/Unix systems\n\nLearning Path:\nStep 1 - Understand AWS core services (EC2, S3, RDS)\nStep 2 - Learn IAM for security and access management\nStep 3 - Master VPC and networking in AWS\nStep 4 - Learn serverless with Lambda\nStep 5 - Understand container services (ECS, EKS)\nStep 6 - Learn infrastructure as code with CloudFormation\nStep 7 - Practice with real-world deployments\n\nEstimated Duration: 6-8 weeks\n\nPractice Projects:\n- Deploy a web application on EC2\n- Build a serverless API with Lambda\n- Create a highly available architecture\n\nInterview Topics:\n- EC2 instances and types\n- S3 storage classes and lifecycle policies\n- VPC and subnets (public vs private)\n- IAM roles and policies\n- Lambda functions and event sources\n- RDS database engines and replication\n- CloudFormation templates and stacks";
        } else if (skillLower.contains("react")) {
            return "Why Learn React:\nReact is the most popular JavaScript library for building user interfaces. It's essential for frontend development and modern web applications.\n\nPrerequisites:\n- Strong JavaScript fundamentals\n- Understanding of HTML and CSS\n- Knowledge of ES6+ features\n\nLearning Path:\nStep 1 - Master React fundamentals (components, props, state)\nStep 2 - Learn React Hooks for state management\nStep 3 - Understand React Router for navigation\nStep 4 - Learn state management with Redux or Context\nStep 5 - Master form handling and validation\nStep 6 - Learn React testing with Jest\nStep 7 - Build production-ready applications\n\nEstimated Duration: 4-6 weeks\n\nPractice Projects:\n- Build a task management application\n- Create a weather app with API integration\n- Develop an e-commerce frontend\n\nInterview Topics:\n- React Component Lifecycle\n- Hooks (useState, useEffect, useContext, useMemo)\n- Virtual DOM and reconciliation\n- State management (Redux vs Context API)\n- React Router and navigation\n- Performance optimization (memo, useCallback)\n- Testing React components";
        } else if (skillLower.contains("python")) {
            return "Why Learn Python:\nPython is versatile and widely used in data science, AI/ML, web development, and automation. It's one of the most in-demand programming languages.\n\nPrerequisites:\n- Basic understanding of programming concepts\n- No prior coding experience required\n\nLearning Path:\nStep 1 - Master Python syntax and data types\nStep 2 - Learn control flow and functions\nStep 3 - Understand object-oriented programming\nStep 4 - Work with files and data handling\nStep 5 - Learn popular libraries (NumPy, Pandas)\nStep 6 - Practice with real-world projects\nStep 7 - Explore specialized areas (web, data science, AI)\n\nEstimated Duration: 4-6 weeks\n\nPractice Projects:\n- Build a web scraper\n- Create a data analysis dashboard\n- Develop an automation script\n\nInterview Topics:\n- Python data types and structures\n- List comprehensions and generators\n- Decorators and context managers\n- Exception handling\n- File I/O and serialization\n- Popular libraries (NumPy, Pandas, Matplotlib)\n- Python vs other languages";
        } else if (skillLower.contains("mysql") || skillLower.contains("sql")) {
            return "Why Learn SQL/MySQL:\nSQL is essential for database management and data manipulation. Every application needs a database, and SQL skills are fundamental for backend development.\n\nPrerequisites:\n- Basic understanding of data concepts\n- No prior coding experience required\n\nLearning Path:\nStep 1 - Learn SQL fundamentals and basic queries\nStep 2 - Master filtering, sorting, and aggregating data\nStep 3 - Understand joins and relationships\nStep 4 - Learn advanced queries and subqueries\nStep 5 - Master database design and normalization\nStep 6 - Learn indexing and performance optimization\nStep 7 - Practice with real datasets\n\nEstimated Duration: 3-4 weeks\n\nPractice Projects:\n- Design a database for an e-commerce system\n- Create complex queries for data analysis\n- Build a reporting system\n\nInterview Topics:\n- SELECT queries and filtering (WHERE, HAVING)\n- Joins (INNER, LEFT, RIGHT, FULL)\n- Aggregation functions (COUNT, SUM, AVG, MAX, MIN)\n- Subqueries and CTEs\n- Indexes and query optimization\n- Database normalization\n- Transactions and ACID properties";
        } else if (skillLower.contains("git") || skillLower.contains("github")) {
            return "Why Learn Git/GitHub:\nGit is the standard version control system for software development. GitHub skills are essential for collaboration and code management in any development team.\n\nPrerequisites:\n- Basic understanding of file systems\n- No prior coding experience required\n\nLearning Path:\nStep 1 - Understand version control concepts\nStep 2 - Learn basic Git commands (init, add, commit)\nStep 3 - Master branching and merging\nStep 4 - Learn to resolve conflicts\nStep 5 - Understand remote repositories with GitHub\nStep 6 - Learn pull requests and code review\nStep 7 - Practice with collaborative projects\n\nEstimated Duration: 1-2 weeks\n\nPractice Projects:\n- Create a GitHub repository for a project\n- Collaborate on an open-source project\n- Set up a CI/CD pipeline with GitHub Actions\n\nInterview Topics:\n- Git commands (add, commit, push, pull, merge)\n- Branching strategies (Git Flow, trunk-based)\n- Merge conflicts and resolution\n- Staging area and working directory\n- Remote repositories and origin\n- Pull requests and code review workflow\n- Git history and log commands";
        } else if (skillLower.contains("kubernetes") || skillLower.contains("k8s")) {
            return "Why Learn Kubernetes:\nKubernetes is the leading container orchestration platform. It's essential for managing containerized applications at scale in production environments.\n\nPrerequisites:\n- Strong knowledge of Docker\n- Understanding of containerization\n- Basic Linux command line skills\n\nLearning Path:\nStep 1 - Understand Kubernetes architecture\nStep 2 - Learn basic Kubernetes concepts (pods, services)\nStep 3 - Master deployments and replicas\nStep 4 - Learn configuration management (ConfigMaps, Secrets)\nStep 5 - Understand networking in Kubernetes\nStep 6 - Learn persistent storage and volumes\nStep 7 - Practice with production deployments\n\nEstimated Duration: 4-6 weeks\n\nPractice Projects:\n- Deploy a microservices application\n- Set up auto-scaling for applications\n- Implement monitoring and logging\n\nInterview Topics:\n- Kubernetes architecture (master node, worker node)\n- Pods and containers\n- Services and service types (ClusterIP, NodePort, LoadBalancer)\n- Deployments and ReplicaSets\n- ConfigMaps and Secrets\n- Persistent Volumes and Claims\n- Ingress and service mesh";
        } else if (skillLower.contains("data structures") || skillLower.contains("algorithms") || skillLower.contains("dsa")) {
            return "Why Learn Data Structures & Algorithms:\nDSA is fundamental for solving complex programming problems and is crucial for technical interviews at top tech companies.\n\nPrerequisites:\n- Strong programming fundamentals\n- Knowledge of at least one programming language\n\nLearning Path:\nStep 1 - Master basic data structures (arrays, linked lists)\nStep 2 - Learn advanced structures (trees, graphs, hash tables)\nStep 3 - Understand sorting and searching algorithms\nStep 4 - Learn dynamic programming\nStep 5 - Practice algorithm design and analysis\nStep 6 - Solve coding problems regularly\nStep 7 - Prepare for technical interviews\n\nEstimated Duration: 8-12 weeks\n\nPractice Projects:\n- Solve 100+ coding problems on LeetCode\n- Implement common algorithms from scratch\n- Participate in coding competitions\n\nInterview Topics:\n- Arrays and Strings\n- Linked Lists (singly, doubly, circular)\n- Trees (Binary, BST, AVL, Red-Black)\n- Graphs (BFS, DFS, Dijkstra, shortest path)\n- Sorting algorithms (Quick Sort, Merge Sort)\n- Dynamic Programming (knapsack, LCS)\n- Time and Space complexity analysis";
        } else if (skillLower.contains("hibernate") || skillLower.contains("jpa")) {
            return "Why Learn Hibernate/JPA:\nHibernate is the most popular ORM framework for Java. It's essential for database operations in enterprise applications and simplifies data persistence.\n\nPrerequisites:\n- Strong Java fundamentals\n- Understanding of relational databases\n- Knowledge of SQL basics\n\nLearning Path:\nStep 1 - Understand ORM concepts and JPA basics\nStep 2 - Learn entity mapping and relationships\nStep 3 - Master HQL and JPQL for queries\nStep 4 - Learn caching mechanisms\nStep 5 - Understand transactions and locking\nStep 6 - Practice with real database operations\nStep 7 - Integrate with Spring Data JPA\n\nEstimated Duration: 3-4 weeks\n\nPractice Projects:\n- Build a data access layer for an application\n- Implement complex database queries\n- Optimize database performance\n\nInterview Topics:\n- Entity mapping and annotations\n- Relationships (OneToOne, OneToMany, ManyToMany)\n- JPA lifecycle states (transient, persistent, detached)\n- HQL vs JPQL vs Criteria API\n- First-level and Second-level cache\n- Lazy loading and N+1 problem\n- Transaction management";
        } else {
            return "Why Learn " + skillName + ":\nThis skill is important for your target role and will enhance your technical capabilities.\n\nPrerequisites:\n- Basic understanding of programming concepts\n- Willingness to learn and practice\n\nLearning Path:\nStep 1 - Learn the fundamentals of " + skillName + "\nStep 2 - Understand core concepts and best practices\nStep 3 - Practice with hands-on exercises\nStep 4 - Build small projects\nStep 5 - Learn advanced features\nStep 6 - Work on real-world applications\nStep 7 - Get certified if available\n\nEstimated Duration: 4-6 weeks\n\nPractice Projects:\n- Build a simple application using " + skillName + "\n- Contribute to open-source projects\n- Create a portfolio project\n\nInterview Topics:\n- Core concepts and fundamentals\n- Best practices and design patterns\n- Common use cases and applications\n- Troubleshooting and debugging\n- Performance optimization\n- Integration with other technologies";
        }
    }

    private int calculateEstimatedHours(String skillName, String importanceLevel) {
        String skillLower = skillName.toLowerCase();
        int baseHours = 20;
        
        if (skillLower.contains("kubernetes") || skillLower.contains("k8s")) {
            baseHours = 40;
        } else if (skillLower.contains("aws") || skillLower.contains("data structures") || skillLower.contains("algorithms")) {
            baseHours = 50;
        } else if (skillLower.contains("docker") || skillLower.contains("git") || skillLower.contains("github")) {
            baseHours = 15;
        } else if (skillLower.contains("java") || skillLower.contains("spring") || skillLower.contains("python")) {
            baseHours = 30;
        }
        
        if ("High".equalsIgnoreCase(importanceLevel)) {
            baseHours = (int) (baseHours * 1.5);
        } else if ("Low".equalsIgnoreCase(importanceLevel)) {
            baseHours = (int) (baseHours * 0.7);
        }
        
        return baseHours;
    }

    private void generateCourseProgress(ResumeAnalysis analysis, List<Map<String, String>> missingSkills) {
        if (missingSkills == null || missingSkills.isEmpty()) {
            return;
        }

        for (Map<String, String> skillData : missingSkills) {
            CourseProgress progress = new CourseProgress();
            progress.setAnalysis(analysis);
            progress.setUser(analysis.getUser());
            progress.setSkillName(skillData.get("skillName"));
            progress.setCourseName(skillData.get("skillName") + " Course");
            progress.setCompletionPercentage(0);
            progress.setCompletionStatus("NOT_STARTED");
            progress.setEstimatedHours(20);
            progress.setDifficultyLevel(skillData.getOrDefault("importanceLevel", "Medium"));
            analysis.getCourseProgresses().add(progress);
        }
    }

    private String generateLearningResources(String skillName) {
        // Generate learning resources based on skill name with specific, relevant free and paid options
        StringBuilder resources = new StringBuilder();
        resources.append("[");
        
        String skillLower = skillName.toLowerCase();
        
        if (skillLower.contains("java")) {
            // Free Resources
            resources.append("{\"title\":\"Oracle Java Documentation\",\"url\":\"https://docs.oracle.com/javase/\",\"type\":\"FREE\",\"platform\":\"Oracle\",\"duration\":\"Self-paced\"},");
            resources.append("{\"title\":\"Java Programming Basics - FreeCodeCamp\",\"url\":\"https://www.freecodecamp.org/news/learn-java-free/\",\"type\":\"FREE\",\"platform\":\"FreeCodeCamp\",\"duration\":\"10 hours\"},");
            resources.append("{\"title\":\"Java Tutorial - W3Schools\",\"url\":\"https://www.w3schools.com/java/\",\"type\":\"FREE\",\"platform\":\"W3Schools\",\"duration\":\"5 hours\"},");
            resources.append("{\"title\":\"Java Algorithms - LeetCode\",\"url\":\"https://leetcode.com/tag/java/\",\"type\":\"FREE\",\"platform\":\"LeetCode\",\"duration\":\"Practice\"},");
            // Paid Resources
            resources.append("{\"title\":\"Java Masterclass - Udemy\",\"url\":\"https://www.udemy.com/course/java-the-complete-java-developer-course/\",\"type\":\"PAID\",\"platform\":\"Udemy\",\"duration\":\"80 hours\"},");
            resources.append("{\"title\":\"Java Programming - Coursera\",\"url\":\"https://www.coursera.org/learn/java-programming\",\"type\":\"PAID\",\"platform\":\"Coursera\",\"duration\":\"4 months\"}");
        } else if (skillLower.contains("spring") || skillLower.contains("spring boot")) {
            // Free Resources
            resources.append("{\"title\":\"Spring Official Documentation\",\"url\":\"https://spring.io/guides\",\"type\":\"FREE\",\"platform\":\"Spring\",\"duration\":\"Self-paced\"},");
            resources.append("{\"title\":\"Spring Boot Tutorial - Baeldung\",\"url\":\"https://www.baeldung.com/spring-boot\",\"type\":\"FREE\",\"platform\":\"Baeldung\",\"duration\":\"15 hours\"},");
            resources.append("{\"title\":\"Spring Framework - FreeCodeCamp\",\"url\":\"https://www.freecodecamp.org/news/spring-boot-tutorial/\",\"type\":\"FREE\",\"platform\":\"FreeCodeCamp\",\"duration\":\"8 hours\"},");
            resources.append("{\"title\":\"Spring Boot Projects - GitHub\",\"url\":\"https://github.com/spring-projects/spring-boot\",\"type\":\"FREE\",\"platform\":\"GitHub\",\"duration\":\"Practice\"},");
            // Paid Resources
            resources.append("{\"title\":\"Spring Boot Masterclass - Udemy\",\"url\":\"https://www.udemy.com/course/spring-boot-masterclass/\",\"type\":\"PAID\",\"platform\":\"Udemy\",\"duration\":\"40 hours\"},");
            resources.append("{\"title\":\"Spring Framework - Coursera\",\"url\":\"https://www.coursera.org/learn/spring-framework\",\"type\":\"PAID\",\"platform\":\"Coursera\",\"duration\":\"3 months\"}");
        } else if (skillLower.contains("docker")) {
            // Free Resources
            resources.append("{\"title\":\"Docker Official Documentation\",\"url\":\"https://docs.docker.com/\",\"type\":\"FREE\",\"platform\":\"Docker\",\"duration\":\"Self-paced\"},");
            resources.append("{\"title\":\"Docker Tutorial - FreeCodeCamp\",\"url\":\"https://www.freecodecamp.org/news/the-docker-handbook/\",\"type\":\"FREE\",\"platform\":\"FreeCodeCamp\",\"duration\":\"10 hours\"},");
            resources.append("{\"title\":\"Docker for Beginners - YouTube\",\"url\":\"https://www.youtube.com/watch?v=pTFZFxd4hOI\",\"type\":\"FREE\",\"platform\":\"YouTube\",\"duration\":\"2 hours\"},");
            resources.append("{\"title\":\"Docker Practice - Katacoda\",\"url\":\"https://www.katacoda.com/courses/docker\",\"type\":\"FREE\",\"platform\":\"Katacoda\",\"duration\":\"Practice\"},");
            // Paid Resources
            resources.append("{\"title\":\"Docker Mastery - Udemy\",\"url\":\"https://www.udemy.com/course/docker-mastery/\",\"type\":\"PAID\",\"platform\":\"Udemy\",\"duration\":\"15 hours\"},");
            resources.append("{\"title\":\"Docker Deep Dive - Pluralsight\",\"url\":\"https://www.pluralsight.com/courses/docker-deep-dive\",\"type\":\"PAID\",\"platform\":\"Pluralsight\",\"duration\":\"8 hours\"}");
        } else if (skillLower.contains("aws")) {
            // Free Resources
            resources.append("{\"title\":\"AWS Documentation\",\"url\":\"https://docs.aws.amazon.com/\",\"type\":\"FREE\",\"platform\":\"AWS\",\"duration\":\"Self-paced\"},");
            resources.append("{\"title\":\"AWS Cloud Practitioner - Free Training\",\"url\":\"https://aws.amazon.com/training/\",\"type\":\"FREE\",\"platform\":\"AWS\",\"duration\":\"20 hours\"},");
            resources.append("{\"title\":\"AWS Tutorial - FreeCodeCamp\",\"url\":\"https://www.freecodecamp.org/news/aws-tutorial/\",\"type\":\"FREE\",\"platform\":\"FreeCodeCamp\",\"duration\":\"12 hours\"},");
            resources.append("{\"title\":\"AWS Practice - Qwiklabs\",\"url\":\"https://www.qwiklabs.com/\",\"type\":\"FREE\",\"platform\":\"Qwiklabs\",\"duration\":\"Practice\"},");
            // Paid Resources
            resources.append("{\"title\":\"AWS Solutions Architect - Udemy\",\"url\":\"https://www.udemy.com/course/aws-certified-solutions-architect-associate/\",\"type\":\"PAID\",\"platform\":\"Udemy\",\"duration\":\"30 hours\"},");
            resources.append("{\"title\":\"AWS Cloud Practitioner - Coursera\",\"url\":\"https://www.coursera.org/learn/aws-cloud-practitioner-essentials\",\"type\":\"PAID\",\"platform\":\"Coursera\",\"duration\":\"1 month\"}");
        } else if (skillLower.contains("react")) {
            // Free Resources
            resources.append("{\"title\":\"React Official Documentation\",\"url\":\"https://react.dev/\",\"type\":\"FREE\",\"platform\":\"React\",\"duration\":\"Self-paced\"},");
            resources.append("{\"title\":\"React Tutorial - FreeCodeCamp\",\"url\":\"https://www.freecodecamp.org/news/learn-react-free/\",\"type\":\"FREE\",\"platform\":\"FreeCodeCamp\",\"duration\":\"15 hours\"},");
            resources.append("{\"title\":\"React Basics - W3Schools\",\"url\":\"https://www.w3schools.com/react/\",\"type\":\"FREE\",\"platform\":\"W3Schools\",\"duration\":\"8 hours\"},");
            resources.append("{\"title\":\"React Projects - GitHub\",\"url\":\"https://github.com/facebook/react\",\"type\":\"FREE\",\"platform\":\"GitHub\",\"duration\":\"Practice\"},");
            // Paid Resources
            resources.append("{\"title\":\"React Masterclass - Udemy\",\"url\":\"https://www.udemy.com/course/react-the-complete-guide/\",\"type\":\"PAID\",\"platform\":\"Udemy\",\"duration\":\"50 hours\"},");
            resources.append("{\"title\":\"React Frontend - Coursera\",\"url\":\"https://www.coursera.org/learn/front-end-react\",\"type\":\"PAID\",\"platform\":\"Coursera\",\"duration\":\"4 months\"}");
        } else if (skillLower.contains("python")) {
            // Free Resources
            resources.append("{\"title\":\"Python Official Documentation\",\"url\":\"https://docs.python.org/3/\",\"type\":\"FREE\",\"platform\":\"Python\",\"duration\":\"Self-paced\"},");
            resources.append("{\"title\":\"Python Tutorial - FreeCodeCamp\",\"url\":\"https://www.freecodecamp.org/news/learn-python-free/\",\"type\":\"FREE\",\"platform\":\"FreeCodeCamp\",\"duration\":\"12 hours\"},");
            resources.append("{\"title\":\"Python for Beginners - W3Schools\",\"url\":\"https://www.w3schools.com/python/\",\"type\":\"FREE\",\"platform\":\"W3Schools\",\"duration\":\"10 hours\"},");
            resources.append("{\"title\":\"Python Practice - HackerRank\",\"url\":\"https://www.hackerrank.com/domains/python\",\"type\":\"FREE\",\"platform\":\"HackerRank\",\"duration\":\"Practice\"},");
            // Paid Resources
            resources.append("{\"title\":\"Python Masterclass - Udemy\",\"url\":\"https://www.udemy.com/course/complete-python-bootcamp/\",\"type\":\"PAID\",\"platform\":\"Udemy\",\"duration\":\"60 hours\"},");
            resources.append("{\"title\":\"Python for Everybody - Coursera\",\"url\":\"https://www.coursera.org/learn/python\",\"type\":\"PAID\",\"platform\":\"Coursera\",\"duration\":\"3 months\"}");
        } else if (skillLower.contains("mysql") || skillLower.contains("sql")) {
            // Free Resources
            resources.append("{\"title\":\"MySQL Documentation\",\"url\":\"https://dev.mysql.com/doc/\",\"type\":\"FREE\",\"platform\":\"MySQL\",\"duration\":\"Self-paced\"},");
            resources.append("{\"title\":\"SQL Tutorial - W3Schools\",\"url\":\"https://www.w3schools.com/sql/\",\"type\":\"FREE\",\"platform\":\"W3Schools\",\"duration\":\"8 hours\"},");
            resources.append("{\"title\":\"SQL Practice - LeetCode\",\"url\":\"https://leetcode.com/problemset/database/\",\"type\":\"FREE\",\"platform\":\"LeetCode\",\"duration\":\"Practice\"},");
            resources.append("{\"title\":\"SQL Basics - Khan Academy\",\"url\":\"https://www.khanacademy.org/computing/computer-programming/sql\",\"type\":\"FREE\",\"platform\":\"Khan Academy\",\"duration\":\"5 hours\"},");
            // Paid Resources
            resources.append("{\"title\":\"SQL Masterclass - Udemy\",\"url\":\"https://www.udemy.com/course/the-complete-sql-bootcamp/\",\"type\":\"PAID\",\"platform\":\"Udemy\",\"duration\":\"20 hours\"},");
            resources.append("{\"title\":\"SQL for Data Science - Coursera\",\"url\":\"https://www.coursera.org/learn/sql-for-data-science\",\"type\":\"PAID\",\"platform\":\"Coursera\",\"duration\":\"1 month\"}");
        } else if (skillLower.contains("git") || skillLower.contains("github")) {
            // Free Resources
            resources.append("{\"title\":\"Git Documentation\",\"url\":\"https://git-scm.com/doc\",\"type\":\"FREE\",\"platform\":\"Git\",\"duration\":\"Self-paced\"},");
            resources.append("{\"title\":\"Git Tutorial - FreeCodeCamp\",\"url\":\"https://www.freecodecamp.org/news/git-and-github-tutorial/\",\"type\":\"FREE\",\"platform\":\"FreeCodeCamp\",\"duration\":\"5 hours\"},");
            resources.append("{\"title\":\"GitHub Skills Lab\",\"url\":\"https://lab.github.com/\",\"type\":\"FREE\",\"platform\":\"GitHub\",\"duration\":\"Practice\"},");
            resources.append("{\"title\":\"Git Practice - Learn Git Branching\",\"url\":\"https://learngitbranching.js.org/\",\"type\":\"FREE\",\"platform\":\"Learn Git Branching\",\"duration\":\"Practice\"},");
            // Paid Resources
            resources.append("{\"title\":\"Git Masterclass - Udemy\",\"url\":\"https://www.udemy.com/course/git-complete/\",\"type\":\"PAID\",\"platform\":\"Udemy\",\"duration\":\"10 hours\"},");
            resources.append("{\"title\":\"Git & GitHub - Coursera\",\"url\":\"https://www.coursera.org/learn/git-github\",\"type\":\"PAID\",\"platform\":\"Coursera\",\"duration\":\"1 month\"}");
        } else if (skillLower.contains("kubernetes") || skillLower.contains("k8s")) {
            // Free Resources
            resources.append("{\"title\":\"Kubernetes Documentation\",\"url\":\"https://kubernetes.io/docs/\",\"type\":\"FREE\",\"platform\":\"Kubernetes\",\"duration\":\"Self-paced\"},");
            resources.append("{\"title\":\"Kubernetes Tutorial - FreeCodeCamp\",\"url\":\"https://www.freecodecamp.org/news/learn-kubernetes/\",\"type\":\"FREE\",\"platform\":\"FreeCodeCamp\",\"duration\":\"12 hours\"},");
            resources.append("{\"title\":\"Kubernetes Basics - YouTube\",\"url\":\"https://www.youtube.com/watch?v=X48VuDVv0o0\",\"type\":\"FREE\",\"platform\":\"YouTube\",\"duration\":\"3 hours\"},");
            resources.append("{\"title\":\"Kubernetes Practice - Katacoda\",\"url\":\"https://www.katacoda.com/courses/kubernetes\",\"type\":\"FREE\",\"platform\":\"Katacoda\",\"duration\":\"Practice\"},");
            // Paid Resources
            resources.append("{\"title\":\"Kubernetes Masterclass - Udemy\",\"url\":\"https://www.udemy.com/course/kubernetes-certified-administrator/\",\"type\":\"PAID\",\"platform\":\"Udemy\",\"duration\":\"25 hours\"},");
            resources.append("{\"title\":\"Kubernetes - Coursera\",\"url\":\"https://www.coursera.org/learn/kubernetes\",\"type\":\"PAID\",\"platform\":\"Coursera\",\"duration\":\"2 months\"}");
        } else if (skillLower.contains("data structures") || skillLower.contains("algorithms") || skillLower.contains("dsa")) {
            // Free Resources
            resources.append("{\"title\":\"DSA Tutorial - GeeksforGeeks\",\"url\":\"https://www.geeksforgeeks.org/data-structures/\",\"type\":\"FREE\",\"platform\":\"GeeksforGeeks\",\"duration\":\"20 hours\"},");
            resources.append("{\"title\":\"DSA Course - FreeCodeCamp\",\"url\":\"https://www.freecodecamp.org/news/data-structures-and-algorithms-course/\",\"type\":\"FREE\",\"platform\":\"FreeCodeCamp\",\"duration\":\"15 hours\"},");
            resources.append("{\"title\":\"DSA Practice - LeetCode\",\"url\":\"https://leetcode.com/problemset/all/\",\"type\":\"FREE\",\"platform\":\"LeetCode\",\"duration\":\"Practice\"},");
            resources.append("{\"title\":\"DSA Visualizations - VisualAlgo\",\"url\":\"https://visualgo.net/\",\"type\":\"FREE\",\"platform\":\"VisualAlgo\",\"duration\":\"Practice\"},");
            // Paid Resources
            resources.append("{\"title\":\"DSA Masterclass - Udemy\",\"url\":\"https://www.udemy.com/course/master-data-structures-algorithms/\",\"type\":\"PAID\",\"platform\":\"Udemy\",\"duration\":\"30 hours\"},");
            resources.append("{\"title\":\"DSA - Coursera\",\"url\":\"https://www.coursera.org/learn/data-structures-algorithms\",\"type\":\"PAID\",\"platform\":\"Coursera\",\"duration\":\"2 months\"}");
        } else if (skillLower.contains("hibernate") || skillLower.contains("jpa")) {
            // Free Resources
            resources.append("{\"title\":\"Hibernate Documentation\",\"url\":\"https://docs.jboss.org/hibernate/orm/\",\"type\":\"FREE\",\"platform\":\"Hibernate\",\"duration\":\"Self-paced\"},");
            resources.append("{\"title\":\"JPA Tutorial - Baeldung\",\"url\":\"https://www.baeldung.com/jpa\",\"type\":\"FREE\",\"platform\":\"Baeldung\",\"duration\":\"10 hours\"},");
            resources.append("{\"title\":\"Hibernate Tutorial - TutorialsPoint\",\"url\":\"https://www.tutorialspoint.com/hibernate/\",\"type\":\"FREE\",\"platform\":\"TutorialsPoint\",\"duration\":\"8 hours\"},");
            resources.append("{\"title\":\"JPA Practice - GitHub\",\"url\":\"https://github.com/hibernate/hibernate-orm\",\"type\":\"FREE\",\"platform\":\"GitHub\",\"duration\":\"Practice\"},");
            // Paid Resources
            resources.append("{\"title\":\"Hibernate Masterclass - Udemy\",\"url\":\"https://www.udemy.com/course/hibernate-tutorial/\",\"type\":\"PAID\",\"platform\":\"Udemy\",\"duration\":\"20 hours\"},");
            resources.append("{\"title\":\"JPA - Coursera\",\"url\":\"https://www.coursera.org/learn/jpa\",\"type\":\"PAID\",\"platform\":\"Coursera\",\"duration\":\"1 month\"}");
        } else {
            // Generic fallback for unknown skills
            resources.append("{\"title\":\"Official Documentation\",\"url\":\"https://www.google.com/search?q=" + skillName + "+documentation\",\"type\":\"FREE\",\"platform\":\"Documentation\",\"duration\":\"Self-paced\"},");
            resources.append("{\"title\":\"Free Tutorial - YouTube\",\"url\":\"https://www.youtube.com/results?search_query=" + skillName + "+tutorial\",\"type\":\"FREE\",\"platform\":\"YouTube\",\"duration\":\"Variable\"},");
            resources.append("{\"title\":\"Free Course - Coursera\",\"url\":\"https://www.coursera.org/search?query=" + skillName + "&index=prod_all_launched_products_term_optimization&filters=free\",\"type\":\"FREE\",\"platform\":\"Coursera\",\"duration\":\"Variable\"},");
            resources.append("{\"title\":\"Practice Projects - GitHub\",\"url\":\"https://github.com/search?q=" + skillName + "+projects\",\"type\":\"FREE\",\"platform\":\"GitHub\",\"duration\":\"Practice\"},");
            resources.append("{\"title\":\"Paid Course - Udemy\",\"url\":\"https://www.udemy.com/courses/search/?q=" + skillName + "\",\"type\":\"PAID\",\"platform\":\"Udemy\",\"duration\":\"Variable\"},");
            resources.append("{\"title\":\"Paid Course - Coursera\",\"url\":\"https://www.coursera.org/search?query=" + skillName + "\",\"type\":\"PAID\",\"platform\":\"Coursera\",\"duration\":\"Variable\"}");
        }
        
        resources.append("]");
        return resources.toString();
    }

    private Map<String, Object> generateFallbackAnalysis(String resumeText, String jobDescription, String requiredSkills) {
        Map<String, Object> fallback = new java.util.HashMap<>();

        System.out.println("=== FALLBACK ANALYSIS DEBUG ===");
        System.out.println("Resume Text (first 200 chars): " + (resumeText != null ? resumeText.substring(0, Math.min(200, resumeText.length())) : "null"));
        System.out.println("Job Description: " + jobDescription);
        System.out.println("Required Skills: " + requiredSkills);

        List<String> resumeSkills = extractSkillsFromText(resumeText);
        List<String> requiredSkillsList = extractSkillsFromText(jobDescription + " " + (requiredSkills != null ? requiredSkills : ""));

        System.out.println("Extracted Resume Skills: " + resumeSkills);
        System.out.println("Extracted Required Skills: " + requiredSkillsList);

        List<String> matchingSkills = new ArrayList<>();
        List<Map<String, String>> missingSkills = new ArrayList<>();

        for (String requiredSkill : requiredSkillsList) {
            if (resumeSkills.contains(requiredSkill.toLowerCase()) || resumeSkills.contains(requiredSkill)) {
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

        System.out.println("Matching Skills: " + matchingSkills);
        System.out.println("Missing Skills: " + missingSkills);
        System.out.println("Match Score: " + matchScore);
        System.out.println("==============================");

        fallback.put("matchingSkills", matchingSkills);
        fallback.put("missingSkills", missingSkills);
        fallback.put("matchScore", matchScore);

        return fallback;
    }

    private List<String> extractSkillsFromText(String text) {
        List<String> skills = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return skills;
        }

        // Expanded skill database with common technologies
        String[] commonSkills = {
                "java", "python", "javascript", "react", "spring", "spring boot", "sql", "mysql",
                "postgresql", "mongodb", "html", "css", "nodejs", "angular", "vue", "docker",
                "kubernetes", "aws", "azure", "gcp", "git", "linux", "redis", "typescript",
                "graphql", "rest", "api", "microservices", "agile", "scrum", "jenkins",
                "cicd", "ci/cd", "testing", "junit", "mockito", "hibernate", "jpa", "maven",
                "gradle", "kafka", "rabbitmq", "elasticsearch", "logstash", "kibana",
                "nginx", "apache", "tomcat", "jboss", "webpack", "babel", "jest",
                "cypress", "selenium", "jira", "confluence", "bitbucket", "github",
                "gitlab", "terraform", "ansible", "chef", "puppet", "vagrant",
                "swift", "kotlin", "rust", "go", "scala", "groovy", "ruby", "php",
                "c++", "c#", ".net", "asp.net", "mvc", "entity framework", "linq",
                "xamarin", "flutter", "react native", "android", "ios", "mobile",
                "machine learning", "deep learning", "ai", "artificial intelligence",
                "data science", "big data", "hadoop", "spark", "tensorflow", "pytorch",
                "keras", "pandas", "numpy", "scikit-learn", "matplotlib", "seaborn",
                "tableau", "power bi", "excel", "vba", "powerpoint", "word",
                "rest api", "rest apis", "data structures", "algorithms", "dsa",
                "github", "git and github"
        };

        String lowerText = text.toLowerCase();
        for (String skill : commonSkills) {
            if (lowerText.contains(skill.toLowerCase())) {
                if (!skills.contains(skill)) {
                    skills.add(skill);
                }
            }
        }

        System.out.println("Extracted skills from text: " + skills);
        return skills;
    }

    public DashboardDataDTO getDashboardData(Long userId, Long analysisId) {
        ResumeAnalysis analysis = analysisRepository.findByUserIdAndId(userId, analysisId)
                .orElseThrow(() -> new ResourceNotFoundException("Analysis not found"));

        DashboardDataDTO dto = new DashboardDataDTO();
        dto.setAnalysisId(analysis.getId());
        dto.setMatchPercentage(analysis.getMatchPercentage());
        dto.setSelectionProbability(analysis.getSelectionProbability());
        dto.setCompetencyLevel(analysis.getCompetencyLevel());
        dto.setAnalysisDate(analysis.getAnalysisDate());
        dto.setJobTitle(analysis.getJobDescription().getJobTitle());
        dto.setCompanyName(analysis.getJobDescription().getCompanyName());

        // Get matching skills
        List<String> matchingSkills = new ArrayList<>();
        for (MatchingSkill skill : analysis.getMatchingSkills()) {
            matchingSkills.add(skill.getSkillName());
        }
        dto.setMatchingSkills(matchingSkills);

        // Get missing skills
        List<DashboardDataDTO.MissingSkillDTO> missingSkills = new ArrayList<>();
        for (MissingSkill skill : analysis.getMissingSkills()) {
            DashboardDataDTO.MissingSkillDTO missingSkillDTO = new DashboardDataDTO.MissingSkillDTO();
            missingSkillDTO.setSkillName(skill.getSkillName());
            missingSkillDTO.setImportanceLevel(skill.getImportanceLevel());
            missingSkillDTO.setSkillCategory(skill.getSkillCategory());
            missingSkills.add(missingSkillDTO);
        }
        dto.setMissingSkills(missingSkills);

        // Calculate roadmap completion
        int totalRoadmapItems = analysis.getLearningRoadmaps().size();
        int completedItems = (int) analysis.getLearningRoadmaps().stream()
                .filter(r -> "COMPLETED".equals(r.getStatus())).count();
        int completionPercentage = totalRoadmapItems > 0 ? (completedItems * 100) / totalRoadmapItems : 0;
        dto.setRoadmapCompletionPercentage(completionPercentage);

        // Set skill distribution (simplified)
        dto.setSkillDistribution(Map.of(
                "Technical", matchingSkills.size(),
                "Soft Skills", 0,
                "Tools", 0
        ));

        // Set average test score (placeholder)
        dto.setAverageTestScore(BigDecimal.valueOf(75.0));

        return dto;
    }
}
