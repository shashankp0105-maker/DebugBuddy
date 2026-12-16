# DebugBuddy 3.0 — Release candidate

Laugh. Learn. Debug. A Java Swing learning assistant for trusted, single-file lab programs.

## Windows setup
1. Keep your current project and JDBC driver. Close all DebugBuddy windows. Install the cumulative update from the project directory, then run BUILD_WINDOWS.bat.
2. Run SETUP_WINDOWS.bat. Choose 1 for your existing local PostgreSQL database (`debugbuddy`, `debugbuddy_user`, port 5432), enter the correct password, and keep the default Ollama model. The script tests the database via JDBC before saving. Optionally remember the password. Choose 2 for offline local storage.
3. Run LAUNCH_DEBUGBUDDY.bat. This is the new normal launcher. CREATE_SHORTCUT.bat creates a desktop shortcut; moving the project requires recreating it. The old START_WINDOWS.bat remains available for manual environment configuration.
4. Run SYSTEM_HEALTH.bat to check JDK/compiler, JDBC connectivity and Ollama server availability. An online Ollama server does not guarantee model availability or correct AI output; use `ollama list` and the app's AI panel to test the model.

## Credentials and data
Settings are outside the repository in `%LOCALAPPDATA%\DebugBuddy\settings.json`. On Windows PowerShell, ConvertFrom-SecureString without a supplied key uses DPAPI, which binds decryption to the Windows account/computer. If remembering is declined, the launcher prompts each session. This protects a password at rest, not against malicious software running as the same user. The launched JVM receives the password via its process environment; student subprocesses do not directly inherit DEBUGBUDDY_* variables. The launcher is not a sandbox. The batch wrappers select a process-only PowerShell execution policy to run the included script; no system policy is changed. Review the script before running. Do not commit settings, local history, backups or passwords.

## Optional migration
Close other instances, select PostgreSQL in setup, then run IMPORT_LOCAL_HISTORY.bat. Type IMPORT only if you want to copy all local profiles and recorded diagnostic messages to your existing PostgreSQL database. The operation retains the local file, uses a transaction and avoids importing exact records already present (including duplicate multiplicities). It does not merge XP/badges, which remain local. Back up the database and `%USERPROFILE%\.debugbuddy` before migration. Actual PostgreSQL import must be tested on Windows; do not run it just to demonstrate the application unless you want this data copied.

## Faculty demo (5 minutes)
1. In Code studio, compile the default missing-semicolon example. Show the original compiler diagnostic, line highlight, roast and meme card.
2. Click Smart fix, review the candidate, verify, apply and run. Explain that compilation is not proof of correct logic.
3. Load the array error example. Demonstrate Ask local AI with Include code, then show the rule-based fallback and Stop AI. Only use trusted, non-secret code.
4. In Learning arena, complete an unfinished mission; show XP, badge and recommendation.
5. Open Learning insights, choose a filter, export CSV and save the HTML learning report. Preview it in a browser.
6. Show PostgreSQL/JDBC and AI indicators. Explain local profiles are not login accounts, XP is local and mission coverage is not mastery.

## Known limits
Run trusted local lab code only; subprocess restrictions are not a security sandbox. Java 17+ JDK required. PostgreSQL and Ollama are optional external dependencies; no bundled Windows JDK, native EXE or MSI. The launcher, shortcut, DPAPI and actual database migration require Windows validation. No in-app settings screen, splash animation or automated onboarding in this release candidate. The above guide is manual onboarding/demo. GitHub publication and faculty sign-off are still pending. The included tests cover Java behavior; they do not establish real-world AI correctness.
