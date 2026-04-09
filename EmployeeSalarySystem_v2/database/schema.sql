-- ============================================================
-- Employee Salary Management & Prediction System
-- Database Schema - MySQL
-- ============================================================

CREATE DATABASE IF NOT EXISTS employee_salary_db;
USE employee_salary_db;

-- ─────────────────────────────────────────
-- TABLE: admins
-- ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS admins (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    full_name   VARCHAR(100) NOT NULL,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,  -- store hashed passwords in production
    email       VARCHAR(100),
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ─────────────────────────────────────────
-- TABLE: departments
-- ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS departments (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    dept_name       VARCHAR(100) NOT NULL UNIQUE,
    dept_code       VARCHAR(20)  NOT NULL UNIQUE,
    description     TEXT,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ─────────────────────────────────────────
-- TABLE: employees
-- ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS employees (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    emp_id          VARCHAR(20)  NOT NULL UNIQUE,
    first_name      VARCHAR(50)  NOT NULL,
    last_name       VARCHAR(50)  NOT NULL,
    email           VARCHAR(100) NOT NULL UNIQUE,
    phone           VARCHAR(20),
    gender          ENUM('Male','Female','Other') DEFAULT 'Male',
    date_of_birth   DATE,
    address         TEXT,
    dept_id         INT,
    job_role        VARCHAR(100),
    experience_years INT DEFAULT 0,
    date_joined     DATE,
    status          ENUM('Active','Inactive','Terminated') DEFAULT 'Active',
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (dept_id) REFERENCES departments(id) ON DELETE SET NULL
);

-- ─────────────────────────────────────────
-- TABLE: salaries
-- ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS salaries (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    emp_id          VARCHAR(20)  NOT NULL,
    basic_salary    DECIMAL(12,2) DEFAULT 0.00,
    hra             DECIMAL(12,2) DEFAULT 0.00,  -- House Rent Allowance
    da              DECIMAL(12,2) DEFAULT 0.00,  -- Dearness Allowance
    ta              DECIMAL(12,2) DEFAULT 0.00,  -- Travel Allowance
    medical         DECIMAL(12,2) DEFAULT 0.00,
    bonus           DECIMAL(12,2) DEFAULT 0.00,
    pf_deduction    DECIMAL(12,2) DEFAULT 0.00,  -- Provident Fund
    tax_deduction   DECIMAL(12,2) DEFAULT 0.00,
    other_deduction DECIMAL(12,2) DEFAULT 0.00,
    gross_salary    DECIMAL(12,2) GENERATED ALWAYS AS
                    (basic_salary + hra + da + ta + medical + bonus) STORED,
    net_salary      DECIMAL(12,2) GENERATED ALWAYS AS
                    (basic_salary + hra + da + ta + medical + bonus
                     - pf_deduction - tax_deduction - other_deduction) STORED,
    pay_month       VARCHAR(20),
    pay_year        INT,
    payment_date    DATE,
    payment_status  ENUM('Paid','Pending','Hold') DEFAULT 'Pending',
    remarks         TEXT,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (emp_id) REFERENCES employees(emp_id) ON DELETE CASCADE
);

-- ─────────────────────────────────────────
-- TABLE: salary_predictions (log)
-- ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS salary_predictions (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    job_role        VARCHAR(100),
    experience_yrs  INT,
    dept_name       VARCHAR(100),
    predicted_salary DECIMAL(12,2),
    predicted_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ─────────────────────────────────────────
-- SEED DATA: departments
-- ─────────────────────────────────────────
INSERT IGNORE INTO departments (dept_name, dept_code, description) VALUES
('Information Technology',  'IT',   'Software development and IT operations'),
('Human Resources',         'HR',   'Recruitment and employee relations'),
('Finance & Accounts',      'FIN',  'Payroll, budgeting and financial reporting'),
('Marketing',               'MKT',  'Brand management and marketing campaigns'),
('Operations',              'OPS',  'Day-to-day business operations'),
('Sales',                   'SLS',  'Sales and business development'),
('Research & Development',  'RND',  'Product research and development');

-- ─────────────────────────────────────────
-- SEED DATA: default admin
-- password: admin123 (plain for demo — hash in production)
-- ─────────────────────────────────────────
INSERT IGNORE INTO admins (full_name, username, password, email) VALUES
('System Administrator', 'admin', 'admin123', 'admin@company.com');

-- ─────────────────────────────────────────
-- SEED DATA: sample employees
-- ─────────────────────────────────────────
INSERT IGNORE INTO employees
    (emp_id, first_name, last_name, email, phone, gender, date_of_birth,
     dept_id, job_role, experience_years, date_joined, status) VALUES
('EMP001','Rahul',  'Sharma',  'rahul.sharma@company.com',  '9876543210','Male',  '1992-04-15', 1,'Senior Software Engineer', 6, '2019-03-01','Active'),
('EMP002','Priya',  'Patel',   'priya.patel@company.com',   '9876543211','Female','1995-07-22', 2,'HR Manager',               4, '2020-06-15','Active'),
('EMP003','Amit',   'Kumar',   'amit.kumar@company.com',    '9876543212','Male',  '1990-01-10', 3,'Finance Analyst',          8, '2017-01-10','Active'),
('EMP004','Sneha',  'Desai',   'sneha.desai@company.com',   '9876543213','Female','1997-09-30', 4,'Marketing Executive',      2, '2022-08-01','Active'),
('EMP005','Vikram', 'Singh',   'vikram.singh@company.com',  '9876543214','Male',  '1988-12-05', 1,'Tech Lead',               10, '2015-07-20','Active');

-- ─────────────────────────────────────────
-- SEED DATA: sample salaries
-- ─────────────────────────────────────────
INSERT IGNORE INTO salaries
    (emp_id, basic_salary, hra, da, ta, medical, bonus,
     pf_deduction, tax_deduction, other_deduction,
     pay_month, pay_year, payment_date, payment_status) VALUES
('EMP001', 75000, 30000, 7500, 5000, 2000, 5000, 9000, 7500, 1000, 'March', 2026, '2026-03-01','Paid'),
('EMP002', 55000, 22000, 5500, 3000, 2000, 3000, 6600, 5500, 500,  'March', 2026, '2026-03-01','Paid'),
('EMP003', 65000, 26000, 6500, 4000, 2000, 4000, 7800, 6500, 700,  'March', 2026, '2026-03-01','Paid'),
('EMP004', 40000, 16000, 4000, 2000, 1500, 2000, 4800, 4000, 300,  'March', 2026, '2026-03-01','Paid'),
('EMP005', 95000, 38000, 9500, 6000, 2500, 8000,11400, 9500, 1200, 'March', 2026, '2026-03-01','Paid');

-- ─────────────────────────────────────────
-- VIEWS: employee salary summary
-- ─────────────────────────────────────────
CREATE OR REPLACE VIEW v_employee_salary AS
SELECT
    e.emp_id,
    CONCAT(e.first_name, ' ', e.last_name) AS full_name,
    d.dept_name,
    e.job_role,
    e.experience_years,
    s.basic_salary,
    s.gross_salary,
    s.net_salary,
    s.pay_month,
    s.pay_year,
    s.payment_status
FROM employees e
LEFT JOIN salaries s ON e.emp_id = s.emp_id
LEFT JOIN departments d ON e.dept_id = d.id;
