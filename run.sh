#!/bin/bash
echo ""
echo "╔═══════════════════════════════════════════════╗"
echo "║   EXAM PORTAL - STARTING                      ║"
echo "╠═══════════════════════════════════════════════╣"
echo "║   Browser : http://localhost:8080             ║"
echo "║   Terminal: use the menu below                ║"
echo "╚═══════════════════════════════════════════════╝"
echo ""

if [ -f "javax.mail.jar" ]; then
  CP=".:javax.mail.jar:out"
else
  CP=".:out"
fi

# --- REAL EMAIL SETUP ---
# Uncomment and fill these in to send real emails:
# export SMTP_EMAIL=you@gmail.com
# export SMTP_PASSWORD=your-16-char-app-password
# ------------------------

java -cp "$CP" main.MainApp
