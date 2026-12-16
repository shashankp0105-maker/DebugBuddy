# DebugBuddy 5.0

**Laugh. Learn. Debug. Repeat.**

A Java Swing desktop learning assistant for Java, Python and C labs. It uses actual local compiler/interpreter diagnostics, contextual humor, optional local AI and 24 debugging missions to teach students why their programs fail and how to fix them.

## Start on Windows

1. Install a full JDK 17+ (21 recommended), Python 3 and GCC (MSYS2 UCRT64 is one option). Verify `java -version`, `javac -version`, `python --version`, `gcc --version` in PowerShell. Python and GCC are optional if you only study Java.
2. Open the folder containing `BUILD_WINDOWS.bat` in VS Code, then run `./BUILD_WINDOWS.bat` in PowerShell (or double-click it in Explorer).
3. For offline operation, run `./SETUP_WINDOWS.bat` and select local file storage. For PostgreSQL, create the dedicated `debugbuddy` database and `debugbuddy_user` owner, and place an official PostgreSQL JDBC JAR in `lib/`. Use setup option 1, enter the database password, and optionally remember it with Windows DPAPI. See RELEASE_GUIDE.md for details. Existing users can skip setup if their settings already work.
4. Optional AI: install Ollama, download `qwen2.5-coder:1.5b` with `ollama pull qwen2.5-coder:1.5b`, and start the local Ollama application. Use another compatible local model if desired. No API key is needed.
5. Run `./LAUNCH_DEBUGBUDDY.bat`. Use `./CREATE_SHORTCUT.bat` to create a desktop shortcut. Use `./SYSTEM_HEALTH.bat` or the in-app Start & demo page to inspect the tool and connection status.

PowerShell also accepts `.\BUILD_WINDOWS.bat` and `.\LAUNCH_DEBUGBUDDY.bat`. On Linux/macOS use `sh build.sh` and `sh start.sh`; external tools and optional database environment variables must be set up separately.

## Main features

- One Code Studio entry and Java / Python / C selector; each language retains its in-session source draft and stdin. Switching between Python and C clears the previous result and active mission. Drafts are not saved on exit.
- Real Java compilation (`javax.tools`), CPython syntax checking and execution, GCC C17 build and execution. Actual diagnostics, rule-based explanations, error highlighting, syntax coloring and animated mascot.
- Roast, Beginner, Professor, Kannada and Hint modes; curated jokes and text-based Meme Cards; optional OS voice output.
- Smart Fix: review an editable proposed correction, verify syntax/build, explicitly apply or undo. Automatic rule repairs cover selected common errors; local AI or manual editing is available for other errors.
- Optional code-aware Ollama explanations and corrections. AI may be wrong; verify output. Java includes session caching and length controls; Python/C stream responses and support cancellation through their existing assistant.
- Learning Arena: 8 missions per language, 100 XP for each first pass, up to 2,400 XP, local profile-based progress and badges.
- Learning Insights: language and date filters, error trends, concept analysis, personalized practice recommendations, CSV and printable HTML reports.
- Start & demo: guided onboarding, optional live system health checks and explicit loading of a broken example in the separate `Faculty demo` profile. This profile is a label, not a secure account; its later execution records are stored in the configured history backend. No automatic execution.

## Architecture

```text
Java Swing UI / language selector
  |-- Java: CompilerService / ErrorEngine
  |-- Python / C: MultiCompiler / MultiRules
  |-- Humor, Smart Fix, local Ollama (optional)
  |-- HistoryStore -> local file or PostgreSQL / JDBC
  |-- ProgressStore -> local achievements
  `-- LearningAnalytics -> filtered charts and exports
```

## Data and security

Settings are stored outside the project, in Windows `%LOCALAPPDATA%\DebugBuddy\settings.json`; saved passwords use Windows account-bound DPAPI. Local history and progress live under the user's `.debugbuddy` directory. PostgreSQL history and local XP are separate. `IMPORT_LOCAL_HISTORY.bat` is optional and requires confirmation. The installer does not migrate, delete or overwrite these records.

Run **only trusted lab code**. Local code runs with your account's permissions; process time and output limits are not a security sandbox. Do not expose this tool as a public compiler service. Do not paste secrets into source or AI requests. Successful compilation does not prove logical correctness. Mission validation uses expected output and is not a formal mastery assessment. C runtime failures may lack precise source locations. Kannada voice and rendering depend on system support. No native installer or bundled JDK/Python/GCC/Ollama/JDBC driver is included in the clean source package.

## Testing

Run `TEST_WINDOWS.bat` for the original smoke suite, or compile the included tests with the JDK. See `RELEASE_50_TEST_RESULTS.txt` for the tests actually run for this release candidate, and `FINAL_50_GUIDE.md` for the Windows acceptance checklist. Live Windows, PostgreSQL and Ollama acceptance tests must be completed on the target machine.
