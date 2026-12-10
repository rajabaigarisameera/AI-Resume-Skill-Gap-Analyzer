-- Sample Data for AI Resume Skill Gap Analyzer
-- Run this after schema.sql to populate the database with test data

USE resume_analyzer;

-- Insert sample users
INSERT INTO users (email, password, first_name, last_name, phone, is_active) VALUES
('john.doe@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'John', 'Doe', '+1-555-0101', TRUE),
('jane.smith@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'Jane', 'Smith', '+1-555-0102', TRUE);

-- Insert sample user profiles
INSERT INTO user_profiles (user_id, bio, linkedin_url, github_url, portfolio_url, location, industry, years_of_experience) VALUES
(1, 'Full-stack developer with 5 years of experience in Java and React', 'https://linkedin.com/in/johndoe', 'https://github.com/johndoe', 'https://johndoe.dev', 'San Francisco, CA', 'Technology', 5),
(2, 'Data scientist specializing in machine learning and Python', 'https://linkedin.com/in/janesmith', 'https://github.com/janesmith', NULL, 'New York, NY', 'Data Science', 3);

-- Insert sample interview questions
INSERT INTO interview_questions (skill_topic, category, question_text, question_type, difficulty_level, options, correct_answer, explanation) VALUES
('Java', 'Technical', 'What is the difference between == and .equals() in Java?', 'MCQ', 'Easy',
 '["== compares references, .equals() compares values", "== compares values, .equals() compares references", "Both are the same", "Neither can be used for comparison"]',
 '== compares references, .equals() compares values',
 'The == operator compares object references, while .equals() method compares the actual content of objects.'),

('Java', 'Technical', 'Explain the concept of polymorphism in Java.', 'Descriptive', 'Medium', NULL, NULL,
 'Polymorphism is the ability of an object to take many forms. In Java, it allows objects of different classes to be treated as objects of a common superclass.'),

('Python', 'Technical', 'What is a decorator in Python?', 'MCQ', 'Medium',
 '["A function that modifies another function", "A design pattern", "A class decorator", "A type of variable"]',
 'A function that modifies another function',
 'Decorators are functions that wrap other functions to modify their behavior without changing the function itself.'),

('React', 'Technical', 'What is the purpose of useEffect hook in React?', 'MCQ', 'Easy',
 '["To handle side effects in functional components", "To manage state", "To create components", "To handle routing"]',
 'To handle side effects in functional components',
 'useEffect is used to perform side effects in functional components, such as data fetching, subscriptions, or DOM manipulation.'),

('SQL', 'Technical', 'Write a query to find the second highest salary from an employee table.', 'Descriptive', 'Hard', NULL, NULL,
 'SELECT MAX(salary) FROM employees WHERE salary < (SELECT MAX(salary) FROM employees);'),

('Spring Boot', 'Technical', 'What is @Autowired annotation used for?', 'MCQ', 'Easy',
 '["Dependency injection", "Component scanning", "Transaction management", "Security configuration"]',
 'Dependency injection',
 '@Autowired is used for automatic dependency injection in Spring. It can be applied to fields, constructors, and methods.'),

('Docker', 'Technical', 'What is a Dockerfile?', 'MCQ', 'Easy',
 '["A text document with instructions to build a Docker image", "A container runtime", "A volume", "A network configuration"]',
 'A text document with instructions to build a Docker image',
 'A Dockerfile is a script that contains a series of instructions to build a Docker image.'),

('Git', 'Technical', 'What does git merge do?', 'MCQ', 'Easy',
 '["Combines branch histories", "Creates a new branch", "Deletes a branch", "Stashes changes"]',
 'Combines branch histories',
 'git merge combines the changes from one branch into another, creating a merge commit if needed.'),

('Machine Learning', 'Technical', 'What is overfitting in machine learning?', 'MCQ', 'Medium',
 '["Model performs well on training data but poorly on new data", "Model performs poorly on both training and test data", "Model is too simple", "Model has too few features"]',
 'Model performs well on training data but poorly on new data',
 'Overfitting occurs when a model learns the training data too well, including noise, and fails to generalize to new data.'),

('REST API', 'Technical', 'What HTTP method is typically used to update a resource?', 'MCQ', 'Easy',
 '["PUT or PATCH", "GET", "POST", "DELETE"]',
 'PUT or PATCH',
 'PUT is used to completely replace a resource, while PATCH is used for partial updates.'),

('Quantitative Aptitude', 'Aptitude', 'If a train travels at 60 km/h for 2 hours and 80 km/h for 3 hours, what is the average speed?', 'MCQ', 'Easy',
 '["72 km/h", "70 km/h", "68 km/h", "75 km/h"]',
 '72 km/h',
 'Total distance = (60*2) + (80*3) = 120 + 240 = 360 km. Total time = 2 + 3 = 5 hours. Average speed = 360/5 = 72 km/h.'),

('Logical Reasoning', 'Aptitude', 'If A is the brother of B, and B is the sister of C, how is A related to C?', 'MCQ', 'Easy',
 '["Brother", "Sister", "Cousin", "Cannot determine"]',
 'Brother',
 'Since A is the brother of B, and B is the sister of C, A is also the brother of C.'),

('Data Interpretation', 'Aptitude', 'If sales increased by 20% in year 1 and 30% in year 2, what is the total percentage increase?', 'MCQ', 'Medium',
 '["56%", "50%", "60%", "46%"]',
 '56%',
 'Total increase = (1.20 * 1.30) - 1 = 1.56 - 1 = 0.56 = 56%.'),

('Probability', 'Aptitude', 'What is the probability of getting heads twice in 2 coin tosses?', 'MCQ', 'Easy',
 '["25%", "50%", "75%", "12.5%"]',
 '25%',
 'Total outcomes = 4 (HH, HT, TH, TT). Favorable outcomes = 1 (HH). Probability = 1/4 = 25%.');
