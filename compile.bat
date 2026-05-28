@echo off
echo.
echo ╔═══════════════════════════════════════════════╗
echo ║   EXAM PORTAL - COMPILE  (Windows)            ║
echo ╚═══════════════════════════════════════════════╝

if not exist "out"        mkdir out
if not exist "out\server" mkdir out\server

if exist "javax.mail.jar" (
    set CP=.;javax.mail.jar
    echo [OK] javax.mail.jar found - real email will work
) else (
    set CP=.
    echo [INFO] javax.mail.jar not found - email simulation mode
    echo        Download: https://javaee.github.io/javamail/
    echo        Place javax.mail.jar in this folder for real emails
)

echo.
echo Compiling all source files...
echo.

javac -cp "%CP%" -d out ^
  examportal\exception\InvalidMarksException.java ^
  examportal\model\GradingPolicy.java ^
  examportal\model\Person.java ^
  examportal\model\Result.java ^
  examportal\model\Student.java ^
  examportal\model\Teacher.java ^
  examportal\service\LoginService.java ^
  examportal\service\ResultService.java ^
  examportal\service\PaymentService.java ^
  examportal\service\EmailService.java ^
  examportal\util\FileManager.java ^
  examportal\server\ApiServer.java ^
  examportal\main\MainApp.java

if %ERRORLEVEL% == 0 (
    echo.
    echo ╔═══════════════════════════════════════════════╗
    echo ║   COMPILATION SUCCESSFUL!                     ║
    echo ║   Run:  run.bat                               ║
    echo ╚═══════════════════════════════════════════════╝
) else (
    echo.
    echo ╔═══════════════════════════════════════════════╗
    echo ║   COMPILATION FAILED - check errors above    ║
    echo ╚═══════════════════════════════════════════════╝
)
pause
