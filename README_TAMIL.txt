SARAA AI FULL TESTING KIT (Starter)
====================================

IMPORTANT:
இந்த ZIP ஒரு starter testing kit. உங்களுடைய actual Saraa project ZIP இன்னும் கிடைக்கவில்லை.
அதனால் உங்கள் project-இன் login URL, API endpoints, database tables போன்றவற்றை
தானாக ஊகிக்கவில்லை. Project ZIP கிடைத்தால் இதை அதற்கேற்ப customize செய்யலாம்.

எப்படி பயன்படுத்துவது:
1. இந்த ZIP-ஐ extract செய்யவும்.
2. இந்த testing kit files-ஐ உங்கள் Saraa project root folder-க்கு copy செய்யவும்.
   (gradlew / build.gradle இருக்கும் folder தான் project root.)
3. Windows-ல் run-all-tests.bat double-click செய்யவும்.
4. reports folder-ல் test-report.txt உருவாகும்.

தேவையானவை:
- Java 17 (Spring Boot backend tests-க்கு)
- Node.js + npm (browser test-களுக்கு)
- உங்கள் project-இன் MySQL database இயங்கிக் கொண்டிருக்க வேண்டும்.
- Playwright browser முதல் முறை மட்டும் install செய்ய வேண்டியிருக்கலாம்.

இந்த kit என்ன செய்கிறது:
- Gradle wrapper இருந்தால் ./gradlew test இயக்கும்.
- Maven wrapper இருந்தால் mvnw test இயக்கும்.
- Playwright ஏற்கனவே project-ல் install செய்யப்பட்டிருந்தால் browser smoke test ஓடும்.
- Tools/dependencies இல்லாவிட்டால் அதை report-ல் NOT RUN என்று குறிப்பிடும்.
- AI bug explanation தானாக இயங்காது; அதற்கு தனி AI provider/API key மற்றும் project-specific setup தேவை.

குறிப்பு:
இந்த starter kit எந்த test-மும் PASS என்று போலியாகக் காட்டாது.
Test ஓடாதவை NOT RUN என்று report செய்யப்படும்.
Production database-ல் destructive tests இயக்க வேண்டாம்.
