package debugbuddy;

import java.util.Optional;

/** Conservative, source-linked repair proposals. Never modifies or executes source. */
public final class SmartFix {
    private SmartFix() {}
    public record Proposal(String source, String explanation) {}

    public static Optional<Proposal> suggest(String source, CompilerService.Issue issue) {
        if (source == null || issue == null || issue.runtime() ||
            !issue.code().equals("compiler.err.expected") || !issue.message().contains("';' expected") ||
            issue.line() < 1 || issue.column() < 1) return Optional.empty();
        // javac reports a one-based position just after the token requiring a semicolon.
        int start = 0;
        for (long line = 1; line < issue.line(); line++) {
            int next = source.indexOf('\n', start);
            if (next < 0) return Optional.empty();
            start = next + 1;
        }
        int end = source.indexOf('\n', start);
        if (end < 0) end = source.length();
        long position = start + issue.column() - 1;
        if (position <= start || position > end) return Optional.empty();
        int pos = (int)position;
        if (source.charAt(pos - 1) == ';') return Optional.empty();
        return Optional.of(new Proposal(source.substring(0, pos) + ";" + source.substring(pos),
            "Insert a semicolon at the compiler's reported position. A semicolon terminates many Java statements. Review the change, then verify it with javac."));
    }

    public static String verificationText(CompilerService.Result r) {
        if (r.compiled() && r.success()) return "COMPILE CHECK PASSED — code was not executed. Runtime behavior and intended output are not verified.";
        StringBuilder text = new StringBuilder("COMPILE CHECK FAILED — edit the proposed code and verify again.");
        for (var i : r.issues()) text.append("\n").append(i.line() > 0 ? "Line " + i.line() + ": " : "").append(i.message());
        return text.toString();
    }
}
