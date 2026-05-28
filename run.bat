@echo off
echo.
echo =====================================================
echo   EXAM PORTAL - STARTING
echo =====================================================
echo   Browser : http://localhost:8080
echo   Terminal: use the menu below
echo =====================================================
echo.

REM -------------------------------------------------------
REM  REAL EMAIL SETUP (uncomment and fill in to send real emails)
REM -------------------------------------------------------
REM  STEP 1: Download javax.mail.jar and place it in THIS folder
REM          Run this in PowerShell:
REM          Invoke-WebRequest -Uri "https://github.com/javaee/javamail/releases/download/JAVAMAIL-1_6_2/javax.mail.jar" -OutFile "javax.mail.jar"
REM
REM  STEP 2: Get Gmail App Password:
REM          Google Account > Security > 2-Step Verification > App Passwords
REM          Generate for "Mail" - copy the 16-char password
REM
REM  STEP 3: Fill in below and uncomment (remove the REM):
REM  set SMTP_EMAIL=nsaishwarya777@gmail.com
REM  set SMTP_PASSWORD=fcpx layu efow kcev

REM -------------------------------------------------------

if exist "javax.mail.jar" (
    set CP=.;javax.mail.jar;activation.jar;out
) else (
    set CP=.;out
)

java -cp "%CP%" main.MainApp
pause
