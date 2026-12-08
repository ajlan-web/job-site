CREATE DATABASE IF NOT EXISTS jobsite CHARACTER SET utf8mb4;
USE jobsite;

CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  salt VARCHAR(50) NOT NULL,
  role ENUM('STUDENT','EMPLOYER') NOT NULL,
  company_name VARCHAR(150),
  skills VARCHAR(500),          -- student skills, comma separated
  phone VARCHAR(20),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS jobs (
  id INT AUTO_INCREMENT PRIMARY KEY,
  employer_id INT NOT NULL,
  title VARCHAR(150) NOT NULL,
  description TEXT NOT NULL,
  job_type ENUM('INTERNSHIP','FULL_TIME','PART_TIME') NOT NULL,
  location VARCHAR(100) NOT NULL,
  salary_min INT NOT NULL,       -- salary/stipend is mandatory (USP)
  salary_max INT NOT NULL,
  required_skills VARCHAR(500) NOT NULL,  -- comma separated, used for match %
  last_date DATE NOT NULL,       -- job auto-expires after this (USP)
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (employer_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS applications (
  id INT AUTO_INCREMENT PRIMARY KEY,
  job_id INT NOT NULL,
  student_id INT NOT NULL,
  note VARCHAR(500),
  match_percent INT DEFAULT 0,
  status ENUM('APPLIED','VIEWED','SHORTLISTED','SELECTED','REJECTED') DEFAULT 'APPLIED',
  applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY one_apply (job_id, student_id),
  FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE,
  FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE
);
