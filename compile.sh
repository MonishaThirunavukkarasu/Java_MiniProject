#!/bin/bash
echo ""
echo "╔═══════════════════════════════════════════════╗"
echo "║   EXAM PORTAL - COMPILE  (Linux/macOS)        ║"
echo "╚═══════════════════════════════════════════════╝"

mkdir -p out/server

if [ -f "javax.mail.jar" ]; then
  CP=".:javax.mail.jar"
  echo "[OK] javax.mail.jar found - real email will work"
else
  CP="."
  echo "[INFO] javax.mail.jar not found - email simulation mode"
  echo "       Download: https://javaee.github.io/javamail/"
fi

echo ""
echo "Compiling all source files..."
echo ""

javac -cp "$CP" -d out \
  examportal/exception/InvalidMarksException.java \
  examportal/model/GradingPolicy.java \
  examportal/model/Person.java \
  examportal/model/Result.java \
  examportal/model/Student.java \
  examportal/model/Teacher.java \
  examportal/service/LoginService.java \
  examportal/service/ResultService.java \
  examportal/service/PaymentService.java \
  examportal/service/EmailService.java \
  examportal/util/FileManager.java \
  examportal/server/ApiServer.java \
  examportal/main/MainApp.java

if [ $? -eq 0 ]; then
  echo ""
  echo "╔═══════════════════════════════════════════════╗"
  echo "║   COMPILATION SUCCESSFUL!                     ║"
  echo "║   Run:  ./run.sh                              ║"
  echo "╚═══════════════════════════════════════════════╝"
else
  echo ""
  echo "╔═══════════════════════════════════════════════╗"
  echo "║   COMPILATION FAILED - check errors above    ║"
  echo "╚═══════════════════════════════════════════════╝"
fi
