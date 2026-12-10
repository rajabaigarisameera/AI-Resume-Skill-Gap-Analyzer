from flask import Flask, request, jsonify
from flask_cors import CORS
import PyPDF2
import docx
import re
import os
import tempfile

app = Flask(__name__)
CORS(app)

# Common technical skills database
TECHNICAL_SKILLS = [
    "java", "python", "javascript", "typescript", "c++", "c#", "go", "rust",
    "react", "angular", "vue", "nodejs", "express", "spring boot", "django", "flask",
    "sql", "mysql", "postgresql", "mongodb", "redis", "elasticsearch",
    "html", "css", "tailwind", "bootstrap", "sass", "less",
    "docker", "kubernetes", "jenkins", "git", "ci/cd", "aws", "azure", "gcp",
    "linux", "unix", "bash", "shell", "powershell",
    "rest", "graphql", "api", "microservices", "grpc",
    "machine learning", "deep learning", "tensorflow", "pytorch", "keras",
    "data science", "pandas", "numpy", "matplotlib", "scikit-learn",
    "agile", "scrum", "kanban", "jira", "confluence",
    "testing", "junit", "pytest", "selenium", "cypress",
    "webpack", "vite", "babel", "eslint", "prettier"
]

SOFT_SKILLS = [
    "communication", "leadership", "teamwork", "problem solving",
    "critical thinking", "time management", "adaptability", "creativity",
    "collaboration", "decision making", "interpersonal skills"
]

def extract_text_from_pdf(file_path):
    """Extract text from PDF file"""
    try:
        with open(file_path, 'rb') as file:
            reader = PyPDF2.PdfReader(file)
            text = ""
            for page in reader.pages:
                extracted = page.extract_text()
                if extracted:
                    text += extracted + "\n"
        return text
    except Exception as e:
        print(f"Error extracting PDF: {e}")
        return ""

def extract_text_from_docx(file_path):
    """Extract text from DOCX file"""
    try:
        doc = docx.Document(file_path)
        text = ""
        for paragraph in doc.paragraphs:
            text += paragraph.text + "\n"
        return text
    except Exception as e:
        print(f"Error extracting DOCX: {e}")
        return ""

def extract_text_from_file(file_path):
    """Extract text from file based on extension"""
    if file_path.endswith('.pdf'):
        return extract_text_from_pdf(file_path)
    elif file_path.endswith('.docx'):
        return extract_text_from_docx(file_path)
    else:
        return ""

def extract_skills(text):
    """Extract skills from text using keyword matching"""
    text_lower = text.lower()
    found_skills = []
    
    for skill in TECHNICAL_SKILLS:
        if skill in text_lower:
            found_skills.append(skill.capitalize())
    
    return list(set(found_skills))

def extract_education(text):
    """Extract education information from text"""
    education = []
    
    # Common degree patterns
    degree_patterns = [
        r'(Bachelor|Master|PhD|Doctorate|M\.S\.|B\.S\.|M\.A\.|B\.A\.).*?(?:in|of)\s+([A-Za-z\s]+)',
        r'(Bachelor|Master|PhD|Doctorate).*?([A-Za-z\s]+?)(?:University|College|Institute)',
    ]
    
    # University patterns
    university_patterns = [
        r'([A-Z][a-zA-Z\s]+(?:University|College|Institute))',
    ]
    
    text_lower = text.lower()
    
    for pattern in degree_patterns:
        matches = re.finditer(pattern, text, re.IGNORECASE)
        for match in matches:
            education.append({
                "degree": match.group(0),
                "fieldOfStudy": match.group(2) if len(match.groups()) > 1 else "",
                "institution": "",
                "startDate": "",
                "endDate": "",
                "grade": ""
            })
    
    return education[:5]  # Limit to 5 entries

def extract_experience(text):
    """Extract work experience from text"""
    experience = []
    
    # Company/position patterns
    patterns = [
        r'([A-Z][a-zA-Z\s]+)\s+(?:at|@)\s+([A-Z][a-zA-Z\s]+)',
        r'(Software Engineer|Senior Developer|Junior Developer|Full Stack Developer|Backend Developer|Frontend Developer|Data Scientist|Product Manager|Project Manager).*?([A-Z][a-zA-Z\s]+)',
    ]
    
    for pattern in patterns:
        matches = re.finditer(pattern, text, re.IGNORECASE)
        for match in matches:
            experience.append({
                "position": match.group(1),
                "company": match.group(2) if len(match.groups()) > 1 else "",
                "startDate": "",
                "endDate": "",
                "description": ""
            })
    
    return experience[:5]  # Limit to 5 entries

def extract_projects(text):
    """Extract project information from text"""
    projects = []
    
    # Project patterns
    patterns = [
        r'(Project|Built|Developed|Created|Designed)\s+([A-Z][a-zA-Z0-9\s]+)',
    ]
    
    for pattern in patterns:
        matches = re.finditer(pattern, text, re.IGNORECASE)
        for match in matches:
            projects.append({
                "projectName": match.group(2),
                "description": "",
                "technologies": "",
                "startDate": "",
                "endDate": ""
            })
    
    return projects[:5]  # Limit to 5 entries

def extract_certifications(text):
    """Extract certifications from text"""
    certifications = []
    
    # Certification patterns
    patterns = [
        r'(AWS|Azure|Google|Oracle|Cisco|PMP|Scrum|Agile|Six Sigma)\s+(Certified|Certification|Professional)',
        r'(Certified)\s+([A-Z][a-zA-Z\s]+)',
    ]
    
    for pattern in patterns:
        matches = re.finditer(pattern, text, re.IGNORECASE)
        for match in matches:
            certifications.append({
                "certificationName": match.group(0),
                "issuingOrganization": "",
                "issueDate": "",
                "expirationDate": "",
                "credentialId": ""
            })
    
    return certifications[:5]  # Limit to 5 entries


def analyze_resume_match(resume_text, job_description, required_skills):
    """Analyze resume against job description"""
    resume_skills = extract_skills(resume_text)
    required_skills_list = [skill.strip().lower() for skill in required_skills.split(',') if skill.strip()]
    
    print(f"=== NLP DEBUG ===")
    print(f"Resume text length: {len(resume_text)}")
    print(f"Extracted resume skills: {resume_skills}")
    print(f"Required skills input: {required_skills}")
    print(f"Parsed required skills: {required_skills_list}")
    print(f"==================")
    
    matching_skills = []
    missing_skills = []
    
    for skill in required_skills_list:
        if any(skill in rs.lower() for rs in resume_skills):
            matching_skills.append(skill.capitalize())
        else:
            missing_skills.append({
                "skillName": skill.capitalize(),
                "importanceLevel": "High",
                "skillCategory": "Technical"
            })
    
    match_score = 0.0
    if required_skills_list:
        match_score = (len(matching_skills) / len(required_skills_list)) * 100
    
    return {
        "matchingSkills": matching_skills,
        "missingSkills": missing_skills,
        "matchScore": match_score
    }

@app.route('/extract-text', methods=['POST'])
def extract_text():
    """Extract text from uploaded file"""
    if 'file' not in request.files:
        return jsonify({"error": "No file uploaded"}), 400

    file = request.files['file']
    if file.filename == '':
        return jsonify({"error": "No file selected"}), 400

    # Save uploaded file temporarily
    with tempfile.NamedTemporaryFile(delete=False, suffix=os.path.splitext(file.filename)[1]) as temp_file:
        file.save(temp_file.name)
        temp_path = temp_file.name

    try:
        text = extract_text_from_file(temp_path)
        return jsonify({"text": text})
    finally:
        # Clean up temporary file
        if os.path.exists(temp_path):
            os.unlink(temp_path)

@app.route('/parse-resume', methods=['POST'])
def parse_resume():
    """Parse resume text and extract structured information"""
    data = request.json
    text = data.get('text', '')
    
    if not text:
        return jsonify({"error": "Text is required"}), 400
    
    parsed_data = {
        "skills": extract_skills(text),
        "education": extract_education(text),
        "experience": extract_experience(text),
        "projects": extract_projects(text),
        "certifications": extract_certifications(text)
    }
    
    return jsonify(parsed_data)

@app.route('/analyze', methods=['POST'])
def analyze():
    """Analyze resume against job description"""
    data = request.json
    resume_text = data.get('resumeText', '')
    job_description = data.get('jobDescription', '')
    required_skills = data.get('requiredSkills', '')
    
    if not resume_text or not job_description:
        return jsonify({"error": "Resume text and job description are required"}), 400
    
    analysis_result = analyze_resume_match(resume_text, job_description, required_skills)
    
    return jsonify(analysis_result)

@app.route('/health', methods=['GET'])
def health():
    """Health check endpoint"""
    return jsonify({"status": "healthy", "nlp_loaded": True})

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=True)
