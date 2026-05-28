# ▶️ HOW TO RUN — EduPortal Exam Management System

## ─────────────────────────────────────────
## WINDOWS (Command Prompt / PowerShell)
## ─────────────────────────────────────────

### Step 1 — Make sure Java is installed
```
java -version
javac -version
```
If not installed → Download from: https://www.oracle.com/java/technologies/downloads/

### Step 2 — Open Command Prompt in project folder
Right-click the `enhanced-exam-portal` folder → "Open in Terminal"
OR:
```
cd path\to\enhanced-exam-portal
```

### Step 3 — Compile
```
compile.bat
```

### Step 4 — Run (Console App)
```
run.bat
```

### Step 5 — Open the Web UI (in browser)
Open the file `web/index.html` directly in Chrome/Edge/Firefox.
(Just double-click it, or drag it into your browser)

---

## ─────────────────────────────────────────
## LINUX / macOS (Terminal)
## ─────────────────────────────────────────

### Step 1 — Make sure Java is installed
```bash
java -version
javac -version
```
Install if missing:
  Ubuntu/Debian:  sudo apt install default-jdk
  macOS:          brew install openjdk

### Step 2 — Navigate to project folder
```bash
cd path/to/enhanced-exam-portal
```

### Step 3 — Make scripts executable
```bash
chmod +x compile.sh run.sh
```

### Step 4 — Compile
```bash
./compile.sh
```

### Step 5 — Run (Console App)
```bash
./run.sh
```

### Step 6 — Open the Web UI (in browser)
```bash
# macOS
open web/index.html

# Linux
xdg-open web/index.html
```
Or just double-click `web/index.html` in the file manager.

---

## ─────────────────────────────────────────
## ENABLE REAL EMAIL (Optional)
## ─────────────────────────────────────────

### Step 1 — Get Gmail App Password
1. Go to → https://myaccount.google.com/security
2. Enable 2-Step Verification
3. App Passwords → Select "Mail" + device
4. Copy the 16-character password

### Step 2 — Download javax.mail.jar
Download from: https://javaee.github.io/javamail/
Place `javax.mail.jar` in the `enhanced-exam-portal/` folder (same level as compile.bat)

### Step 3 — Set credentials BEFORE running

Windows:
```
set SMTP_EMAIL=you@gmail.com
set SMTP_PASSWORD=abcdefghijklmnop
run.bat
```

Linux/macOS:
```bash
export SMTP_EMAIL=you@gmail.com
export SMTP_PASSWORD=abcdefghijklmnop
./run.sh
```

---

## ─────────────────────────────────────────
## DEMO CREDENTIALS (Web UI)
## ─────────────────────────────────────────

Teacher Login:   ID = 101    Password = teacher123
Student Logins:  ID = 201    Password = student123
                 ID = 202    Password = student123
                 ID = 203    Password = student123

Demo students already have marks entered.
Log in as Teacher → click "Publish All Results" to see email notifications!

---

## PROJECT STRUCTURE

```
enhanced-exam-portal/
├── compile.bat          ← Windows compile script
├── compile.sh           ← Linux/Mac compile script
├── run.bat              ← Windows run script
├── run.sh               ← Linux/Mac run script
├── HOW_TO_RUN.md        ← This file
├── SETUP_EMAIL.md       ← Detailed email setup guide
├── web/
│   └── index.html       ← Web UI (open in browser)
├── examportal/
│   ├── main/MainApp.java
│   ├── model/           ← Person, Student, Teacher, Result, GradingPolicy
│   ├── service/         ← EmailService, ResultService, LoginService, PaymentService
│   ├── exception/       ← InvalidMarksException
│   └── util/            ← FileManager
├── out/                 ← Compiled .class files (auto-generated)
└── data/                ← Serialized student/teacher data (auto-generated)
```
