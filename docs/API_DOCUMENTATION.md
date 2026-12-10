# API Documentation

## Base URL
```
http://localhost:8080
```

## Authentication
All protected endpoints require a JWT token in the Authorization header:
```
Authorization: Bearer <token>
```

## Endpoints

### Authentication

#### POST /api/auth/register
Register a new user.

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1-555-0100"
}
```

**Response:**
```json
{
  "token": "jwt-token-here",
  "type": "Bearer",
  "userId": 1,
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe"
}
```

#### POST /api/auth/login
Login with email and password.

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "password123"
}
```

**Response:** Same as register

### User Management

#### GET /api/users/profile
Get current user profile.

**Headers:** `Authorization: Bearer <token>`

**Response:**
```json
{
  "userId": 1,
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1-555-0100",
  "bio": "Software developer",
  "linkedinUrl": "https://linkedin.com/in/user",
  "githubUrl": "https://github.com/user",
  "portfolioUrl": "https://user.dev",
  "location": "San Francisco, CA",
  "industry": "Technology",
  "yearsOfExperience": 5
}
```

#### PUT /api/users/profile
Update user profile.

**Headers:** `Authorization: Bearer <token>`

**Request Body:** Same as GET response

**Response:** Updated profile object

### Resume Management

#### POST /api/resumes/upload
Upload a resume file.

**Headers:** `Authorization: Bearer <token>`

**Request:** `multipart/form-data` with file field

**Response:**
```json
{
  "resumeId": 1,
  "fileName": "resume.pdf",
  "extractedText": "Full resume text...",
  "skills": ["Java", "Python", "React"],
  "education": [...],
  "experience": [...],
  "projects": [...],
  "certifications": [...],
  "createdAt": "2024-01-01T00:00:00"
}
```

### Analysis

#### POST /api/analysis/analyze
Analyze resume against job description.

**Headers:** `Authorization: Bearer <token>`

**Request Body:**
```json
{
  "resumeId": 1,
  "jobTitle": "Software Engineer",
  "companyName": "Acme Corp",
  "description": "Full job description...",
  "requiredSkills": "Java, Spring, React, SQL",
  "requiredExperience": 3,
  "salaryRange": "$100k-$150k",
  "location": "San Francisco, CA",
  "jobType": "Full-time"
}
```

**Response:**
```json
{
  "analysisId": 1,
  "matchPercentage": 75.5,
  "selectionProbability": 68.2,
  "competencyLevel": "Intermediate",
  "matchingSkills": ["Java", "React"],
  "missingSkills": [
    {
      "skillName": "Spring",
      "importanceLevel": "High",
      "skillCategory": "Technical"
    }
  ],
  "analysisDate": "2024-01-01T00:00:00"
}
```

#### GET /api/analysis/dashboard/{analysisId}
Get dashboard data for an analysis.

**Headers:** `Authorization: Bearer <token>`

**Response:**
```json
{
  "analysisId": 1,
  "matchPercentage": 75.5,
  "selectionProbability": 68.2,
  "competencyLevel": "Intermediate",
  "matchingSkills": ["Java", "React"],
  "missingSkills": [...],
  "skillDistribution": {
    "Technical": 10,
    "Soft Skills": 2,
    "Tools": 5
  },
  "roadmapCompletionPercentage": 30,
  "averageTestScore": 75.0,
  "analysisDate": "2024-01-01T00:00:00",
  "jobTitle": "Software Engineer",
  "companyName": "Acme Corp"
}
```

### Roadmap

#### GET /api/roadmap/{analysisId}
Get learning roadmap for an analysis.

**Headers:** `Authorization: Bearer <token>`

**Response:**
```json
{
  "analysisId": 1,
  "roadmapItems": [
    {
      "id": 1,
      "skillName": "Spring",
      "learningOrder": 1,
      "status": "NOT_STARTED",
      "estimatedHours": 20,
      "difficultyLevel": "Medium",
      "learningResources": ["url1", "url2"],
      "completionPercentage": 0
    }
  ],
  "overallCompletionPercentage": 0
}
```

#### PUT /api/roadmap/item/{roadmapItemId}
Update roadmap item status.

**Headers:** `Authorization: Bearer <token>`

**Request Body:**
```json
{
  "status": "IN_PROGRESS",
  "completionPercentage": 50
}
```

**Response:** 200 OK

### Interview

#### GET /api/interview/questions
Get interview questions for a skill.

**Headers:** `Authorization: Bearer <token>`

**Query Parameters:**
- `skillTopic` (required): Skill topic (e.g., "Java")
- `difficultyLevel` (optional): "Easy", "Medium", "Hard"

**Response:**
```json
[
  {
    "id": 1,
    "skillTopic": "Java",
    "questionText": "What is polymorphism?",
    "questionType": "MCQ",
    "difficultyLevel": "Medium",
    "options": ["Option A", "Option B", "Option C", "Option D"],
    "correctAnswer": "Option A",
    "explanation": "Explanation..."
  }
]
```

#### POST /api/interview/submit
Submit test answers.

**Headers:** `Authorization: Bearer <token>`

**Request Body:**
```json
{
  "analysisId": 1,
  "skillTopic": "Java",
  "answers": {
    "1": "Option A",
    "2": "Option B"
  }
}
```

**Response:**
```json
{
  "testId": 1,
  "skillTopic": "Java",
  "totalQuestions": 10,
  "correctAnswers": 8,
  "score": 80.0,
  "difficultyLevel": "Medium",
  "testDate": "2024-01-01T00:00:00"
}
```

#### GET /api/interview/history
Get test history for current user.

**Headers:** `Authorization: Bearer <token>`

**Response:** Array of test result objects

### History

#### GET /api/history
Get analysis history for current user.

**Headers:** `Authorization: Bearer <token>`

**Response:**
```json
[
  {
    "analysisId": 1,
    "resumeFileName": "resume.pdf",
    "jobTitle": "Software Engineer",
    "companyName": "Acme Corp",
    "matchPercentage": 75.5,
    "selectionProbability": 68.2,
    "analysisDate": "2024-01-01T00:00:00"
  }
]
```

## Error Responses

All endpoints may return error responses:

```json
{
  "timestamp": "2024-01-01T00:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Error message here"
}
```

Common status codes:
- 400: Bad Request
- 401: Unauthorized
- 404: Not Found
- 500: Internal Server Error
