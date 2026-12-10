# NLP Service for Resume Analyzer

This Python Flask service provides NLP capabilities for the AI Resume Skill Gap Analyzer using spaCy and NLTK.

## Features

- Text extraction from PDF and DOCX files
- Resume parsing (skills, education, experience, projects, certifications)
- Job description analysis
- Skill matching and gap analysis
- Similarity calculation

## Setup

1. Install Python 3.8 or higher

2. Install dependencies:
```bash
pip install -r requirements.txt
```

3. Install spaCy model:
```bash
python -m spacy download en_core_web_sm
```

4. Run the service:
```bash
python app.py
```

The service will start on `http://localhost:5000`

## API Endpoints

### POST /extract-text
Extract text from a file.

**Request:**
```json
{
  "filePath": "/path/to/file.pdf"
}
```

**Response:**
```json
{
  "text": "Extracted text content"
}
```

### POST /parse-resume
Parse resume text and extract structured information.

**Request:**
```json
{
  "text": "Resume text content"
}
```

**Response:**
```json
{
  "skills": ["Java", "Python", "React"],
  "education": [...],
  "experience": [...],
  "projects": [...],
  "certifications": [...]
}
```

### POST /analyze
Analyze resume against job description.

**Request:**
```json
{
  "resumeText": "Resume content",
  "jobDescription": "Job description",
  "requiredSkills": "Java, Python, React"
}
```

**Response:**
```json
{
  "matchingSkills": ["Java", "Python"],
  "missingSkills": [...],
  "matchScore": 66.67
}
```

### GET /health
Health check endpoint.

**Response:**
```json
{
  "status": "healthy",
  "nlp_loaded": true
}
```
