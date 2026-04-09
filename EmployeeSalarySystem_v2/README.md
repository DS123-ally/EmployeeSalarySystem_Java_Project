# 💼 Employee Salary Management & Prediction System
### Java Swing + MySQL + Eclipse

---

## 🎯 Project Overview

A full-featured desktop payroll management system with:
- **Secure Admin Login & Signup** (authentication)
- **Employee CRUD** (add, view, edit, delete, search)
- **Salary Management** (earnings, deductions, auto-calculation)
- **Salary Prediction** (rule-based engine with upgrade path to ML)
- **Interactive Dashboard** with stat cards and quick access

---

## 🗂️ Project Structure

```
EmployeeSalarySystem/
├── src/
│   └── com/salary/
│       ├── Main.java                          ← Entry point
│       ├── db/
│       │   └── DBConnection.java              ← JDBC singleton
│       ├── auth/
│       │   ├── LoginFrame.java                ← Admin login UI
│       │   └── SignupFrame.java               ← Admin registration UI
│       ├── dashboard/
│       │   └── DashboardFrame.java            ← Main dashboard
│       ├── employee/
│       │   └── EmployeeManagementFrame.java   ← Employee CRUD
│       ├── salary/
│       │   └── SalaryManagementFrame.java     ← Salary CRUD
│       ├── prediction/
│       │   └── SalaryPredictionFrame.java     ← Salary predictor
│       ├── models/
│       │   ├── Employee.java                  ← Employee bean
│       │   └── Salary.java                    ← Salary bean
│       └── utils/
│           └── UITheme.java                   ← Design system
├── database/
│   └── schema.sql                             ← MySQL schema + seed data
├── lib/
│   └── mysql-connector-java-8.x.x.jar        ← Place JDBC driver here
└── README.md
```

---

## 🛠️ Prerequisites

| Tool | Version |
|------|---------|
| Java JDK | 11+ |
| Eclipse IDE | 2021+ |
| MySQL Server | 8.0+ |
| MySQL Workbench | (optional, for DB management) |
| MySQL JDBC Driver | 8.x (mysql-connector-java) |

---

## ⚙️ Setup Instructions

### Step 1 — Import project into Eclipse

1. Open Eclipse → **File → Import → Existing Projects into Workspace**
2. Browse to the `EmployeeSalarySystem` folder → Finish

### Step 2 — Add MySQL JDBC Driver to classpath

1. Download `mysql-connector-java-8.x.x.jar` from:
   https://dev.mysql.com/downloads/connector/j/
2. Place the JAR in the `/lib` folder
3. In Eclipse: Right-click project → **Build Path → Add External Archives**
4. Select the JAR file

### Step 3 — Set up MySQL database

1. Open MySQL Workbench or MySQL CLI
2. Run the schema file:
   ```sql
   source /path/to/EmployeeSalarySystem/database/schema.sql;
   ```
   Or paste the contents into MySQL Workbench and execute.

### Step 4 — Configure database credentials

Edit `src/com/salary/db/DBConnection.java`:
```java
private static final String USER     = "root";      // your MySQL username
private static final String PASSWORD = "";           // your MySQL password
```

### Step 5 — Run the application

1. Right-click `Main.java` → **Run As → Java Application**
2. Default login credentials: `admin` / `admin123`

---

## 🔐 Default Admin Credentials

| Field    | Value       |
|----------|-------------|
| Username | `admin`     |
| Password | `admin123`  |

*(Change these after first login via Signup)*

---

## 🖥️ Application Screenshots Flow

```
Main.java
    └── LoginFrame          ← Auth screen
          ├── SignupFrame   ← New admin registration
          └── DashboardFrame (after login)
                ├── EmployeeManagementFrame  ← Full CRUD
                ├── SalaryManagementFrame    ← Payroll CRUD
                └── SalaryPredictionFrame    ← AI prediction
```

---

## 💰 Salary Calculation Formula

```
Gross Salary = Basic + HRA + DA + TA + Medical + Bonus
Net Salary   = Gross - PF Deduction - Tax Deduction - Other Deductions
```

## 🤖 Salary Prediction Formula

```
Predicted = BaseSalary × ExperienceMultiplier × DepartmentMultiplier

Where:
  ExperienceMultiplier = 1.0 + (experience_years × 0.05)
  DepartmentMultiplier = department-specific factor (1.00 – 1.15)
```

---

## 🗄️ Database Schema

| Table | Purpose |
|-------|---------|
| `admins` | Admin accounts and credentials |
| `departments` | Company departments |
| `employees` | Employee master records |
| `salaries` | Monthly salary records with computed columns |
| `salary_predictions` | Log of all predictions made |
| `v_employee_salary` | View joining employees + salaries |

---

## 🌟 Key Features

- ✅ Secure login/signup with form validation
- ✅ Modern Swing UI with custom UITheme design system
- ✅ Full employee CRUD with department management
- ✅ Salary management with auto-calculation (live update)
- ✅ Indian Rupee (₹) currency formatting
- ✅ Salary prediction with breakdown explanation
- ✅ Prediction history stored in DB
- ✅ Responsive tabbed layouts
- ✅ Table search / filter
- ✅ DB splash screen + connectivity check on startup

---

## 🚀 Enhancement Roadmap

1. **Password hashing** — use BCrypt for production
2. **Pay slip generation** — PDF export with iText/Apache PDFBox
3. **Reports** — monthly payroll report with charts (JFreeChart)
4. **Attendance tracking** — link attendance to salary deduction
5. **Role-based access** — multiple user roles (admin, HR, viewer)
6. **ML Prediction** — integrate Weka or call Python REST API
7. **Email notifications** — notify employees of salary credit
8. **Audit trail** — log all admin actions

---

## 📦 Technologies

| Layer | Technology |
|-------|-----------|
| GUI | Java Swing (custom theming) |
| Language | Java 11+ |
| Database | MySQL 8.0 |
| Connectivity | JDBC (mysql-connector-java) |
| IDE | Eclipse |
| Architecture | Layered (Presentation / Business / DAO / DB) |

---

## 🎓 Academic Use

This project is ideal for:
- 🎓 B.Tech / BCA / MCA final year projects
- 💼 Placement & interview portfolio
- 🏢 Real-world HR system prototype demonstration

---

*Built with ❤️ using Java Swing By Dinesh*
