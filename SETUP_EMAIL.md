# 📧 Real Email Notification Setup

## How It Works
When a teacher clicks **"Generate & Publish Results"**, the Java backend calls
`EmailService.sendResultNotification()` for each student — sending a personalised
email with their SGPA, grade, subject-wise marks, and pass/fail status.

The same service sends confirmation emails for supplementary exam applications
and paper revaluation requests.

---

## Quick Start (Gmail SMTP)

### Step 1 — Get a Gmail App Password
1. Go to [Google Account → Security](https://myaccount.google.com/security)
2. Enable **2-Step Verification**
3. Go to **App Passwords** → Select "Mail" + "Windows Computer"
4. Copy the **16-character password** (e.g. `abcd efgh ijkl mnop`)

### Step 2 — Set Environment Variables

**Windows (Command Prompt)**
```
set SMTP_EMAIL=your.gmail@gmail.com
set SMTP_PASSWORD=abcdefghijklmnop
```

**Linux / macOS (Terminal)**
```
export SMTP_EMAIL=your.gmail@gmail.com
export SMTP_PASSWORD=abcdefghijklmnop
```

### Step 3 — Download javax.mail.jar
Download from: https://javaee.github.io/javamail/
OR use Maven: `com.sun.mail:javax.mail:1.6.2`

Place `javax.mail.jar` in the project root folder.

### Step 4 — Compile & Run with Mail Jar

**Windows:**
```
javac -cp .;javax.mail.jar -d out examportal\service\EmailService.java ...
java  -cp .;javax.mail.jar;out main.MainApp
```

**Linux / macOS:**
```
javac -cp .:javax.mail.jar -d out examportal/service/EmailService.java ...
java  -cp .:javax.mail.jar:out main.MainApp
```

---

## Fallback Mode (No Setup Needed)
If `SMTP_PASSWORD` is not set or `javax.mail.jar` is missing, EmailService
automatically falls back to **console simulation mode** — printing a formatted
email preview to stdout. Perfect for development and demos.

---

## What Gets Sent

| Trigger | Email Subject |
|---------|--------------|
| Teacher publishes results | "Your Exam Results Are Published — `<enrollment>`" |
| Student applies supplementary | "Supplementary Exam Application Confirmed" |
| Student applies revaluation | "Revaluation Request Submitted Successfully" |

Each email includes:
- Student name & enrollment
- SGPA & grade
- Subject-wise marks table
- Pass/Fail status + next steps
- Support contact information
