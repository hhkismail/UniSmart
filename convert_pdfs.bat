@echo off
echo Converting existing PDFs to RAG documents...
echo.

cd /d "%~dp0"
mvn compile exec:java -Dexec.mainClass="groupassignment.unismart.ConvertExistingPdfs" -Dexec.classpathScope=compile

pause

