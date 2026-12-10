package com.resume.analyzer.service;

import com.resume.analyzer.dto.InterviewQuestionDTO;
import com.resume.analyzer.dto.TestResultDTO;
import com.resume.analyzer.dto.TestSubmissionDTO;
import com.resume.analyzer.entity.InterviewQuestion;
import com.resume.analyzer.entity.ResumeAnalysis;
import com.resume.analyzer.entity.TestResult;
import com.resume.analyzer.entity.User;
import com.resume.analyzer.exception.ResourceNotFoundException;
import com.resume.analyzer.repository.InterviewQuestionRepository;
import com.resume.analyzer.repository.ResumeAnalysisRepository;
import com.resume.analyzer.repository.TestResultRepository;
import com.resume.analyzer.repository.UserRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class InterviewService {

    private final InterviewQuestionRepository questionRepository;
    private final TestResultRepository testResultRepository;
    private final UserRepository userRepository;
    private final ResumeAnalysisRepository analysisRepository;
    private final ObjectMapper objectMapper;

    public List<InterviewQuestionDTO> getQuestions(String category, String skillTopic, String difficultyLevel) {
        List<InterviewQuestion> questions;

        if (skillTopic != null && !skillTopic.isEmpty()) {
            if (difficultyLevel != null && !difficultyLevel.isEmpty()) {
                questions = questionRepository.findByCategoryAndSkillTopicAndDifficultyLevel(category, skillTopic, difficultyLevel);
            } else {
                questions = questionRepository.findByCategoryAndSkillTopic(category, skillTopic);
            }
        } else {
            if (difficultyLevel != null && !difficultyLevel.isEmpty()) {
                questions = questionRepository.findByCategoryAndDifficultyLevel(category, difficultyLevel);
            } else {
                questions = questionRepository.findByCategory(category);
            }
        }

        // If no questions found in database, generate sample questions
        if (questions == null || questions.isEmpty()) {
            questions = generateSampleQuestions(category, skillTopic, difficultyLevel);
        }

        // Ensure we have 30-40 questions
        int targetMinQuestions = 30;
        int targetMaxQuestions = 40;
        
        if (questions.size() < targetMinQuestions) {
            // Generate more sample questions to reach minimum
            List<InterviewQuestion> additionalQuestions = generateSampleQuestions(category, skillTopic, difficultyLevel);
            while (questions.size() < targetMinQuestions && !additionalQuestions.isEmpty()) {
                questions.addAll(additionalQuestions);
                // Generate more if needed
                if (questions.size() < targetMinQuestions) {
                    additionalQuestions = generateSampleQuestions(category, skillTopic, difficultyLevel);
                }
            }
        }

        // If we have more than max, randomly select maxQuestions
        if (questions.size() > targetMaxQuestions) {
            java.util.Collections.shuffle(questions);
            questions = questions.subList(0, targetMaxQuestions);
        }

        List<InterviewQuestionDTO> dtos = new ArrayList<>();
        for (InterviewQuestion question : questions) {
            InterviewQuestionDTO dto = new InterviewQuestionDTO();
            dto.setId(question.getId());
            dto.setSkillTopic(question.getSkillTopic());
            dto.setCategory(question.getCategory());
            dto.setQuestionText(question.getQuestionText());
            dto.setQuestionType(question.getQuestionType());
            dto.setDifficultyLevel(question.getDifficultyLevel());

            // Parse options if MCQ
            if ("MCQ".equals(question.getQuestionType()) && question.getOptions() != null) {
                try {
                    List<String> options = objectMapper.readValue(question.getOptions(), new TypeReference<List<String>>() {});
                    dto.setOptions(options);
                } catch (Exception e) {
                    dto.setOptions(new ArrayList<>());
                }
            }

            dto.setCorrectAnswer(question.getCorrectAnswer());
            dto.setExplanation(question.getExplanation());
            dtos.add(dto);
        }

        return dtos;
    }

    @Transactional
    private List<InterviewQuestion> generateSampleQuestions(String category, String skillTopic, String difficultyLevel) {
        List<InterviewQuestion> questions = new ArrayList<>();
        String topic = skillTopic != null && !skillTopic.isEmpty() ? skillTopic : "General";
        String difficulty = difficultyLevel != null && !difficultyLevel.isEmpty() ? difficultyLevel : "Medium";

        if (category.equals("Technical")) {
            if (topic.toLowerCase().contains("java")) {
                questions.addAll(generateJavaQuestions(difficulty));
            } else if (topic.toLowerCase().contains("spring") || topic.toLowerCase().contains("spring boot")) {
                questions.addAll(generateSpringBootQuestions(difficulty));
            } else if (topic.toLowerCase().contains("mysql") || topic.toLowerCase().contains("sql") || topic.toLowerCase().contains("dbms")) {
                questions.addAll(generateMySQLQuestions(difficulty));
            } else if (topic.toLowerCase().contains("docker")) {
                questions.addAll(generateDockerQuestions(difficulty));
            } else if (topic.toLowerCase().contains("aws")) {
                questions.addAll(generateAWSQuestions(difficulty));
            } else if (topic.toLowerCase().contains("data structures") || topic.toLowerCase().contains("algorithms") || topic.toLowerCase().contains("dsa")) {
                questions.addAll(generateDSAQuestions(difficulty));
            } else if (topic.toLowerCase().contains("react") || topic.toLowerCase().contains("javascript") || topic.toLowerCase().contains("html") || topic.toLowerCase().contains("css")) {
                questions.addAll(generateReactQuestions(difficulty));
            } else if (topic.toLowerCase().contains("git") || topic.toLowerCase().contains("github")) {
                questions.addAll(generateGitQuestions(difficulty));
            } else if (topic.toLowerCase().contains("kubernetes") || topic.toLowerCase().contains("k8s")) {
                questions.addAll(generateKubernetesQuestions(difficulty));
            } else if (topic.toLowerCase().contains("azure")) {
                questions.addAll(generateAzureQuestions(difficulty));
            } else if (topic.toLowerCase().contains("hibernate") || topic.toLowerCase().contains("jpa")) {
                questions.addAll(generateHibernateQuestions(difficulty));
            } else if (topic.toLowerCase().contains("microservices")) {
                questions.addAll(generateMicroservicesQuestions(difficulty));
            } else if (topic.toLowerCase().contains("rest") || topic.toLowerCase().contains("api")) {
                questions.addAll(generateRESTAPIQuestions(difficulty));
            } else if (topic.toLowerCase().contains("oop") || topic.toLowerCase().contains("object oriented")) {
                questions.addAll(generateOOPQuestions(difficulty));
            } else if (topic.toLowerCase().contains("system design") || topic.toLowerCase().contains("design patterns")) {
                questions.addAll(generateSystemDesignQuestions(difficulty));
            } else if (topic.toLowerCase().contains("os") || topic.toLowerCase().contains("operating system")) {
                questions.addAll(generateOSQuestions(difficulty));
            } else if (topic.toLowerCase().contains("network") || topic.toLowerCase().contains("computer network")) {
                questions.addAll(generateNetworkQuestions(difficulty));
            } else {
                questions.addAll(generateGeneralTechnicalQuestions(difficulty));
            }
        } else {
            questions.addAll(generateAptitudeQuestions(difficulty));
        }

        // Save sample questions to database so they have proper IDs for submission
        List<InterviewQuestion> savedQuestions = new ArrayList<>();
        for (InterviewQuestion question : questions) {
            InterviewQuestion saved = questionRepository.save(question);
            savedQuestions.add(saved);
        }

        return savedQuestions;
    }

    private List<InterviewQuestion> generateJavaQuestions(String difficulty) {
        List<InterviewQuestion> questions = new ArrayList<>();
        
        questions.add(createQuestion("Java", "Technical", "What is the difference between == and equals() in Java?", "MCQ", difficulty, 
            "[\"== compares references, equals() compares values\", \"== compares values, equals() compares references\", \"Both are the same\", \"None of the above\"]", 
            "== compares references, equals() compares values", 
            "The == operator compares object references, while equals() method compares the actual content of objects."));
        
        questions.add(createQuestion("Java", "Technical", "Which keyword is used to prevent method overriding in Java?", "MCQ", difficulty,
            "[\"static\", \"final\", \"abstract\", \"synchronized\"]",
            "final",
            "The final keyword prevents method overriding. Once a method is declared as final, it cannot be overridden by subclasses."));
        
        questions.add(createQuestion("Java", "Technical", "What is the purpose of the garbage collector in Java?", "MCQ", difficulty,
            "[\"To clean up unused objects\", \"To compile code faster\", \"To optimize memory usage\", \"To handle exceptions\"]",
            "To clean up unused objects",
            "The garbage collector automatically reclaims memory used by objects that are no longer reachable, preventing memory leaks."));
        
        questions.add(createQuestion("Java", "Technical", "Which interface is used to sort objects in Java?", "MCQ", difficulty,
            "[\"Runnable\", \"Comparable\", \"Serializable\", \"Cloneable\"]",
            "Comparable",
            "The Comparable interface provides a natural ordering for objects, allowing them to be sorted using Collections.sort()."));
        
        questions.add(createQuestion("Java", "Technical", "What is a thread in Java?", "MCQ", difficulty,
            "[\"A process\", \"A lightweight subprocess\", \"A class\", \"A method\"]",
            "A lightweight subprocess",
            "A thread is a lightweight subprocess that shares the same memory space as other threads in the same process."));
        
        questions.add(createQuestion("Java", "Technical", "What is the difference between ArrayList and LinkedList in Java?", "MCQ", difficulty,
            "[\"ArrayList is backed by array, LinkedList by linked nodes\", \"LinkedList is backed by array, ArrayList by linked nodes\", \"Both are the same\", \"None of the above\"]",
            "ArrayList is backed by array, LinkedList by linked nodes",
            "ArrayList uses a dynamic array for storage, providing O(1) random access. LinkedList uses a doubly-linked list, providing O(1) insertion/deletion."));
        
        questions.add(createQuestion("Java", "Technical", "What is the purpose of the transient keyword in Java?", "MCQ", difficulty,
            "[\"To skip serialization of a field\", \"To make a field constant\", \"To make a field static\", \"To make a field private\"]",
            "To skip serialization of a field",
            "The transient keyword indicates that a field should not be serialized when the object is serialized."));
        
        questions.add(createQuestion("Java", "Technical", "What is a HashMap in Java?", "MCQ", difficulty,
            "[\"A map that stores key-value pairs using hashing\", \"A list of key-value pairs\", \"A set of keys\", \"A sorted map\"]",
            "A map that stores key-value pairs using hashing",
            "HashMap uses a hash table to store key-value pairs, providing O(1) average time complexity for get and put operations."));
        
        questions.add(createQuestion("Java", "Technical", "What is the difference between interface and abstract class in Java?", "MCQ", difficulty,
            "[\"Interface cannot have implementation, abstract class can\", \"Abstract class cannot have implementation, interface can\", \"Both are the same\", \"None of the above\"]",
            "Interface cannot have implementation, abstract class can",
            "Interfaces can only have abstract methods (prior to Java 8), while abstract classes can have both abstract and concrete methods."));
        
        questions.add(createQuestion("Java", "Technical", "What is the purpose of the volatile keyword in Java?", "MCQ", difficulty,
            "[\"To ensure visibility of changes across threads\", \"To make a variable constant\", \"To prevent serialization\", \"To make a method synchronized\"]",
            "To ensure visibility of changes across threads",
            "The volatile keyword ensures that changes to a variable are immediately visible to other threads, preventing thread caching issues."));
        
        return questions;
    }

    private List<InterviewQuestion> generateSpringBootQuestions(String difficulty) {
        List<InterviewQuestion> questions = new ArrayList<>();
        
        questions.add(createQuestion("Spring Boot", "Technical", "What is the main purpose of Spring Boot?", "MCQ", difficulty,
            "[\"To simplify Spring application setup\", \"To create databases\", \"To write unit tests\", \"To manage dependencies\"]",
            "To simplify Spring application setup",
            "Spring Boot provides auto-configuration and starter dependencies to simplify the setup and development of Spring applications."));
        
        questions.add(createQuestion("Spring Boot", "Technical", "Which annotation is used to mark a class as a Spring Boot application?", "MCQ", difficulty,
            "[\"@SpringBootApplication\", \"@Configuration\", \"@Component\", \"@Service\"]",
            "@SpringBootApplication",
            "@SpringBootApplication is a meta-annotation that combines @Configuration, @EnableAutoConfiguration, and @ComponentScan."));
        
        questions.add(createQuestion("Spring Boot", "Technical", "What is dependency injection in Spring?", "MCQ", difficulty,
            "[\"A design pattern to inject dependencies\", \"A database connection\", \"A testing framework\", \"A build tool\"]",
            "A design pattern to inject dependencies",
            "Dependency injection is a design pattern where dependencies are provided to objects rather than objects creating their dependencies."));
        
        questions.add(createQuestion("Spring Boot", "Technical", "What is the purpose of @RestController?", "MCQ", difficulty,
            "[\"To create RESTful web services\", \"To configure database\", \"To handle exceptions\", \"To schedule tasks\"]",
            "To create RESTful web services",
            "@RestController combines @Controller and @ResponseBody, making it ideal for building RESTful APIs that return JSON/XML."));
        
        questions.add(createQuestion("Spring Boot", "Technical", "What is Spring Data JPA?", "MCQ", difficulty,
            "[\"A database abstraction layer\", \"A testing framework\", \"A security module\", \"A build tool\"]",
            "A database abstraction layer",
            "Spring Data JPA provides a repository abstraction over JPA, simplifying database operations."));
        
        questions.add(createQuestion("Spring Boot", "Technical", "What is @Autowired used for in Spring?", "MCQ", difficulty,
            "[\"To automatically inject dependencies\", \"To create beans\", \"To configure properties\", \"To handle exceptions\"]",
            "To automatically inject dependencies",
            "@Autowired annotation is used for automatic dependency injection in Spring, allowing Spring to resolve and inject collaborating beans."));
        
        questions.add(createQuestion("Spring Boot", "Technical", "What is a Spring Bean?", "MCQ", difficulty,
            "[\"An object managed by Spring container\", \"A Java class\", \"A database entity\", \"A REST endpoint\"]",
            "An object managed by Spring container",
            "A Spring Bean is an object that is instantiated, assembled, and managed by the Spring IoC container."));
        
        questions.add(createQuestion("Spring Boot", "Technical", "What is the purpose of @Service annotation?", "MCQ", difficulty,
            "[\"To mark a class as a service layer component\", \"To configure database\", \"To handle web requests\", \"To schedule tasks\"]",
            "To mark a class as a service layer component",
            "@Service is a specialization of @Component, indicating that the class is a service layer component in the business logic layer."));
        
        questions.add(createQuestion("Spring Boot", "Technical", "What is application.properties in Spring Boot?", "MCQ", difficulty,
            "[\"Configuration file for application settings\", \"A Java class file\", \"A test file\", \"A build configuration\"]",
            "Configuration file for application settings",
            "application.properties is used to configure various application settings like database connection, server port, and logging."));
        
        questions.add(createQuestion("Spring Boot", "Technical", "What is @RequestMapping used for?", "MCQ", difficulty,
            "[\"To map HTTP requests to handler methods\", \"To configure database\", \"To inject dependencies\", \"To handle exceptions\"]",
            "To map HTTP requests to handler methods",
            "@RequestMapping is used to map web requests to specific handler methods in Spring MVC controllers."));
        
        return questions;
    }

    private List<InterviewQuestion> generateMySQLQuestions(String difficulty) {
        List<InterviewQuestion> questions = new ArrayList<>();
        
        questions.add(createQuestion("MySQL", "Technical", "What is the primary key in a database?", "MCQ", difficulty,
            "[\"A unique identifier for each record\", \"A foreign key reference\", \"A data type\", \"An index\"]",
            "A unique identifier for each record",
            "A primary key is a column or set of columns that uniquely identifies each row in a table."));
        
        questions.add(createQuestion("MySQL", "Technical", "What is a foreign key?", "MCQ", difficulty,
            "[\"A key that references another table's primary key\", \"A unique identifier\", \"A data type\", \"An index\"]",
            "A key that references another table's primary key",
            "A foreign key establishes a relationship between two tables by referencing the primary key of another table."));
        
        questions.add(createQuestion("MySQL", "Technical", "What is the difference between DELETE and TRUNCATE?", "MCQ", difficulty,
            "[\"DELETE removes rows one by one, TRUNCATE removes all rows at once\", \"TRUNCATE removes rows one by one, DELETE removes all at once\", \"Both are the same\", \"None of the above\"]",
            "DELETE removes rows one by one, TRUNCATE removes all rows at once",
            "DELETE is a DML operation that can be rolled back, while TRUNCATE is a DDL operation that cannot be rolled back."));
        
        questions.add(createQuestion("MySQL", "Technical", "What is an index in MySQL?", "MCQ", difficulty,
            "[\"A data structure to speed up data retrieval\", \"A primary key\", \"A foreign key\", \"A constraint\"]",
            "A data structure to speed up data retrieval",
            "An index improves the speed of data retrieval operations on a database table at the cost of additional writes and storage space."));
        
        questions.add(createQuestion("MySQL", "Technical", "What is a JOIN in SQL?", "MCQ", difficulty,
            "[\"A clause to combine rows from two or more tables\", \"A function to aggregate data\", \"A constraint to validate data\", \"A type of index\"]",
            "A clause to combine rows from two or more tables",
            "JOIN clauses are used to combine rows from two or more tables based on a related column between them."));
        
        questions.add(createQuestion("MySQL", "Technical", "What is the difference between INNER JOIN and LEFT JOIN?", "MCQ", difficulty,
            "[\"INNER JOIN returns matching rows, LEFT JOIN returns all from left table\", \"LEFT JOIN returns matching rows, INNER JOIN returns all from left table\", \"Both are the same\", \"None of the above\"]",
            "INNER JOIN returns matching rows, LEFT JOIN returns all from left table",
            "INNER JOIN returns only rows with matching values in both tables, while LEFT JOIN returns all rows from the left table and matching rows from the right table."));
        
        questions.add(createQuestion("MySQL", "Technical", "What is a UNIQUE constraint in SQL?", "MCQ", difficulty,
            "[\"Ensures all values in a column are different\", \"Allows duplicate values\", \"Creates an index\", \"Defines a foreign key\"]",
            "Ensures all values in a column are different",
            "A UNIQUE constraint ensures that all values in a column are different from each other, similar to a primary key but allows NULL values."));
        
        questions.add(createQuestion("MySQL", "Technical", "What is the GROUP BY clause used for?", "MCQ", difficulty,
            "[\"To group rows that have the same values\", \"To sort data\", \"To filter data\", \"To join tables\"]",
            "To group rows that have the same values",
            "GROUP BY is used to arrange identical data into groups, often used with aggregate functions like COUNT, SUM, AVG."));
        
        questions.add(createQuestion("MySQL", "Technical", "What is the HAVING clause in SQL?", "MCQ", difficulty,
            "[\"To filter groups after GROUP BY\", \"To filter rows before GROUP BY\", \"To sort data\", \"To join tables\"]",
            "To filter groups after GROUP BY",
            "HAVING is used to filter the results of GROUP BY, similar to WHERE but operates on groups rather than individual rows."));
        
        questions.add(createQuestion("MySQL", "Technical", "What is a transaction in MySQL?", "MCQ", difficulty,
            "[\"A sequence of operations treated as a single unit\", \"A single SQL query\", \"A database backup\", \"A user session\"]",
            "A sequence of operations treated as a single unit",
            "A transaction is a sequence of one or more SQL operations that are treated as a single unit of work, either all succeed or all fail."));
        
        return questions;
    }

    private List<InterviewQuestion> generateDockerQuestions(String difficulty) {
        List<InterviewQuestion> questions = new ArrayList<>();
        
        questions.add(createQuestion("Docker", "Technical", "What is a Docker container?", "MCQ", difficulty,
            "[\"A lightweight, standalone package of software\", \"A virtual machine\", \"A database\", \"A programming language\"]",
            "A lightweight, standalone package of software",
            "A Docker container is a lightweight, standalone, executable software package that includes everything needed to run an application."));
        
        questions.add(createQuestion("Docker", "Technical", "What is a Docker image?", "MCQ", difficulty,
            "[\"A read-only template for containers\", \"A running container\", \"A configuration file\", \"A volume\"]",
            "A read-only template for containers",
            "A Docker image is a read-only template that contains the application code, libraries, dependencies, and runtime needed to run a container."));
        
        questions.add(createQuestion("Docker", "Technical", "What is Docker Compose?", "MCQ", difficulty,
            "[\"A tool for defining and running multi-container applications\", \"A container registry\", \"A monitoring tool\", \"A build tool\"]",
            "A tool for defining and running multi-container applications",
            "Docker Compose is a tool for defining and running multi-container Docker applications using a YAML file."));
        
        questions.add(createQuestion("Docker", "Technical", "What is the purpose of a Dockerfile?", "MCQ", difficulty,
            "[\"To define how to build a Docker image\", \"To run containers\", \"To store images\", \"To monitor containers\"]",
            "To define how to build a Docker image",
            "A Dockerfile is a text document that contains all the commands to assemble a Docker image."));
        
        questions.add(createQuestion("Docker", "Technical", "What is Docker Hub?", "MCQ", difficulty,
            "[\"A cloud-based registry for Docker images\", \"A container orchestration tool\", \"A monitoring service\", \"A build tool\"]",
            "A cloud-based registry for Docker images",
            "Docker Hub is a cloud-based repository where users can store, share, and download Docker images."));
        
        questions.add(createQuestion("Docker", "Technical", "What is a Docker volume?", "MCQ", difficulty,
            "[\"A mechanism for persisting data generated by containers\", \"A container image\", \"A network configuration\", \"A build tool\"]",
            "A mechanism for persisting data generated by containers",
            "Docker volumes are the preferred mechanism for persisting data generated by and used by Docker containers."));
        
        questions.add(createQuestion("Docker", "Technical", "What is the difference between CMD and ENTRYPOINT in Docker?", "MCQ", difficulty,
            "[\"CMD can be overridden, ENTRYPOINT cannot be easily overridden\", \"ENTRYPOINT can be overridden, CMD cannot\", \"Both are the same\", \"None of the above\"]",
            "CMD can be overridden, ENTRYPOINT cannot be easily overridden",
            "CMD provides default commands that can be overridden, while ENTRYPOINT defines the executable that runs when the container starts and is harder to override."));
        
        questions.add(createQuestion("Docker", "Technical", "What is Docker Swarm?", "MCQ", difficulty,
            "[\"A native clustering and orchestration tool for Docker\", \"A container registry\", \"A monitoring tool\", \"A build tool\"]",
            "A native clustering and orchestration tool for Docker",
            "Docker Swarm is Docker's native clustering and orchestration tool for managing multiple containers across multiple hosts."));
        
        questions.add(createQuestion("Docker", "Technical", "What is the purpose of .dockerignore file?", "MCQ", difficulty,
            "[\"To exclude files from Docker build context\", \"To configure Docker daemon\", \"To define network settings\", \"To set environment variables\"]",
            "To exclude files from Docker build context",
            "The .dockerignore file specifies patterns to exclude files from the Docker build context, similar to .gitignore for Git."));
        
        questions.add(createQuestion("Docker", "Technical", "What is a Docker registry?", "MCQ", difficulty,
            "[\"A storage and distribution system for Docker images\", \"A container runtime\", \"A monitoring service\", \"A build tool\"]",
            "A storage and distribution system for Docker images",
            "A Docker registry is a storage and distribution system for named Docker images, allowing users to push and pull images."));
        
        return questions;
    }

    private List<InterviewQuestion> generateAWSQuestions(String difficulty) {
        List<InterviewQuestion> questions = new ArrayList<>();
        
        questions.add(createQuestion("AWS", "Technical", "What is EC2 in AWS?", "MCQ", difficulty,
            "[\"Elastic Compute Cloud - virtual servers\", \"A database service\", \"A storage service\", \"A content delivery network\"]",
            "Elastic Compute Cloud - virtual servers",
            "Amazon EC2 provides scalable computing capacity in the AWS cloud, allowing users to launch virtual servers."));
        
        questions.add(createQuestion("AWS", "Technical", "What is S3 in AWS?", "MCQ", difficulty,
            "[\"Simple Storage Service - object storage\", \"A database service\", \"A compute service\", \"A networking service\"]",
            "Simple Storage Service - object storage",
            "Amazon S3 is an object storage service that offers industry-leading scalability, data availability, security, and performance."));
        
        questions.add(createQuestion("AWS", "Technical", "What is RDS in AWS?", "MCQ", difficulty,
            "[\"Relational Database Service\", \"A storage service\", \"A compute service\", \"A messaging service\"]",
            "Relational Database Service",
            "Amazon RDS is a managed relational database service that provides cost-efficient and resizable capacity while automating time-consuming administration tasks."));
        
        questions.add(createQuestion("AWS", "Technical", "What is Lambda in AWS?", "MCQ", difficulty,
            "[\"Serverless compute service\", \"A database service\", \"A storage service\", \"A networking service\"]",
            "Serverless compute service",
            "AWS Lambda is a serverless compute service that runs code in response to events and automatically manages the compute resources."));
        
        questions.add(createQuestion("AWS", "Technical", "What is VPC in AWS?", "MCQ", difficulty,
            "[\"Virtual Private Cloud - isolated network\", \"A public cloud\", \"A database service\", \"A storage service\"]",
            "Virtual Private Cloud - isolated network",
            "Amazon VPC lets users provision a logically isolated section of the AWS Cloud where they can launch AWS resources in a virtual network."));
        
        questions.add(createQuestion("AWS", "Technical", "What is IAM in AWS?", "MCQ", difficulty,
            "[\"Identity and Access Management service\", \"A database service\", \"A storage service\", \"A compute service\"]",
            "Identity and Access Management service",
            "AWS IAM enables you to securely control access to AWS services and resources for your users."));
        
        questions.add(createQuestion("AWS", "Technical", "What is CloudFront in AWS?", "MCQ", difficulty,
            "[\"Content Delivery Network service\", \"A database service\", \"A compute service\", \"A storage service\"]",
            "Content Delivery Network service",
            "Amazon CloudFront is a fast content delivery network service that securely delivers data, videos, applications, and APIs to customers globally."));
        
        questions.add(createQuestion("AWS", "Technical", "What is EBS in AWS?", "MCQ", difficulty,
            "[\"Elastic Block Store - block storage\", \"A database service\", \"A compute service\", \"A networking service\"]",
            "Elastic Block Store - block storage",
            "Amazon EBS provides block level storage volumes for use with EC2 instances."));
        
        questions.add(createQuestion("AWS", "Technical", "What is Route 53 in AWS?", "MCQ", difficulty,
            "[\"DNS web service\", \"A database service\", \"A compute service\", \"A storage service\"]",
            "DNS web service",
            "Amazon Route 53 is a highly available and scalable Domain Name System web service."));
        
        questions.add(createQuestion("AWS", "Technical", "What is CloudWatch in AWS?", "MCQ", difficulty,
            "[\"Monitoring and observability service\", \"A database service\", \"A compute service\", \"A storage service\"]",
            "Monitoring and observability service",
            "Amazon CloudWatch provides monitoring and observability for AWS resources and applications."));
        
        return questions;
    }

    private List<InterviewQuestion> generateDSAQuestions(String difficulty) {
        List<InterviewQuestion> questions = new ArrayList<>();
        
        questions.add(createQuestion("Data Structures", "Technical", "What is the time complexity of binary search?", "MCQ", difficulty,
            "[\"O(log n)\", \"O(n)\", \"O(n^2)\", \"O(1)\"]",
            "O(log n)",
            "Binary search has a time complexity of O(log n) because it divides the search space in half with each iteration."));
        
        questions.add(createQuestion("Data Structures", "Technical", "What is a stack?", "MCQ", difficulty,
            "[\"LIFO data structure\", \"FIFO data structure\", \"Random access structure\", \"Tree structure\"]",
            "LIFO data structure",
            "A stack is a Last-In-First-Out (LIFO) data structure where elements are added and removed from the same end."));
        
        questions.add(createQuestion("Data Structures", "Technical", "What is the difference between array and linked list?", "MCQ", difficulty,
            "[\"Array has fixed size, linked list has dynamic size\", \"Linked list has fixed size, array has dynamic size\", \"Both are the same\", \"None of the above\"]",
            "Array has fixed size, linked list has dynamic size",
            "Arrays have a fixed size determined at creation, while linked lists can grow or shrink dynamically by adding or removing nodes."));
        
        questions.add(createQuestion("Data Structures", "Technical", "What is a binary tree?", "MCQ", difficulty,
            "[\"A tree with at most two children per node\", \"A tree with three children per node\", \"A linear data structure\", \"A graph\"]",
            "A tree with at most two children per node",
            "A binary tree is a tree data structure where each node has at most two children, referred to as left and right child."));
        
        questions.add(createQuestion("Data Structures", "Technical", "What is the time complexity of accessing an element in an array by index?", "MCQ", difficulty,
            "[\"O(1)\", \"O(n)\", \"O(log n)\", \"O(n^2)\"]",
            "O(1)",
            "Accessing an element in an array by index is an O(1) operation because arrays provide direct random access to elements."));
        
        questions.add(createQuestion("Data Structures", "Technical", "What is a queue?", "MCQ", difficulty,
            "[\"FIFO data structure\", \"LIFO data structure\", \"Random access structure\", \"Tree structure\"]",
            "FIFO data structure",
            "A queue is a First-In-First-Out (FIFO) data structure where elements are added at the rear and removed from the front."));
        
        questions.add(createQuestion("Data Structures", "Technical", "What is the time complexity of inserting at the beginning of a linked list?", "MCQ", difficulty,
            "[\"O(1)\", \"O(n)\", \"O(log n)\", \"O(n^2)\"]",
            "O(1)",
            "Inserting at the beginning of a linked list is O(1) because you only need to update the head pointer."));
        
        questions.add(createQuestion("Data Structures", "Technical", "What is a hash table?", "MCQ", difficulty,
            "[\"A data structure that maps keys to values\", \"A sorted list\", \"A tree structure\", \"A graph\"]",
            "A data structure that maps keys to values",
            "A hash table uses a hash function to compute an index into an array of buckets, from which the desired value can be found."));
        
        questions.add(createQuestion("Data Structures", "Technical", "What is the time complexity of searching in a balanced BST?", "MCQ", difficulty,
            "[\"O(log n)\", \"O(n)\", \"O(n^2)\", \"O(1)\"]",
            "O(log n)",
            "Searching in a balanced Binary Search Tree has O(log n) time complexity because the tree height is logarithmic."));
        
        questions.add(createQuestion("Data Structures", "Technical", "What is a graph?", "MCQ", difficulty,
            "[\"A collection of nodes and edges\", \"A linear data structure\", \"A tree structure\", \"A sorted list\"]",
            "A collection of nodes and edges",
            "A graph is a non-linear data structure consisting of vertices (nodes) and edges that connect these vertices."));
        
        return questions;
    }

    private List<InterviewQuestion> generateGeneralTechnicalQuestions(String difficulty) {
        List<InterviewQuestion> questions = new ArrayList<>();
        
        questions.add(createQuestion("General", "Technical", "What is the purpose of version control systems like Git?", "MCQ", difficulty,
            "[\"To track changes in code over time\", \"To compile code\", \"To test code\", \"To deploy code\"]",
            "To track changes in code over time",
            "Version control systems like Git help developers track changes, collaborate, and manage different versions of code."));
        
        questions.add(createQuestion("General", "Technical", "What is RESTful API?", "MCQ", difficulty,
            "[\"An architectural style for web services\", \"A database\", \"A programming language\", \"A build tool\"]",
            "An architectural style for web services",
            "REST (Representational State Transfer) is an architectural style for designing networked applications using HTTP requests."));
        
        questions.add(createQuestion("General", "Technical", "What is the difference between GET and POST HTTP methods?", "MCQ", difficulty,
            "[\"GET retrieves data, POST submits data\", \"POST retrieves data, GET submits data\", \"Both are the same\", \"None of the above\"]",
            "GET retrieves data, POST submits data",
            "GET is used to retrieve data from a server, while POST is used to submit data to be processed by the server."));
        
        questions.add(createQuestion("General", "Technical", "What is JSON?", "MCQ", difficulty,
            "[\"JavaScript Object Notation - data format\", \"A programming language\", \"A database\", \"A server\"]",
            "JavaScript Object Notation - data format",
            "JSON is a lightweight data interchange format that is easy for humans to read and write and easy for machines to parse and generate."));
        
        questions.add(createQuestion("General", "Technical", "What is the purpose of unit testing?", "MCQ", difficulty,
            "[\"To test individual components of code\", \"To test the entire application\", \"To test user interface\", \"To test performance\"]",
            "To test individual components of code",
            "Unit testing involves testing individual units or components of code in isolation to ensure they work correctly."));
        
        questions.add(createQuestion("General", "Technical", "What is HTTP?", "MCQ", difficulty,
            "[\"Hypertext Transfer Protocol for web communication\", \"A programming language\", \"A database\", \"A file format\"]",
            "Hypertext Transfer Protocol for web communication",
            "HTTP is the foundation of data communication for the World Wide Web, defining how messages are formatted and transmitted."));
        
        questions.add(createQuestion("General", "Technical", "What is an API?", "MCQ", difficulty,
            "[\"Application Programming Interface for software interaction\", \"A user interface\", \"A database\", \"A programming language\"]",
            "Application Programming Interface for software interaction",
            "An API is a set of rules and protocols that allows different software applications to communicate with each other."));
        
        questions.add(createQuestion("General", "Technical", "What is the difference between monolithic and microservices architecture?", "MCQ", difficulty,
            "[\"Monolithic is single unit, microservices are independent services\", \"Microservices is single unit, monolithic are independent services\", \"Both are the same\", \"None of the above\"]",
            "Monolithic is single unit, microservices are independent services",
            "Monolithic architecture builds the application as a single unit, while microservices architecture breaks it into small, independent services."));
        
        questions.add(createQuestion("General", "Technical", "What is CI/CD?", "MCQ", difficulty,
            "[\"Continuous Integration and Continuous Deployment\", \"Code Integration and Code Development\", \"Continuous Interface and Continuous Design\", \"None of the above\"]",
            "Continuous Integration and Continuous Deployment",
            "CI/CD is a practice to automate the integration, testing, and deployment of code changes to ensure rapid and reliable software delivery."));
        
        questions.add(createQuestion("General", "Technical", "What is the purpose of logging in applications?", "MCQ", difficulty,
            "[\"To record events and debug issues\", \"To compile code\", \"To test code\", \"To deploy code\"]",
            "To record events and debug issues",
            "Logging is the practice of recording events and messages during application execution to help with debugging, monitoring, and auditing."));
        
        return questions;
    }

    private List<InterviewQuestion> generateAptitudeQuestions(String difficulty) {
        List<InterviewQuestion> questions = new ArrayList<>();
        
        questions.add(createQuestion("Quantitative", "Aptitude", "If a train travels at 60 km/h, how far will it travel in 2.5 hours?", "MCQ", difficulty,
            "[\"150 km\", \"120 km\", \"180 km\", \"200 km\"]",
            "150 km",
            "Distance = Speed × Time = 60 km/h × 2.5 h = 150 km"));
        
        questions.add(createQuestion("Quantitative", "Aptitude", "What is 25% of 200?", "MCQ", difficulty,
            "[\"50\", \"40\", \"60\", \"45\"]",
            "50",
            "25% of 200 = (25/100) × 200 = 50"));
        
        questions.add(createQuestion("Logical Reasoning", "Aptitude", "If all roses are flowers and some flowers are red, then which statement is true?", "MCQ", difficulty,
            "[\"Some roses are red\", \"All roses are red\", \"No roses are red\", \"Cannot be determined\"]",
            "Cannot be determined",
            "From the given statements, we cannot determine if any roses are red because the red flowers might not include roses."));
        
        questions.add(createQuestion("Quantitative", "Aptitude", "If the ratio of boys to girls in a class is 3:2 and there are 30 boys, how many girls are there?", "MCQ", difficulty,
            "[\"20\", \"25\", \"15\", \"18\"]",
            "20",
            "3:2 = 30:x, so x = (30 × 2) / 3 = 20"));
        
        questions.add(createQuestion("Quantitative", "Aptitude", "What is the next number in the sequence: 2, 4, 8, 16, ...?", "MCQ", difficulty,
            "[\"32\", \"24\", \"64\", \"48\"]",
            "32",
            "Each number is doubled: 2×2=4, 4×2=8, 8×2=16, 16×2=32"));
        
        questions.add(createQuestion("Quantitative", "Aptitude", "A shopkeeper sells an item at 20% profit. If the cost price is $100, what is the selling price?", "MCQ", difficulty,
            "[\"$120\", \"$80\", \"$125\", \"$115\"]",
            "$120",
            "Selling Price = Cost Price + Profit = $100 + (20% of $100) = $100 + $20 = $120"));
        
        questions.add(createQuestion("Quantitative", "Aptitude", "If 5 workers can complete a task in 10 days, how many days will 10 workers take?", "MCQ", difficulty,
            "[\"5 days\", \"10 days\", \"2 days\", \"20 days\"]",
            "5 days",
            "More workers means less time. 10 workers is double 5 workers, so time is halved: 10/2 = 5 days"));
        
        questions.add(createQuestion("Logical Reasoning", "Aptitude", "If A is the brother of B, and B is the sister of C, how is A related to C?", "MCQ", difficulty,
            "[\"Brother\", \"Sister\", \"Cousin\", \"Cannot be determined\"]",
            "Cannot be determined",
            "We don't know C's gender, so we cannot determine if A is C's brother or sister."));
        
        questions.add(createQuestion("Quantitative", "Aptitude", "What is the simple interest on $1000 at 5% per annum for 2 years?", "MCQ", difficulty,
            "[\"$100\", \"$50\", \"$200\", \"$150\"]",
            "$100",
            "Simple Interest = (Principal × Rate × Time) / 100 = (1000 × 5 × 2) / 100 = $100"));
        
        questions.add(createQuestion("Quantitative", "Aptitude", "A number when divided by 3 gives a remainder of 2. What will be the remainder when the square of the number is divided by 3?", "MCQ", difficulty,
            "[\"1\", \"2\", \"0\", \"Cannot be determined\"]",
            "1",
            "If n ≡ 2 (mod 3), then n² ≡ 4 ≡ 1 (mod 3)"));
        
        return questions;
    }

    private List<InterviewQuestion> generateReactQuestions(String difficulty) {
        List<InterviewQuestion> questions = new ArrayList<>();
        
        questions.add(createQuestion("React", "Technical", "What is React?", "MCQ", difficulty,
            "[\"A JavaScript library for building user interfaces\", \"A database\", \"A backend framework\", \"A programming language\"]",
            "A JavaScript library for building user interfaces",
            "React is a JavaScript library for building user interfaces, maintained by Facebook."));
        
        questions.add(createQuestion("React", "Technical", "What is a React component?", "MCQ", difficulty,
            "[\"A reusable piece of UI\", \"A database table\", \"A CSS file\", \"A HTML element\"]",
            "A reusable piece of UI",
            "A React component is a reusable piece of UI that can accept inputs (props) and return React elements."));
        
        questions.add(createQuestion("React", "Technical", "What is JSX in React?", "MCQ", difficulty,
            "[\"A syntax extension for JavaScript\", \"A database query language\", \"A CSS preprocessor\", \"A build tool\"]",
            "A syntax extension for JavaScript",
            "JSX is a syntax extension for JavaScript that allows you to write HTML-like code in your JavaScript files."));
        
        questions.add(createQuestion("React", "Technical", "What is useState in React?", "MCQ", difficulty,
            "[\"A hook for managing component state\", \"A hook for side effects\", \"A component lifecycle method\", \"A prop\"]",
            "A hook for managing component state",
            "useState is a React hook that lets you add state to functional components."));
        
        questions.add(createQuestion("React", "Technical", "What is useEffect in React?", "MCQ", difficulty,
            "[\"A hook for handling side effects\", \"A hook for managing state\", \"A component lifecycle method\", \"A prop\"]",
            "A hook for handling side effects",
            "useEffect is a React hook that lets you perform side effects in functional components, similar to lifecycle methods in class components."));
        
        questions.add(createQuestion("React", "Technical", "What is the Virtual DOM in React?", "MCQ", difficulty,
            "[\"A lightweight copy of the actual DOM\", \"The actual HTML DOM\", \"A database\", \"A CSS framework\"]",
            "A lightweight copy of the actual DOM",
            "The Virtual DOM is a lightweight JavaScript representation of the actual DOM that React uses to optimize updates."));
        
        questions.add(createQuestion("React", "Technical", "What are props in React?", "MCQ", difficulty,
            "[\"Inputs passed to components\", \"Component state\", \"CSS styles\", \"HTML elements\"]",
            "Inputs passed to components",
            "Props (properties) are inputs passed to React components from parent components."));
        
        questions.add(createQuestion("React", "Technical", "What is the difference between controlled and uncontrolled components?", "MCQ", difficulty,
            "[\"Controlled components use state, uncontrolled use refs\", \"Uncontrolled use state, controlled use refs\", \"Both are the same\", \"None of the above\"]",
            "Controlled components use state, uncontrolled use refs",
            "Controlled components have their form data controlled by React state, while uncontrolled components maintain their own internal state."));
        
        questions.add(createQuestion("React", "Technical", "What is React Router?", "MCQ", difficulty,
            "[\"A routing library for React\", \"A database library\", \"A state management library\", \"A CSS framework\"]",
            "A routing library for React",
            "React Router is a standard routing library for React that enables dynamic routing in a web application."));
        
        questions.add(createQuestion("React", "Technical", "What is the purpose of key prop in React lists?", "MCQ", difficulty,
            "[\"To help React identify which items have changed\", \"To style list items\", \"To sort the list\", \"To add CSS classes\"]",
            "To help React identify which items have changed",
            "The key prop helps React identify which items have changed, been added, or been removed, which improves performance."));
        
        return questions;
    }

    private List<InterviewQuestion> generateGitQuestions(String difficulty) {
        List<InterviewQuestion> questions = new ArrayList<>();
        
        questions.add(createQuestion("Git", "Technical", "What is Git?", "MCQ", difficulty,
            "[\"A distributed version control system\", \"A programming language\", \"A database\", \"A text editor\"]",
            "A distributed version control system",
            "Git is a distributed version control system that tracks changes in source code during software development."));
        
        questions.add(createQuestion("Git", "Technical", "What is the git clone command used for?", "MCQ", difficulty,
            "[\"To copy a remote repository\", \"To create a new file\", \"To delete a repository\", \"To merge branches\"]",
            "To copy a remote repository",
            "git clone is used to copy an existing Git repository from a remote server to your local machine."));
        
        questions.add(createQuestion("Git", "Technical", "What is the git add command used for?", "MCQ", difficulty,
            "[\"To stage files for commit\", \"To create a new branch\", \"To delete files\", \"To push changes\"]",
            "To stage files for commit",
            "git add stages files to be included in the next commit."));
        
        questions.add(createQuestion("Git", "Technical", "What is the git commit command used for?", "MCQ", difficulty,
            "[\"To save changes to the repository\", \"To create a new branch\", \"To delete files\", \"To pull changes\"]",
            "To save changes to the repository",
            "git commit saves the staged changes to the repository with a descriptive message."));
        
        questions.add(createQuestion("Git", "Technical", "What is the git push command used for?", "MCQ", difficulty,
            "[\"To upload local changes to remote repository\", \"To download changes from remote\", \"To create a branch\", \"To merge branches\"]",
            "To upload local changes to remote repository",
            "git push uploads local repository commits to a remote repository."));
        
        questions.add(createQuestion("Git", "Technical", "What is a Git branch?", "MCQ", difficulty,
            "[\"A parallel version of the repository\", \"A file in Git\", \"A remote repository\", \"A commit message\"]",
            "A parallel version of the repository",
            "A Git branch is a parallel version of the repository that allows you to work on different features independently."));
        
        questions.add(createQuestion("Git", "Technical", "What is the git merge command used for?", "MCQ", difficulty,
            "[\"To combine branches\", \"To create a new branch\", \"To delete a branch\", \"To push changes\"]",
            "To combine branches",
            "git merge combines changes from one branch into another branch."));
        
        questions.add(createQuestion("Git", "Technical", "What is the git pull command used for?", "MCQ", difficulty,
            "[\"To download changes from remote repository\", \"To upload changes to remote\", \"To create a branch\", \"To merge branches\"]",
            "To download changes from remote repository",
            "git pull fetches changes from a remote repository and merges them into the current branch."));
        
        questions.add(createQuestion("Git", "Technical", "What is .gitignore file used for?", "MCQ", difficulty,
            "[\"To specify files to ignore\", \"To store passwords\", \"To configure Git\", \"To create branches\"]",
            "To specify files to ignore",
            ".gitignore specifies intentionally untracked files that Git should ignore."));
        
        questions.add(createQuestion("Git", "Technical", "What is the difference between git merge and git rebase?", "MCQ", difficulty,
            "[\"Merge preserves history, rebase rewrites it\", \"Rebase preserves history, merge rewrites it\", \"Both are the same\", \"None of the above\"]",
            "Merge preserves history, rebase rewrites it",
            "git merge creates a new commit preserving history, while git rebase rewrites history by moving or combining commits."));
        
        return questions;
    }

    private List<InterviewQuestion> generateKubernetesQuestions(String difficulty) {
        List<InterviewQuestion> questions = new ArrayList<>();
        
        questions.add(createQuestion("Kubernetes", "Technical", "What is Kubernetes?", "MCQ", difficulty,
            "[\"A container orchestration platform\", \"A container runtime\", \"A virtual machine\", \"A programming language\"]",
            "A container orchestration platform",
            "Kubernetes is an open-source container orchestration platform for automating deployment, scaling, and management of containerized applications."));
        
        questions.add(createQuestion("Kubernetes", "Technical", "What is a Pod in Kubernetes?", "MCQ", difficulty,
            "[\"The smallest deployable unit in Kubernetes\", \"A container image\", \"A virtual machine\", \"A storage volume\"]",
            "The smallest deployable unit in Kubernetes",
            "A Pod is the smallest deployable unit in Kubernetes, representing a single instance of a running process."));
        
        questions.add(createQuestion("Kubernetes", "Technical", "What is a Kubernetes Service?", "MCQ", difficulty,
            "[\"An abstraction to expose Pods\", \"A container image\", \"A virtual machine\", \"A storage volume\"]",
            "An abstraction to expose Pods",
            "A Kubernetes Service is an abstraction that defines a logical set of Pods and a policy to access them."));
        
        questions.add(createQuestion("Kubernetes", "Technical", "What is a Deployment in Kubernetes?", "MCQ", difficulty,
            "[\"Manages Pod replicas and updates\", \"A container image\", \"A virtual machine\", \"A storage volume\"]",
            "Manages Pod replicas and updates",
            "A Deployment manages replicated Pods and provides declarative updates to Pods and ReplicaSets."));
        
        questions.add(createQuestion("Kubernetes", "Technical", "What is a Kubernetes Namespace?", "MCQ", difficulty,
            "[\"A way to divide cluster resources\", \"A container image\", \"A virtual machine\", \"A storage volume\"]",
            "A way to divide cluster resources",
            "Namespaces provide a mechanism for isolating groups of resources within a single cluster."));
        
        questions.add(createQuestion("Kubernetes", "Technical", "What is a ConfigMap in Kubernetes?", "MCQ", difficulty,
            "[\"A way to store configuration data\", \"A container image\", \"A virtual machine\", \"A storage volume\"]",
            "A way to store configuration data",
            "ConfigMaps are used to store non-confidential data in key-value pairs."));
        
        questions.add(createQuestion("Kubernetes", "Technical", "What is a Secret in Kubernetes?", "MCQ", difficulty,
            "[\"A way to store sensitive data\", \"A container image\", \"A virtual machine\", \"A storage volume\"]",
            "A way to store sensitive data",
            "Secrets are used to store sensitive information like passwords, OAuth tokens, and SSH keys."));
        
        questions.add(createQuestion("Kubernetes", "Technical", "What is a Kubernetes Node?", "MCQ", difficulty,
            "[\"A worker machine in Kubernetes\", \"A container image\", \"A virtual machine\", \"A storage volume\"]",
            "A worker machine in Kubernetes",
            "A Node is a worker machine in Kubernetes that runs containerized applications."));
        
        questions.add(createQuestion("Kubernetes", "Technical", "What is the difference between Docker and Kubernetes?", "MCQ", difficulty,
            "[\"Docker creates containers, Kubernetes orchestrates them\", \"Kubernetes creates containers, Docker orchestrates them\", \"Both are the same\", \"None of the above\"]",
            "Docker creates containers, Kubernetes orchestrates them",
            "Docker is used to create and run containers, while Kubernetes is used to orchestrate and manage containers at scale."));
        
        questions.add(createQuestion("Kubernetes", "Technical", "What is kubectl?", "MCQ", difficulty,
            "[\"Command-line tool for Kubernetes\", \"A container runtime\", \"A virtual machine\", \"A storage volume\"]",
            "Command-line tool for Kubernetes",
            "kubectl is the command-line tool for controlling Kubernetes clusters."));
        
        return questions;
    }

    private List<InterviewQuestion> generateAzureQuestions(String difficulty) {
        List<InterviewQuestion> questions = new ArrayList<>();
        
        questions.add(createQuestion("Azure", "Technical", "What is Microsoft Azure?", "MCQ", difficulty,
            "[\"A cloud computing platform by Microsoft\", \"A database service\", \"A programming language\", \"A container runtime\"]",
            "A cloud computing platform by Microsoft",
            "Microsoft Azure is a cloud computing platform with services including analytics, storage, and networking."));
        
        questions.add(createQuestion("Azure", "Technical", "What is Azure Virtual Machine?", "MCQ", difficulty,
            "[\"A compute service for virtual machines\", \"A storage service\", \"A database service\", \"A networking service\"]",
            "A compute service for virtual machines",
            "Azure Virtual Machine is a compute service that provides on-demand and scalable computing resources."));
        
        questions.add(createQuestion("Azure", "Technical", "What is Azure Blob Storage?", "MCQ", difficulty,
            "[\"Object storage service\", \"A database service\", \"A compute service\", \"A networking service\"]",
            "Object storage service",
            "Azure Blob Storage is Microsoft's object storage solution for the cloud, optimized for storing massive amounts of unstructured data."));
        
        questions.add(createQuestion("Azure", "Technical", "What is Azure SQL Database?", "MCQ", difficulty,
            "[\"A managed relational database service\", \"A storage service\", \"A compute service\", \"A networking service\"]",
            "A managed relational database service",
            "Azure SQL Database is a fully managed relational database service based on SQL Server."));
        
        questions.add(createQuestion("Azure", "Technical", "What is Azure Functions?", "MCQ", difficulty,
            "[\"Serverless compute service\", \"A storage service\", \"A database service\", \"A networking service\"]",
            "Serverless compute service",
            "Azure Functions is a serverless compute service that enables you to run event-triggered code without managing infrastructure."));
        
        questions.add(createQuestion("Azure", "Technical", "What is Azure App Service?", "MCQ", difficulty,
            "[\"A platform for hosting web applications\", \"A storage service\", \"A database service\", \"A networking service\"]",
            "A platform for hosting web applications",
            "Azure App Service is a fully managed platform for building, deploying, and scaling web apps."));
        
        questions.add(createQuestion("Azure", "Technical", "What is Azure DevOps?", "MCQ", difficulty,
            "[\"A set of DevOps services\", \"A storage service\", \"A compute service\", \"A networking service\"]",
            "A set of DevOps services",
            "Azure DevOps provides services for development teams to plan, collaborate, and deliver software."));
        
        questions.add(createQuestion("Azure", "Technical", "What is Azure Active Directory?", "MCQ", difficulty,
            "[\"Identity and access management service\", \"A storage service\", \"A compute service\", \"A networking service\"]",
            "Identity and access management service",
            "Azure Active Directory is Microsoft's cloud-based identity and access management service."));
        
        questions.add(createQuestion("Azure", "Technical", "What is Azure Resource Manager?", "MCQ", difficulty,
            "[\"Deployment and management service\", \"A storage service\", \"A compute service\", \"A networking service\"]",
            "Deployment and management service",
            "Azure Resource Manager is the deployment and management service for Azure."));
        
        questions.add(createQuestion("Azure", "Technical", "What is the difference between Azure and AWS?", "MCQ", difficulty,
            "[\"Azure is Microsoft's cloud, AWS is Amazon's cloud\", \"Azure is Amazon's cloud, AWS is Microsoft's cloud\", \"Both are the same\", \"None of the above\"]",
            "Azure is Microsoft's cloud, AWS is Amazon's cloud",
            "Azure is Microsoft's cloud computing platform, while AWS is Amazon's cloud computing platform."));
        
        return questions;
    }

    private List<InterviewQuestion> generateHibernateQuestions(String difficulty) {
        List<InterviewQuestion> questions = new ArrayList<>();
        
        questions.add(createQuestion("Hibernate", "Technical", "What is Hibernate?", "MCQ", difficulty,
            "[\"An ORM framework for Java\", \"A database\", \"A web framework\", \"A build tool\"]",
            "An ORM framework for Java",
            "Hibernate is an Object-Relational Mapping (ORM) framework for Java that provides a framework for mapping an object-oriented domain model to a relational database."));
        
        questions.add(createQuestion("Hibernate", "Technical", "What is ORM?", "MCQ", difficulty,
            "[\"Object-Relational Mapping technique\", \"A database\", \"A web framework\", \"A build tool\"]",
            "Object-Relational Mapping technique",
            "ORM is a technique for converting data between incompatible type systems using object-oriented programming languages."));
        
        questions.add(createQuestion("Hibernate", "Technical", "What is a Session in Hibernate?", "MCQ", difficulty,
            "[\"A lightweight object for database operations\", \"A database connection\", \"A transaction\", \"A query\"]",
            "A lightweight object for database operations",
            "A Session in Hibernate is a lightweight object used to perform CRUD operations on database entities."));
        
        questions.add(createQuestion("Hibernate", "Technical", "What is HQL in Hibernate?", "MCQ", difficulty,
            "[\"Hibernate Query Language\", \"A database\", \"A web framework\", \"A build tool\"]",
            "Hibernate Query Language",
            "HQL (Hibernate Query Language) is an object-oriented query language similar to SQL but works with Hibernate objects instead of database tables."));
        
        questions.add(createQuestion("Hibernate", "Technical", "What is lazy loading in Hibernate?", "MCQ", difficulty,
            "[\"Loading data only when needed\", \"Loading all data at once\", \"A caching mechanism\", \"A transaction isolation level\"]",
            "Loading data only when needed",
            "Lazy loading is a technique where data is loaded only when it is actually needed, improving performance."));
        
        questions.add(createQuestion("Hibernate", "Technical", "What is the difference between get() and load() in Hibernate?", "MCQ", difficulty,
            "[\"get() returns null if not found, load() throws exception\", \"load() returns null if not found, get() throws exception\", \"Both are the same\", \"None of the above\"]",
            "get() returns null if not found, load() throws exception",
            "get() returns null if the object is not found, while load() throws an ObjectNotFoundException."));
        
        questions.add(createQuestion("Hibernate", "Technical", "What is a Transaction in Hibernate?", "MCQ", difficulty,
            "[\"A sequence of operations treated as a single unit\", \"A database connection\", \"A query\", \"A cache\"]",
            "A sequence of operations treated as a single unit",
            "A Transaction in Hibernate is a sequence of operations that are treated as a single unit of work."));
        
        questions.add(createQuestion("Hibernate", "Technical", "What is caching in Hibernate?", "MCQ", difficulty,
            "[\"Storing frequently accessed data in memory\", \"Loading data from database\", \"A transaction mechanism\", \"A query optimization\"]",
            "Storing frequently accessed data in memory",
            "Caching in Hibernate stores frequently accessed data in memory to reduce database access and improve performance."));
        
        questions.add(createQuestion("Hibernate", "Technical", "What is the difference between save() and persist() in Hibernate?", "MCQ", difficulty,
            "[\"save() returns identifier, persist() doesn't\", \"persist() returns identifier, save() doesn't\", \"Both are the same\", \"None of the above\"]",
            "save() returns identifier, persist() doesn't",
            "save() returns the generated identifier, while persist() doesn't return anything and is JPA compliant."));
        
        questions.add(createQuestion("Hibernate", "Technical", "What is @Entity annotation used for?", "MCQ", difficulty,
            "[\"To mark a class as a persistent entity\", \"To mark a class as a service\", \"To mark a class as a controller\", \"To mark a class as a component\"]",
            "To mark a class as a persistent entity",
            "@Entity annotation marks a class as a persistent entity that will be mapped to a database table."));
        
        return questions;
    }

    private List<InterviewQuestion> generateMicroservicesQuestions(String difficulty) {
        List<InterviewQuestion> questions = new ArrayList<>();
        
        questions.add(createQuestion("Microservices", "Technical", "What is microservices architecture?", "MCQ", difficulty,
            "[\"An architectural style that structures applications as small services\", \"A monolithic architecture\", \"A database design pattern\", \"A programming language\"]",
            "An architectural style that structures applications as small services",
            "Microservices architecture structures an application as a collection of small, loosely coupled services."));
        
        questions.add(createQuestion("Microservices", "Technical", "What is the main benefit of microservices?", "MCQ", difficulty,
            "[\"Independent deployment and scaling\", \"Easier to develop\", \"Better performance\", \"Less code\"]",
            "Independent deployment and scaling",
            "Microservices allow independent deployment and scaling of individual services, improving flexibility and resilience."));
        
        questions.add(createQuestion("Microservices", "Technical", "What is the difference between monolithic and microservices?", "MCQ", difficulty,
            "[\"Monolithic is single unit, microservices are independent services\", \"Microservices is single unit, monolithic are independent services\", \"Both are the same\", \"None of the above\"]",
            "Monolithic is single unit, microservices are independent services",
            "Monolithic architecture builds the application as a single unit, while microservices architecture breaks it into small, independent services."));
        
        questions.add(createQuestion("Microservices", "Technical", "What is API Gateway in microservices?", "MCQ", difficulty,
            "[\"A single entry point for all microservices\", \"A database\", \"A load balancer\", \"A message queue\"]",
            "A single entry point for all microservices",
            "API Gateway acts as a single entry point for all microservices, handling routing, composition, and protocol translation."));
        
        questions.add(createQuestion("Microservices", "Technical", "What is service discovery in microservices?", "MCQ", difficulty,
            "[\"A mechanism to find service instances\", \"A database\", \"A load balancer\", \"A message queue\"]",
            "A mechanism to find service instances",
            "Service discovery allows services to find and communicate with each other without hardcoding hostnames."));
        
        questions.add(createQuestion("Microservices", "Technical", "What is the circuit breaker pattern?", "MCQ", difficulty,
            "[\"A pattern to prevent cascading failures\", \"A database pattern\", \"A load balancing pattern\", \"A caching pattern\"]",
            "A pattern to prevent cascading failures",
            "Circuit breaker pattern prevents cascading failures by stopping requests to a failing service after a threshold is reached."));
        
        questions.add(createQuestion("Microservices", "Technical", "What is inter-service communication in microservices?", "MCQ", difficulty,
            "[\"Communication between different microservices\", \"Communication within a single service\", \"Database communication\", \"User communication\"]",
            "Communication between different microservices",
            "Inter-service communication allows microservices to exchange data and coordinate actions through APIs or message queues."));
        
        questions.add(createQuestion("Microservices", "Technical", "What is a container in microservices?", "MCQ", difficulty,
            "[\"A lightweight package for running microservices\", \"A virtual machine\", \"A database\", \"A server\"]",
            "A lightweight package for running microservices",
            "Containers provide a lightweight, portable way to package and run microservices with their dependencies."));
        
        questions.add(createQuestion("Microservices", "Technical", "What is eventual consistency in microservices?", "MCQ", difficulty,
            "[\"Data consistency achieved over time\", \"Immediate data consistency\", \"No data consistency\", \"Database consistency\"]",
            "Data consistency achieved over time",
            "Eventual consistency means that data will become consistent over time, but not necessarily immediately after an update."));
        
        questions.add(createQuestion("Microservices", "Technical", "What is the saga pattern in microservices?", "MCQ", difficulty,
            "[\"A pattern to manage distributed transactions\", \"A database pattern\", \"A load balancing pattern\", \"A caching pattern\"]",
            "A pattern to manage distributed transactions",
            "Saga pattern manages distributed transactions by breaking them into a sequence of local transactions with compensating actions."));
        
        return questions;
    }

    private List<InterviewQuestion> generateRESTAPIQuestions(String difficulty) {
        List<InterviewQuestion> questions = new ArrayList<>();
        
        questions.add(createQuestion("REST API", "Technical", "What does REST stand for?", "MCQ", difficulty,
            "[\"Representational State Transfer\", \"Remote Execution Service\", \"Resource Exchange Standard\", \"None of the above\"]",
            "Representational State Transfer",
            "REST stands for Representational State Transfer, an architectural style for designing networked applications."));
        
        questions.add(createQuestion("REST API", "Technical", "What are the common HTTP methods in REST?", "MCQ", difficulty,
            "[\"GET, POST, PUT, DELETE\", \"SELECT, INSERT, UPDATE, DELETE\", \"READ, WRITE, EXECUTE\", \"None of the above\"]",
            "GET, POST, PUT, DELETE",
            "Common HTTP methods in REST are GET (retrieve), POST (create), PUT (update), and DELETE (remove)."));
        
        questions.add(createQuestion("REST API", "Technical", "What is a RESTful API?", "MCQ", difficulty,
            "[\"An API that follows REST principles\", \"Any API that uses HTTP\", \"A database API\", \"A SOAP API\"]",
            "An API that follows REST principles",
            "A RESTful API is an API that follows REST architectural principles, using standard HTTP methods and stateless communication."));
        
        questions.add(createQuestion("REST API", "Technical", "What is the difference between PUT and PATCH?", "MCQ", difficulty,
            "[\"PUT replaces entire resource, PATCH updates partially\", \"PATCH replaces entire resource, PUT updates partially\", \"Both are the same\", \"None of the above\"]",
            "PUT replaces entire resource, PATCH updates partially",
            "PUT replaces the entire resource with the provided data, while PATCH updates only the specified fields."));
        
        questions.add(createQuestion("REST API", "Technical", "What is statelessness in REST?", "MCQ", difficulty,
            "[\"Each request contains all information needed\", \"Server maintains session state\", \"Client maintains session state\", \"None of the above\"]",
            "Each request contains all information needed",
            "Statelessness means each request from client to server must contain all information needed to understand the request."));
        
        questions.add(createQuestion("REST API", "Technical", "What is an HTTP status code 404?", "MCQ", difficulty,
            "[\"Not Found\", \"Bad Request\", \"Unauthorized\", \"Internal Server Error\"]",
            "Not Found",
            "HTTP 404 Not Found indicates that the server cannot find the requested resource."));
        
        questions.add(createQuestion("REST API", "Technical", "What is an HTTP status code 200?", "MCQ", difficulty,
            "[\"OK\", \"Bad Request\", \"Unauthorized\", \"Internal Server Error\"]",
            "OK",
            "HTTP 200 OK indicates that the request was successful."));
        
        questions.add(createQuestion("REST API", "Technical", "What is JSON in REST APIs?", "MCQ", difficulty,
            "[\"A data format for API responses\", \"A programming language\", \"A database\", \"A server\"]",
            "A data format for API responses",
            "JSON (JavaScript Object Notation) is a lightweight data format commonly used for API requests and responses."));
        
        questions.add(createQuestion("REST API", "Technical", "What is idempotency in REST APIs?", "MCQ", difficulty,
            "[\"Multiple identical requests have the same effect as one\", \"Requests are cached\", \"Requests are encrypted\", \"None of the above\"]",
            "Multiple identical requests have the same effect as one",
            "Idempotency means that making multiple identical requests has the same effect as making a single request."));
        
        questions.add(createQuestion("REST API", "Technical", "What is the difference between REST and SOAP?", "MCQ", difficulty,
            "[\"REST uses HTTP, SOAP uses XML protocol\", \"SOAP uses HTTP, REST uses XML protocol\", \"Both are the same\", \"None of the above\"]",
            "REST uses HTTP, SOAP uses XML protocol",
            "REST uses standard HTTP methods and is lightweight, while SOAP uses XML protocol and is more rigid but provides built-in error handling."));
        
        return questions;
    }

    private List<InterviewQuestion> generateOOPQuestions(String difficulty) {
        List<InterviewQuestion> questions = new ArrayList<>();
        
        questions.add(createQuestion("OOP", "Technical", "What is Object-Oriented Programming?", "MCQ", difficulty,
            "[\"A programming paradigm based on objects\", \"A programming language\", \"A database\", \"A framework\"]",
            "A programming paradigm based on objects",
            "OOP is a programming paradigm based on the concept of objects, which contain data and methods."));
        
        questions.add(createQuestion("OOP", "Technical", "What is encapsulation in OOP?", "MCQ", difficulty,
            "[\"Bundling data and methods together\", \"Creating multiple objects\", \"Inheriting from parent class\", \"Polymorphism\"]",
            "Bundling data and methods together",
            "Encapsulation is the bundling of data and methods that operate on the data within a single unit (class)."));
        
        questions.add(createQuestion("OOP", "Technical", "What is inheritance in OOP?", "MCQ", difficulty,
            "[\"A class deriving properties from another class\", \"Creating multiple objects\", \"Bundling data and methods\", \"Polymorphism\"]",
            "A class deriving properties from another class",
            "Inheritance is a mechanism where a new class derives properties and characteristics from an existing class."));
        
        questions.add(createQuestion("OOP", "Technical", "What is polymorphism in OOP?", "MCQ", difficulty,
            "[\"Objects taking many forms\", \"Creating multiple objects\", \"Bundling data and methods\", \"Inheritance\"]",
            "Objects taking many forms",
            "Polymorphism is the ability of objects to take many forms, allowing methods to behave differently based on the object."));
        
        questions.add(createQuestion("OOP", "Technical", "What is abstraction in OOP?", "MCQ", difficulty,
            "[\"Hiding implementation details\", \"Creating multiple objects\", \"Inheriting from parent class\", \"Polymorphism\"]",
            "Hiding implementation details",
            "Abstraction is the concept of hiding complex implementation details and showing only the necessary features of an object."));
        
        questions.add(createQuestion("OOP", "Technical", "What is a class in OOP?", "MCQ", difficulty,
            "[\"A blueprint for creating objects\", \"An instance of an object\", \"A method\", \"A variable\"]",
            "A blueprint for creating objects",
            "A class is a blueprint or template that defines the properties and behaviors of objects."));
        
        questions.add(createQuestion("OOP", "Technical", "What is an object in OOP?", "MCQ", difficulty,
            "[\"An instance of a class\", \"A blueprint for creating classes\", \"A method\", \"A variable\"]",
            "An instance of a class",
            "An object is an instance of a class with actual values for the properties defined in the class."));
        
        questions.add(createQuestion("OOP", "Technical", "What is method overloading in OOP?", "MCQ", difficulty,
            "[\"Multiple methods with same name but different parameters\", \"Multiple methods with same name and parameters\", \"Inheriting methods\", \"None of the above\"]",
            "Multiple methods with same name but different parameters",
            "Method overloading allows multiple methods with the same name but different parameters in the same class."));
        
        questions.add(createQuestion("OOP", "Technical", "What is method overriding in OOP?", "MCQ", difficulty,
            "[\"Subclass providing specific implementation of parent method\", \"Multiple methods with same name in same class\", \"Creating new methods\", \"None of the above\"]",
            "Subclass providing specific implementation of parent method",
            "Method overriding allows a subclass to provide a specific implementation of a method that is already defined in its superclass."));
        
        questions.add(createQuestion("OOP", "Technical", "What is a constructor in OOP?", "MCQ", difficulty,
            "[\"A special method to initialize objects\", \"A regular method\", \"A variable\", \"A class\"]",
            "A special method to initialize objects",
            "A constructor is a special method that is automatically called when an object is created to initialize its properties."));
        
        return questions;
    }

    private List<InterviewQuestion> generateSystemDesignQuestions(String difficulty) {
        List<InterviewQuestion> questions = new ArrayList<>();
        
        questions.add(createQuestion("System Design", "Technical", "What is system design?", "MCQ", difficulty,
            "[\"The process of defining architecture of systems\", \"Writing code\", \"Testing software\", \"Deploying applications\"]",
            "The process of defining architecture of systems",
            "System design is the process of defining the architecture, components, modules, interfaces, and data for a system."));
        
        questions.add(createQuestion("System Design", "Technical", "What is scalability in system design?", "MCQ", difficulty,
            "[\"Ability to handle growing workload\", \"System security\", \"System reliability\", \"System maintainability\"]",
            "Ability to handle growing workload",
            "Scalability is the ability of a system to handle growing amounts of work by adding resources."));
        
        questions.add(createQuestion("System Design", "Technical", "What is the difference between vertical and horizontal scaling?", "MCQ", difficulty,
            "[\"Vertical adds more power, horizontal adds more machines\", \"Horizontal adds more power, vertical adds more machines\", \"Both are the same\", \"None of the above\"]",
            "Vertical adds more power, horizontal adds more machines",
            "Vertical scaling adds more power to an existing machine, while horizontal scaling adds more machines to distribute the load."));
        
        questions.add(createQuestion("System Design", "Technical", "What is load balancing?", "MCQ", difficulty,
            "[\"Distributing incoming traffic across multiple servers\", \"Storing data\", \"Caching data\", \"Encrypting data\"]",
            "Distributing incoming traffic across multiple servers",
            "Load balancing distributes incoming network traffic across multiple servers to ensure no single server bears too much demand."));
        
        questions.add(createQuestion("System Design", "Technical", "What is a database index?", "MCQ", difficulty,
            "[\"A data structure to improve query performance\", \"A backup of data\", \"A security feature\", \"A data type\"]",
            "A data structure to improve query performance",
            "A database index is a data structure that improves the speed of data retrieval operations on a database table."));
        
        questions.add(createQuestion("System Design", "Technical", "What is caching in system design?", "MCQ", difficulty,
            "[\"Storing frequently accessed data in memory\", \"Storing data permanently\", \"Encrypting data\", \"Compressing data\"]",
            "Storing frequently accessed data in memory",
            "Caching stores frequently accessed data in memory to reduce database access and improve response times."));
        
        questions.add(createQuestion("System Design", "Technical", "What is CAP theorem in distributed systems?", "MCQ", difficulty,
            "[\"Consistency, Availability, Partition tolerance - pick two\", \"Cache, Application, Protocol\", \"Centralized, Available, Partitioned\", \"None of the above\"]",
            "Consistency, Availability, Partition tolerance - pick two",
            "CAP theorem states that a distributed system can only provide two of three guarantees: Consistency, Availability, and Partition tolerance."));
        
        questions.add(createQuestion("System Design", "Technical", "What is a microservices architecture?", "MCQ", difficulty,
            "[\"Breaking application into small independent services\", \"Building as single monolithic application\", \"Using only one database\", \"None of the above\"]",
            "Breaking application into small independent services",
            "Microservices architecture structures an application as a collection of small, loosely coupled services."));
        
        questions.add(createQuestion("System Design", "Technical", "What is database sharding?", "MCQ", difficulty,
            "[\"Splitting database across multiple machines\", \"Creating database backups\", \"Encrypting database\", \"Compressing database\"]",
            "Splitting database across multiple machines",
            "Database sharding is the process of splitting a large database into smaller, faster, more easily managed parts called data shards."));
        
        questions.add(createQuestion("System Design", "Technical", "What is a message queue in system design?", "MCQ", difficulty,
            "[\"A component for asynchronous communication\", \"A database\", \"A cache\", \"A load balancer\"]",
            "A component for asynchronous communication",
            "A message queue is a component that enables asynchronous communication between different services or components."));
        
        return questions;
    }

    private List<InterviewQuestion> generateOSQuestions(String difficulty) {
        List<InterviewQuestion> questions = new ArrayList<>();
        
        questions.add(createQuestion("Operating Systems", "Technical", "What is an operating system?", "MCQ", difficulty,
            "[\"System software that manages computer hardware\", \"An application software\", \"A programming language\", \"A database\"]",
            "System software that manages computer hardware",
            "An operating system is system software that manages computer hardware and software resources and provides common services for computer programs."));
        
        questions.add(createQuestion("Operating Systems", "Technical", "What is a process in OS?", "MCQ", difficulty,
            "[\"A program in execution\", \"A program file on disk\", \"A hardware component\", \"A user interface\"]",
            "A program in execution",
            "A process is an instance of a program that is being executed by the computer system."));
        
        questions.add(createQuestion("Operating Systems", "Technical", "What is a thread in OS?", "MCQ", difficulty,
            "[\"A lightweight subprocess within a process\", \"A separate process\", \"A hardware component\", \"A user interface\"]",
            "A lightweight subprocess within a process",
            "A thread is the smallest unit of processing that can be scheduled by an operating system, often a component of a process."));
        
        questions.add(createQuestion("Operating Systems", "Technical", "What is the difference between process and thread?", "MCQ", difficulty,
            "[\"Process is independent, thread shares resources\", \"Thread is independent, process shares resources\", \"Both are the same\", \"None of the above\"]",
            "Process is independent, thread shares resources",
            "A process is an independent program with its own memory space, while a thread is a lightweight subprocess that shares resources with other threads in the same process."));
        
        questions.add(createQuestion("Operating Systems", "Technical", "What is a deadlock in OS?", "MCQ", difficulty,
            "[\"A situation where processes are waiting indefinitely\", \"A system crash\", \"A memory leak\", \"A security breach\"]",
            "A situation where processes are waiting indefinitely",
            "Deadlock is a situation where a set of processes are blocked because each process is holding a resource and waiting for another resource acquired by another process."));
        
        questions.add(createQuestion("Operating Systems", "Technical", "What is context switching in OS?", "MCQ", difficulty,
            "[\"Saving state of one process and loading another\", \"Switching between users\", \"Switching between applications\", \"None of the above\"]",
            "Saving state of one process and loading another",
            "Context switching is the process of saving the state of a currently running process and restoring the state of another process to resume its execution."));
        
        questions.add(createQuestion("Operating Systems", "Technical", "What is virtual memory in OS?", "MCQ", difficulty,
            "[\"A memory management technique using disk as extension of RAM\", \"Physical RAM only\", \"A type of cache\", \"A security feature\"]",
            "A memory management technique using disk as extension of RAM",
            "Virtual memory is a memory management technique that provides an idealized abstraction of the storage resources that are actually available on a given machine."));
        
        questions.add(createQuestion("Operating Systems", "Technical", "What is paging in OS?", "MCQ", difficulty,
            "[\"A memory management scheme\", \"A disk scheduling algorithm\", \"A file system\", \"A security feature\"]",
            "A memory management scheme",
            "Paging is a memory management scheme that eliminates the need for contiguous allocation of physical memory by allowing the physical address space to be non-contiguous."));
        
        questions.add(createQuestion("Operating Systems", "Technical", "What is a file system in OS?", "MCQ", difficulty,
            "[\"A method for storing and organizing files\", \"A hardware component\", \"A programming language\", \"A database\"]",
            "A method for storing and organizing files",
            "A file system is a method and data structure that an operating system uses to keep track of files on a disk."));
        
        questions.add(createQuestion("Operating Systems", "Technical", "What is the difference between kernel and shell?", "MCQ", difficulty,
            "[\"Kernel is core of OS, shell is user interface\", \"Shell is core of OS, kernel is user interface\", \"Both are the same\", \"None of the above\"]",
            "Kernel is core of OS, shell is user interface",
            "The kernel is the core component of the operating system that manages system resources, while the shell is a program that provides a user interface for interacting with the kernel."));
        
        return questions;
    }

    private List<InterviewQuestion> generateNetworkQuestions(String difficulty) {
        List<InterviewQuestion> questions = new ArrayList<>();
        
        questions.add(createQuestion("Computer Networks", "Technical", "What is a computer network?", "MCQ", difficulty,
            "[\"A collection of interconnected computers\", \"A single computer\", \"A programming language\", \"A database\"]",
            "A collection of interconnected computers",
            "A computer network is a set of computers connected together for the purpose of sharing resources."));
        
        questions.add(createQuestion("Computer Networks", "Technical", "What is an IP address?", "MCQ", difficulty,
            "[\"A unique identifier for a device on a network\", \"A user name\", \"A password\", \"A domain name\"]",
            "A unique identifier for a device on a network",
            "An IP address is a unique numerical label assigned to each device connected to a computer network."));
        
        questions.add(createQuestion("Computer Networks", "Technical", "What is the difference between TCP and UDP?", "MCQ", difficulty,
            "[\"TCP is connection-oriented, UDP is connectionless\", \"UDP is connection-oriented, TCP is connectionless\", \"Both are the same\", \"None of the above\"]",
            "TCP is connection-oriented, UDP is connectionless",
            "TCP is a connection-oriented protocol that guarantees reliable delivery, while UDP is connectionless and faster but doesn't guarantee delivery."));
        
        questions.add(createQuestion("Computer Networks", "Technical", "What is HTTP?", "MCQ", difficulty,
            "[\"Hypertext Transfer Protocol for web communication\", \"A programming language\", \"A database\", \"A file format\"]",
            "Hypertext Transfer Protocol for web communication",
            "HTTP is the foundation of data communication for the World Wide Web, defining how messages are formatted and transmitted."));
        
        questions.add(createQuestion("Computer Networks", "Technical", "What is HTTPS?", "MCQ", difficulty,
            "[\"HTTP over SSL/TLS for secure communication\", \"A different protocol from HTTP\", \"A programming language\", \"A database\"]",
            "HTTP over SSL/TLS for secure communication",
            "HTTPS is HTTP over SSL/TLS, providing encrypted and secure communication over the network."));
        
        questions.add(createQuestion("Computer Networks", "Technical", "What is a router in networking?", "MCQ", difficulty,
            "[\"A device that forwards data packets between networks\", \"A device that stores data\", \"A device that displays data\", \"A device that encrypts data\"]",
            "A device that forwards data packets between networks",
            "A router is a networking device that forwards data packets between computer networks."));
        
        questions.add(createQuestion("Computer Networks", "Technical", "What is a DNS server?", "MCQ", difficulty,
            "[\"A server that translates domain names to IP addresses\", \"A server that stores files\", \"A server that runs applications\", \"A server that manages users\"]",
            "A server that translates domain names to IP addresses",
            "DNS (Domain Name System) translates human-readable domain names to machine-readable IP addresses."));
        
        questions.add(createQuestion("Computer Networks", "Technical", "What is a firewall in networking?", "MCQ", difficulty,
            "[\"A security system that monitors network traffic\", \"A device that stores data\", \"A device that displays data\", \"A device that encrypts data\"]",
            "A security system that monitors network traffic",
            "A firewall is a network security system that monitors and controls incoming and outgoing network traffic based on predetermined security rules."));
        
        questions.add(createQuestion("Computer Networks", "Technical", "What is the OSI model?", "MCQ", difficulty,
            "[\"A conceptual framework for network communication\", \"A programming language\", \"A database\", \"A file system\"]",
            "A conceptual framework for network communication",
            "The OSI (Open Systems Interconnection) model is a conceptual framework that standardizes the functions of a telecommunication or computing system."));
        
        questions.add(createQuestion("Computer Networks", "Technical", "What is a MAC address?", "MCQ", difficulty,
            "[\"A unique identifier assigned to network interfaces\", \"An IP address\", \"A domain name\", \"A user name\"]",
            "A unique identifier assigned to network interfaces",
            "A MAC (Media Access Control) address is a unique identifier assigned to a network interface controller for communications at the data link layer."));
        
        return questions;
    }

    private InterviewQuestion createQuestion(String skillTopic, String category, String questionText, String questionType, String difficultyLevel, String options, String correctAnswer, String explanation) {
        InterviewQuestion question = new InterviewQuestion();
        question.setSkillTopic(skillTopic);
        question.setCategory(category);
        question.setQuestionText(questionText);
        question.setQuestionType(questionType);
        question.setDifficultyLevel(difficultyLevel);
        question.setOptions(options);
        question.setCorrectAnswer(correctAnswer);
        question.setExplanation(explanation);
        return question;
    }

    @Transactional
    public TestResultDTO submitTest(Long userId, TestSubmissionDTO submission) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        ResumeAnalysis analysis = null;
        if (submission.getAnalysisId() != null) {
            analysis = analysisRepository.findById(submission.getAnalysisId())
                    .orElse(null);
        }

        int totalQuestions = submission.getAnswers().size();
        int correctAnswers = 0;

        // Calculate score
        for (Map.Entry<Long, String> entry : submission.getAnswers().entrySet()) {
            InterviewQuestion question = questionRepository.findById(entry.getKey())
                    .orElse(null);
            if (question != null && question.getCorrectAnswer().equalsIgnoreCase(entry.getValue())) {
                correctAnswers++;
            }
        }

        BigDecimal score = totalQuestions > 0 
                ? BigDecimal.valueOf((double) correctAnswers / totalQuestions * 100)
                        .setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // Save test result
        TestResult testResult = new TestResult();
        testResult.setUser(user);
        testResult.setAnalysis(analysis);
        testResult.setSkillTopic(submission.getSkillTopic());
        testResult.setTotalQuestions(totalQuestions);
        testResult.setCorrectAnswers(correctAnswers);
        testResult.setScore(score);
        testResult.setDifficultyLevel("Medium"); // Default difficulty
        testResult = testResultRepository.save(testResult);

        // Build response
        TestResultDTO dto = new TestResultDTO();
        dto.setTestId(testResult.getId());
        dto.setSkillTopic(testResult.getSkillTopic());
        dto.setTotalQuestions(testResult.getTotalQuestions());
        dto.setCorrectAnswers(testResult.getCorrectAnswers());
        dto.setScore(testResult.getScore());
        dto.setDifficultyLevel(testResult.getDifficultyLevel());
        dto.setTestDate(testResult.getTestDate());

        return dto;
    }

    public List<TestResultDTO> getTestHistory(Long userId) {
        List<TestResult> results = testResultRepository.findByUserIdOrderByTestDateDesc(userId);
        List<TestResultDTO> dtos = new ArrayList<>();

        for (TestResult result : results) {
            TestResultDTO dto = new TestResultDTO();
            dto.setTestId(result.getId());
            dto.setSkillTopic(result.getSkillTopic());
            dto.setTotalQuestions(result.getTotalQuestions());
            dto.setCorrectAnswers(result.getCorrectAnswers());
            dto.setScore(result.getScore());
            dto.setDifficultyLevel(result.getDifficultyLevel());
            dto.setTestDate(result.getTestDate());
            dtos.add(dto);
        }

        return dtos;
    }
}
