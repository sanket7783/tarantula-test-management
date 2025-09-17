-- Initial data for Tarantula Test Management System (Java 11)
-- This script creates default admin user and sample data for development

-- Insert default admin user (password: admin)
INSERT INTO users (login, email, password, realname, admin, deleted, created_at, updated_at) 
VALUES ('admin', 'admin@tarantula.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFRjPvBJnFd4r9/qSj2zAo6', 'Administrator', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert a test user (password: test)  
INSERT INTO users (login, email, password, realname, admin, deleted, created_at, updated_at) 
VALUES ('testuser', 'test@tarantula.com', '$2a$10$9K5QQXWVsNP5oZb5M0VHOuRgqJkB8y9/1Y3xJ9yF2vK5L8M3R4P6Q', 'Test User', false, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert sample project
INSERT INTO projects (name, description, deleted, library, created_at, updated_at, version) 
VALUES ('Sample Project', 'A sample project for demonstration purposes', false, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

-- Sample data continues...
INSERT INTO test_areas (name, description, project_id, created_at, updated_at) 
VALUES ('UI Testing', 'User interface testing area', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO test_areas (name, description, project_id, created_at, updated_at) 
VALUES ('API Testing', 'API and backend testing area', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Project assignments
INSERT INTO project_assignments (user_id, project_id, assignment_group, created_at) 
VALUES (1, 1, 'ADMIN', CURRENT_TIMESTAMP);

INSERT INTO project_assignments (user_id, project_id, assignment_group, created_at) 
VALUES (2, 1, 'TESTER', CURRENT_TIMESTAMP);

-- Sample test cases
INSERT INTO cases (title, date, project_id, priority, deleted, archived, objective, test_data, preconditions_and_assumptions, time_estimate, created_by, updated_by, created_at, updated_at, version) 
VALUES 
('Login Functionality Test', CURRENT_DATE, 1, 0, false, false, 'Verify that users can successfully log into the system', 'Valid username: admin, Valid password: admin', 'System is running and database is accessible', 15, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
('User Registration Test', CURRENT_DATE, 1, 1, false, false, 'Test user registration with valid and invalid data', 'Valid email addresses, various password combinations', 'Registration form is accessible', 20, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

-- Sample test steps
INSERT INTO steps (action, result, position, case_id) VALUES 
('Navigate to login page', 'Login page displays correctly', 1, 1),
('Enter valid username and password', 'Fields accept input without errors', 2, 1),
('Click Login button', 'User is redirected to dashboard', 3, 1),
('Verify dashboard content', 'Dashboard shows user-specific content', 4, 1);

-- Sample tags
INSERT INTO tags (name, project_id) VALUES 
('smoke', 1),
('regression', 1),
('critical', 1);

-- Sample requirements
INSERT INTO requirements (name, description, external_id, deleted, project_id, created_at, updated_at, version) VALUES 
('REQ-001', 'System shall support user authentication', 'REQ-001', false, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

COMMIT;