@echo off
setlocal
cd /d "%~dp0"
if not exist reports mkdir reports
set REPORT=%CD%\reports\test-report.txt
echo SARAA FULL TEST REPORT > "%REPORT%"
echo Date: %DATE% %TIME% >> "%REPORT%"
echo. >> "%REPORT%"

echo [1/4] Checking Java...
java -version >> "%REPORT%" 2>&1
if errorlevel 1 (
  echo JAVA: NOT AVAILABLE >> "%REPORT%"
) else (
  echo JAVA: detected >> "%REPORT%"
)

echo. >> "%REPORT%"
echo [2/4] Running backend tests...
if exist "gradlew.bat" (
  call gradlew.bat test >> "%REPORT%" 2>&1
  if errorlevel 1 (echo GRADLE TESTS: FAILED >> "%REPORT%") else (echo GRADLE TESTS: PASSED >> "%REPORT%")
) else if exist "mvnw.cmd" (
  call mvnw.cmd test >> "%REPORT%" 2>&1
  if errorlevel 1 (echo MAVEN TESTS: FAILED >> "%REPORT%") else (echo MAVEN TESTS: PASSED >> "%REPORT%")
) else (
  echo BACKEND TESTS: NOT RUN - no Gradle/Maven wrapper found >> "%REPORT%"
)

echo. >> "%REPORT%"
echo [3/4] Checking Playwright...
where node >nul 2>nul
if errorlevel 1 (
  echo PLAYWRIGHT: NOT RUN - Node.js not installed >> "%REPORT%"
) else if exist "node_modules\.bin\playwright.cmd" (
  call npx playwright test tests/smoke.spec.js >> "%REPORT%" 2>&1
  if errorlevel 1 (echo PLAYWRIGHT: FAILED OR NEEDS CONFIGURATION >> "%REPORT%") else (echo PLAYWRIGHT: PASSED >> "%REPORT%")
) else (
  echo PLAYWRIGHT: NOT RUN - install with: npm install -D @playwright/test ^&^& npx playwright install chromium >> "%REPORT%"
)

echo. >> "%REPORT%"
echo [4/4] Database check...
echo DATABASE: NOT RUN - configure project-specific JDBC credentials and safe test database before integration testing >> "%REPORT%"
echo. >> "%REPORT%"
echo Finished. Review reports\test-report.txt
type "%REPORT%"
pause
