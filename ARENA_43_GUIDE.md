# DebugBuddy 4.3 — Multi-Language Learning Arena

Cumulative patch for existing 4.0, 4.1 or 4.2 installations. Close DebugBuddy. Run INSTALL_UPDATE.bat from the existing project directory, then BUILD_WINDOWS.bat and LAUNCH_DEBUGBUDDY.bat. Installer backs up affected sources, tests and the JAR.

Open Learning arena and select one of 24 exercises (8 per language). Load into code lab routes Java tasks to Code studio and Python/C tasks to Python / C studio. Fix the code and press Check challenge (Java) or Check mission (Python/C). Ordinary Run does not award XP. Mission checking uses supplied input and exact output comparison after normalizing line endings and trimming surrounding whitespace. Failed checks or replaying a completed task cannot grant extra XP. Existing Java mission names and local progress keys are unchanged.

100 XP per first pass; 200 XP per level increment, starting at level 1. Maximum 2400 XP, level 13. Existing general badges remain; finishing each language earns its Champion badge; all 24 unlock Arena Champion. Coverage is now out of 24, so existing progress percentage will decrease without losing XP. Recommendations use matching language-prefixed concepts in stored errors.

Progress is per local profile, not stored in PostgreSQL. History remains on the previously configured backend. No database schema changes. Exercises test fixed supplied inputs/outputs, not proof of mastery; hardcoded output may pass. Some correct C programs with compiler warnings may fail exact output comparison. Use trusted single-file lab code only: subprocess limits are not a sandbox. Windows installer, live PostgreSQL and Ollama were not tested here.
