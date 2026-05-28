# Exam Portal — Student Result Management System

A complete Java OOP project with a full-featured web interface.

---

## Project Structure

```
exam-portal-project/
│
├── examportal/
│   ├── exception/
│   │   └── InvalidMarksException.java   — Custom checked exception
│   │
│   ├── model/
│   │   ├── GradingPolicy.java           — Interface (calculateSGPA, calculateGrade)
│   │   ├── Person.java                  — Abstract base class (Abstraction)
│   │   ├── Student.java                 — Extends Person (Inheritance)
│   │   ├── Teacher.java                 — Extends Person (Inheritance)
│   │   └── Result.java                  — Implements GradingPolicy (Interface)
│   │
│   ├── service/
│   │   ├── LoginService.java            — Authentication logic
│   │   ├── ResultService.java           — Marks validation, result generation, stats
│   │   ├── PaymentService.java          — Fee processing (supplementary/revaluation)
│   │   └── EmailService.java            — Email notifications (simulated)
│   │
│   ├── util/
│   │   └── FileManager.java             — Serialization (save/load students, teachers)
│   │
│   └── main/
│       └── MainApp.java                 — Entry point, console menu system
│
├── web/
│   └── index.html                       — Complete web application (open in browser)
│
├── data/                                — Created at runtime (serialized .dat files)
│
├── out/                                 — Created after compilation
│
├── compile.bat   — Windows compile script
├── run.bat       — Windows run script
├── compile.sh    — Linux/Mac compile script
└── run.sh        — Linux/Mac run script
```

---

## OOP Concepts Demonstrated

| Concept        | Where Used                                                  |
|----------------|-------------------------------------------------------------|
| Abstraction    | `Person` abstract class with abstract `display()` method    |
| Encapsulation  | Private fields with getters/setters in all model classes    |
| Inheritance    | `Student` and `Teacher` both extend `Person`                |
| Polymorphism   | `display()` overridden differently in Student and Teacher   |
| Interface      | `GradingPolicy` implemented by `Result`                     |
| Exception      | `InvalidMarksException` (custom checked exception)          |
| Serialization  | `FileManager` persists data using `ObjectOutputStream`      |

---

## How to Run

### Console Application (Java)

**Windows:**
```
compile.bat
run.bat
```

**Linux / Mac:**
```bash
chmod +x compile.sh run.sh
./compile.sh
./run.sh
```

**Requirements:** Java 11 or higher. Check with `java -version`.

### Web Application

Open `web/index.html` directly in any modern browser. No server needed.

---

## Console Application Flow

```
MAIN MENU
  1. Student Register    — Enter ID, name, email, enrollment, dept, password
  2. Student Login       — Login with ID + password, then:
        > View Report Card
        > Apply for Supplementary Exam (FAIL students only, Rs.500)
        > Apply for Revaluation (Rs.200)
  3. Teacher Register    — Enter ID, name, email, subject, dept, qualification, password
  4. Teacher Login       — Login with ID + password, then:
        > Enter Student Marks (validates 0-100, throws InvalidMarksException)
        > Generate Results for All Students (calculates SGPA, grade, sends email)
        > View All Students (table view)
        > View Class Statistics (avg SGPA, pass %, rankings)
  5. View Fee Structure
  6. Exit (saves all data to data/)
```

---

## Grading Scale

| Average Marks | Grade | Status |
|---------------|-------|--------|
| >= 90         | A     | PASS   |
| >= 75         | B     | PASS   |
| >= 60         | C     | PASS   |
| >= 50         | D     | PASS   |
| < 50          | F     | FAIL   |

---

## Web Application Features

- Student and teacher registration with full form validation
- Login with localStorage persistence (data survives page refresh)
- Student dashboard: SGPA, grade, status, subject-wise marks table
- Teacher dashboard: view all students, enter marks, generate results, class statistics
- Supplementary exam application (Rs.500, FAIL students only)
- Paper revaluation request (Rs.200)
- Toast notifications, animated modals, responsive design
- No external dependencies — works offline
