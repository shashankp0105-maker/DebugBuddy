# DebugBuddy 5.0 — Release candidate guide

## Updating an existing installation (4.x)

Close DebugBuddy. Extract the entire update ZIP to a separate folder. Open PowerShell in the existing DebugBuddy project directory (the one containing `BUILD_WINDOWS.bat`). Execute the extracted `INSTALL_UPDATE.bat` by its full path while the current directory remains the existing project. It backs up the old JAR, affected Java source files, tests, launcher files and documentation in a `release-backup-v50-*` directory. If a copy fails, stop and use the backup to restore the affected files. Then run `BUILD_WINDOWS.bat`. Launch with `LAUNCH_DEBUGBUDDY.bat` or the existing desktop shortcut.

The installer does not touch `lib`, the saved DPAPI settings, local history, achievements or the PostgreSQL database. The new welcome page appears once per Windows user and can always be reopened via Start & demo. The release is a Java JAR and Windows script package, not a native EXE installer.

## Faculty demonstration

1. Start & demo > Run system health check. Verify Java, Python, GCC and optional PostgreSQL/Ollama.
2. Select Java on the guide and click Load faculty demo. Confirm the draft replacement and separate Faculty demo profile. Run the broken program; show the compiler error, funny analogy and memory trick.
3. Open Smart fix; show the before/after comparison, verify and apply, run again. Explain that build checks alone cannot guarantee correct behavior.
4. Switch to Python and C from the top selector. Load a broken example and run it; repeat the fix workflow.
5. Select Ask local AI, choose whether to include source, and review unverified output. If Ollama is unavailable, rule-based guidance still works.
6. Load a mission from Learning Arena and correct it. Check the mission to earn first-pass XP; replay to demonstrate duplicate prevention.
7. Open Learning Insights, choose a language, export CSV and save the printable HTML learning report. Use Ctrl+P in a browser to save as PDF if desired.
8. Switch profile back to Student. Demo records remain under Faculty demo; no history is automatically erased.

## Windows acceptance checklist (not performed by the Linux release tests)

- Rebuild without compiler errors; launch from existing desktop shortcut without manual environment variables.
- Verify PostgreSQL status and AI status. Test health probes and confirm saved settings still work after restarting Windows.
- Run and fix sample errors for all three languages. Check expected output and error line. Check Kannada font, voice, and meme display.
- Verify source drafts and stdin survive language switching while the application remains open. Confirm mission reset behavior when switching Python/C.
- Test AI generation, cancellation, and incorrect-suggestion handling on your local model.
- Complete a new mission for each language and verify that first-pass XP persists and no duplicate XP is added.
- Check filtered reports and actual exported files; verify PostgreSQL history via psql. Check that prior local achievements remain intact.
- Check desktop shortcut and guide; complete any pending faculty verification before claiming full validation.

## VS Code diagnostics

Open the inner project folder, not its parent. Backup directories can contain duplicate Java classes; retain backups outside the active workspace or configure Java source paths to `src` only. The actual build script compiles `src/debugbuddy/*.java`; editor warnings alone do not establish build failure. Inspect specific remaining diagnostics rather than deleting backups blindly.
