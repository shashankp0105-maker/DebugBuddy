# DebugBuddy 4.4 — Multi-language Learning Insights

Cumulative source update for an existing DebugBuddy 4.0–4.3 installation. Close the application, extract the entire ZIP, and run INSTALL_UPDATE.bat from the existing project directory (not the extracted update directory). The installer backs up replaced source files, tests and JAR. Run BUILD_WINDOWS.bat, then LAUNCH_DEBUGBUDDY.bat. The database, launcher configuration and local mission progress are not modified.

## Learning Insights
- Select All languages, Java, Python or C, alongside All time, Last 7 days or Last 30 days.
- Error counts, repeated encounters, concept rankings, trends and suggested missions reflect the selected language and date range.
- The language comparison chart covers all three languages in the selected date range; the track progress strip is always all-time. XP/mission counts on the metric card are scoped to the selected language; the displayed overall level is across all tracks.
- Save learning report exports a filtered printable HTML report. Export CSV includes a language column; raw diagnostic messages and source code are excluded from both exports. Open the HTML in a browser and print to PDF if needed.
- Recommendations prioritize concepts from the selected language and suggest an unfinished mission in that language even if there is no error history. Open Learning arena opens the arena; choose the suggested mission there.

## Limitations
Historical Java entries are unprefixed; Python and C are identified by their existing category/concept prefixes. This avoids changing the database schema. Untagged historical records are assumed Java. Analytics count diagnostics, not failed runs or a success rate. XP is stored locally and represents completed missions, not demonstrated mastery. Reports are HTML rather than native PDF. Java, Python and C execution is not a security sandbox; use trusted lab programs only.

## Verification
Full Java source and test compilation succeeded on Linux with JDK 21. New language analytics (14 checks), existing analytics (14 checks), existing progress (21 checks), and two GUI checks passed. Windows installer/launcher, live PostgreSQL and Ollama have not been exercised for this update. Other regression suites were not rerun for this update. See insights44-test-results.txt.
