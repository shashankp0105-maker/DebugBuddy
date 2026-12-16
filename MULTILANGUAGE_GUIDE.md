# DebugBuddy 4.0 preview — Python and C workspace

This incremental source update is for the installed DebugBuddy 3.0 release candidate. It keeps the Java Code Studio unchanged in purpose and adds `06 Python / C studio`, with an independent language selector and drafts. Existing saved Windows launcher settings, JDK, JDBC driver, PostgreSQL schema, local history, and XP data are not modified by installation.

## Windows installation

Close DebugBuddy. In the existing project directory (contains BUILD_WINDOWS.bat and LAUNCH_DEBUGBUDDY.bat), extract the complete ZIP to a temporary folder and invoke its INSTALL_UPDATE.bat while keeping the project as the current directory. Run BUILD_WINDOWS.bat, then LAUNCH_DEBUGBUDDY.bat. The existing desktop shortcut also opens the rebuilt JAR. The update backs up replaced files and the existing JAR. If rolling back, restore the saved Main.java and ReleaseTools.java and JAR, and remove newly added MultiCompiler.java, MultiRules.java and MultiPanel.java from src/debugbuddy.

## Required tools

* Java: existing JDK 17 or newer.
* Python: CPython 3, available as `python` on Windows (`python3` on Linux).
* C: GCC with C17 support and a working linker, available as `gcc` on PATH. The C workspace requires a real Windows GCC toolchain on Windows, not only an IDE extension.
* Use `python --version` and `gcc --version`, or Check tools in the new workspace. Java remains usable if either tool is missing. If an executable is installed outside PATH, optionally set DEBUGBUDDY_PYTHON or DEBUGBUDDY_GCC to its full executable path before launching; no arguments are accepted in these variables.

## Demonstration

Choose 06 Python / C studio. Select Python; the broken example has an indentation error. Click Run / build & run. Correct indentation and run again. Select C; the example has a missing semicolon. Correct it and run again. Input (stdin) accepts all input before execution. Check only performs Python syntax checking or a C build, not program execution. Read the Buddy explains and Original diagnostic tabs. Ask local AI sends either a diagnostic or a source excerpt to Ollama on localhost, streams the response, and allows cancellation. Never include secrets. AI output is a suggestion. Errors are stored using the same history store and current profile, with Python: or C: category and concept prefixes. Learning Insights aggregates these records, with no schema change. The System Health script now also probes optional tool versions.

## Scope and limitations

This preview provides single-file Python and C checking and execution, language-specific curated explanations for common errors, source-line highlighting when a tool provides a location, original diagnostics, examples, hints, memory tricks, four English modes, mascot reactions, optional speech and local streaming AI, and shared history. It does not yet provide Python/C Smart Fix, full syntax coloring, Kannada mode, meme cards, randomized jokes, file import/export, response caching, separate analytics filters or new XP missions. The original Java features remain. Python/C examples are illustrative, not compiler-verified automatic corrections. C undefined behavior can silently produce incorrect results; a nonzero exit may be intentional, and a native crash generally has no source line. Python syntax checking is not a static type checker. Programs run with your account privileges, in temporary directories with bounded output and time limits (25s check/build, 5s execution); not a security sandbox. Run only trusted lab code, not arbitrary third-party code. No software installations are performed by this update. Tested on Linux with OpenJDK 21, Python 3.13 and GCC 14; live Windows, PostgreSQL and Ollama checks for the new workspace are pending.
