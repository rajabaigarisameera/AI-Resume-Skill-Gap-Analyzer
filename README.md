# AI Resume Skill Gap Analyzer

A comprehensive full-stack web application that analyzes resumes against job descriptions, identifies skill gaps, provides personalized learning roadmaps, and offers interview preparation tools.

## Tech Stack

### Backend
- **Java 17** with Spring Boot 3.2.0
- **Spring Security** with JWT authentication
- **Spring Data JPA** with Hibernate
- **MySQL** database
- **Maven** for dependency management

### Frontend
- **React 18** with Vite
- **React Router** for navigation
- **Tailwind CSS** for styling
- **Recharts** for data visualization
- **Lucide React** for icons
- **Axios** for HTTP requests

### NLP Service
- **Python** with Flask
- **spaCy** for natural language processing
- **NLTK** for text processing
- **PyPDF2** for PDF extraction
- **python-docx** for DOCX extraction

## Features

1. **User Authentication**
   - User registration and login
   - JWT-based authentication
   - Protected routes
   - User profile management

2. **Resume Upload & Parsing**
   - Upload resume in PDF or DOCX format
   - Extract text from documents
   - Parse education, skills, projects, certifications, and experience
   - Store extracted information in database

3. **Job Description Analysis**
   - Paste or upload job description
   - Extract required skills and keywords using NLP
   - Categorize skills into technical and soft skills

4. **Resume-JD Matching**
   - Compare resume skills with job description requirements
   - Calculate skill match percentage
   - Display matching and missing skills
   - Generate overall compatibility score

5. **Skill Gap Analysis**
   - Identify missing skills
   - Highlight weak skill areas
   - Show skill coverage percentage
   - Prioritize missing skills based on importance

6. **AI Learning Roadmap**
   - Generate personalized learning roadmap
   - Recommend learning sequence for missing skills
   - Provide free learning resources and documentation links
   - Track roadmap completion status

7. **Interview Preparation Module**
   - User selects a skill/topic
   - Generate topic-specific interview questions
   - Include Easy, Medium, and Hard levels
   - Multiple-choice and descriptive questions
   - Store test history and scores

8. **Competency Level Prediction**
   - Predict user's proficiency level:
     - Beginner
     - Intermediate
     - Advanced
   - Based on resume content, projects, certifications, and skills

9. **Dashboard**
   - Dashboard generated separately for each analysis
   - Show match percentage, missing skills, skill distribution
   - Selection probability, roadmap progress, interview performance
   - Maintain history of all previous analyses

10. **Resume History**
    - Store all uploaded resumes
    - View previous analyses
    - Compare improvement across analyses
    - Show progress trends over time

11. **Selection Probability**
    - Calculate estimated selection probability
    - Based on skill match, missing skills, experience, education, certifications
    - Display probability using charts

12. **User Profile**
    - View and edit profile
    - View completed skills
    - View roadmap progress
    - View interview performance

## Project Structure

```
ai-resume-skill-gap-analyzer/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/resume/analyzer/
│   │   │   │   ├── controller/
│   │   │   │   ├── service/
│   │   │   │   ├── repository/
│   │   │   │   ├── entity/
│   │   │   │   ├── dto/
│   │   │   │   ├── config/
│   │   │   │   ├── security/
│   │   │   │   ├── exception/
│   │   │   │   └── util/
│   │   │   └── resources/
│   │   └── test/
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── pages/
│   │   ├── services/
│   │   ├── context/
│   │   ├── utils/
│   │   ├── hooks/
│   │   ├── assets/
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── package.json
│   ├── vite.config.js
│   └── tailwind.config.js
├── nlp-service/
│   ├── app.py
│   ├── requirements.txt
│   └── README.md
├── database/
│   └── scripts/
│       ├── schema.sql
│       └── sample-data.sql
└── docs/
    └── API_DOCUMENTATION.md
```

## Setup Instructions

### Prerequisites

- Java 17 or higher
- Python 3.8 or higher
- Node.js 18 or higher
- MySQL 8.0 or higher
- Maven 3.6 or higher

### Database Setup

1. Start MySQL server
2. Create database:
   ```sql
   CREATE DATABASE resume_analyzer;
   ```

3. Run schema script:
   ```bash
   mysql -u root -p resume_analyzer < database/scripts/schema.sql
   ```

4. (Optional) Run sample data script:
   ```bash
   mysql -u root -p resume_analyzer < database/scripts/sample-data.sql
   ```

### Backend Setup

1. Navigate to backend directory:
   ```bash
   cd backend
   ```

2. Update `src/main/resources/application.properties` with your database credentials:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=your_password
   ```

3. Build the project:
   ```bash
   mvn clean install
   ```

4. Run the application:
   ```bash
   mvn spring-boot:run
   ```

The backend will start on `http://localhost:8080`

### NLP Service Setup

1. Navigate to nlp-service directory:
   ```bash
   cd nlp-service
   ```

2. Create a virtual environment:
   ```bash
   python -m venv venv
   ```

3. Activate the virtual environment:
   - Windows: `venv\Scripts\activate`
   - Mac/Linux: `source venv/bin/activate`

4. Install dependencies:
   ```bash
   pip install -r requirements.txt
   ```

5. Install spaCy model:
   ```bash
   python -m spacy download en_core_web_sm
   ```

6. Run the service:
   ```bash
   python app.py
   ```

The NLP service will start on `http://localhost:5000`

### Frontend Setup

1. Navigate to frontend directory:
   ```bash
   cd frontend
   ```

2. Install dependencies:
   ```bash
   npm install
   ```

3. Start the development server:
   ```bash
   npm run dev
   ```

The frontend will start on `http://localhost:3000`

## Running the Application

To run the complete application, you need to start all three services:

1. **MySQL** - Ensure MySQL server is running
2. **Backend** - Run Spring Boot application (port 8080)
3. **NLP Service** - Run Flask application (port 5000)
4. **Frontend** - Run React development server (port 3000)

## Usage

1. Open `http://localhost:3000` in your browser
2. Register a new account
3. Login with your credentials
4. Upload your resume (PDF or DOCX)
5. Enter or paste a job description
6. Click "Analyze Resume" to get detailed insights
7. View the dashboard for match percentage and skill gaps
8. Follow the learning roadmap to improve missing skills
9. Practice with interview questions
10. Track your progress over time

## API Documentation

Detailed API documentation is available in `docs/API_DOCUMENTATION.md`

## Database Schema

The database schema is defined in `database/scripts/schema.sql`

Key tables:
- users
- user_profiles
- resumes
- resume_education
- resume_experience
- resume_skills
- resume_projects
- resume_certifications
- job_descriptions
- resume_analyses
- matching_skills
- missing_skills
- learning_roadmaps
- interview_questions
- test_results
- user_progress

## Configuration

### Backend Configuration

Edit `backend/src/main/resources/application.properties`:

```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/resume_analyzer
spring.datasource.username=root
spring.datasource.password=your_password

# JWT
jwt.secret=your-secret-key
jwt.expiration=86400000

# NLP Service
nlp.service.url=http://localhost:5000

# CORS
cors.allowed-origins=http://localhost:3000
```

### Frontend Configuration

Edit `frontend/vite.config.js` to change the proxy target if needed.

## Troubleshooting

### Backend Issues

- If the backend fails to start, check:
  - MySQL is running
  - Database credentials are correct
  - Port 8080 is not in use

### NLP Service Issues

- If NLP service fails:
  - Ensure spaCy model is installed: `python -m spacy download en_core_web_sm`
  - Check Python dependencies are installed
  - Verify port 5000 is not in use

### Frontend Issues

- If frontend fails to start:
  - Ensure Node.js is installed
  - Delete `node_modules` and run `npm install` again
  - Check port 3000 is not in use

## Development

### Adding New Features

1. **Backend**: Add new entities, repositories, services, and controllers following the existing pattern
2. **Frontend**: Add new pages in `src/pages/` and update routing in `App.jsx`
3. **NLP**: Add new endpoints in `nlp-service/app.py`

### Testing

- Backend: Run `mvn test`
- Frontend: Add tests in `src/tests/` (not implemented yet)

## License

This project is for educational purposes.

## Support

For issues or questions, please refer to the API documentation or check the troubleshooting section.
