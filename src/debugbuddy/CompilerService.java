package debugbuddy;

import javax.tools.*;
import com.sun.source.tree.*;
import com.sun.source.util.JavacTask;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.*;

/** Compile with the JDK and execute in a separate, time-limited JVM. Not a security sandbox. */
public final class CompilerService {
    public record Issue(String code, String message, long line, long column, boolean runtime) {}
    public record Result(boolean compiled, boolean ran, boolean success, String output, List<Issue> issues) {}
    private record SourceInfo(String file, String main) {}
    private static final int OUTPUT_LIMIT = 65_536;
    private static final String UTF = "UTF-8";
    private static final Pattern EXCEPTION = Pattern.compile("(?m)^Exception in thread \"[^\"]+\" ([\\w.$]+)(?:: (.*))?$");
    private static final Pattern STACK = Pattern.compile("(?m)^\\s*at ([\\w.$]+)\\.[^\\s(]+\\([^():]+:(\\d+)\\)");

    public Result compile(String source, String input, boolean run) {
        if (source == null || source.isBlank()) return fail("buddy.empty", "Enter some Java code first.");
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) return fail("buddy.jdk", "A JDK (17 or later) is required, not a JRE.");
        Path dir = null;
        try {
            dir = Files.createTempDirectory("debugbuddy-");
            Path classes = Files.createDirectory(dir.resolve("classes"));
            SourceInfo info = inspect(compiler, source);
            Path file = dir.resolve(info.file() + ".java");
            Files.writeString(file, source, StandardCharsets.UTF_8);
            DiagnosticCollector<JavaFileObject> collector = new DiagnosticCollector<>();
            boolean ok;
            try (StandardJavaFileManager manager = compiler.getStandardFileManager(collector, Locale.ENGLISH, StandardCharsets.UTF_8)) {
                var options = List.of("-encoding", UTF, "-proc:none", "-classpath", classes.toString(), "-d", classes.toString());
                ok = Boolean.TRUE.equals(compiler.getTask(null, manager, collector, options, null, manager.getJavaFileObjects(file.toFile())).call());
            }
            List<Issue> issues = new ArrayList<>();
            StringBuilder output = new StringBuilder();
            for (var d : collector.getDiagnostics()) {
                String msg = d.getMessage(Locale.ENGLISH);
                if (d.getKind() == Diagnostic.Kind.ERROR) issues.add(new Issue(d.getCode(), msg, d.getLineNumber(), d.getColumnNumber(), false));
                else if (d.getKind() != Diagnostic.Kind.NOTE) output.append(d.getKind()).append(": ").append(msg).append('\n');
            }
            if (!ok) return new Result(false, false, false, output.toString(), List.copyOf(issues));
            if (!run) return new Result(true, false, true, output + "Compilation successful.", List.of());
            if (info.main() == null) return new Result(true, false, false, "Compilation successful.", List.of(new Issue("buddy.main", "No public static void main(String[] args) entry point was found.", -1, -1, true)));
            return execute(dir, classes, info.main(), input, output.toString());
        } catch (Exception e) {
            return fail("buddy.internal", e.getClass().getSimpleName() + ": " + e.getMessage());
        } finally { if (dir != null) deleteTree(dir); }
    }
    private SourceInfo inspect(JavaCompiler c, String source) throws IOException {
        JavaFileObject obj = new SimpleJavaFileObject(java.net.URI.create("string:///Source.java"), JavaFileObject.Kind.SOURCE) {
            @Override public CharSequence getCharContent(boolean ignore) { return source; }
        };
        var dc = new DiagnosticCollector<JavaFileObject>();
        String first = null, pub = null, main = null, pkg = "";
        try (var fm = c.getStandardFileManager(dc, Locale.ENGLISH, StandardCharsets.UTF_8)) {
            JavacTask task = (JavacTask)c.getTask(null, fm, dc, List.of("-proc:none"), null, List.of(obj));
            for (CompilationUnitTree unit : task.parse()) {
                if (unit.getPackageName() != null) pkg = unit.getPackageName() + ".";
                for (Tree t : unit.getTypeDecls()) if (t instanceof ClassTree ct) {
                    String name = ct.getSimpleName().toString();
                    if (name.isBlank() || !SourceVersionName.valid(name)) continue;
                    if (first == null) first = name;
                    if (ct.getModifiers().getFlags().contains(javax.lang.model.element.Modifier.PUBLIC)) pub = name;
                    for (Tree member : ct.getMembers()) if (member instanceof MethodTree m && m.getName().contentEquals("main") && main == null) main = name;
                }
            }
        }
        return new SourceInfo(pub != null ? pub : first != null ? first : "Main", main == null ? null : pkg + main);
    }
    private static class SourceVersionName { static boolean valid(String s) { return javax.lang.model.SourceVersion.isIdentifier(s) && !javax.lang.model.SourceVersion.isKeyword(s); } }
    private Result execute(Path dir, Path classes, String main, String input, String warnings) throws Exception {
        String exe = Path.of(System.getProperty("java.home"), "bin", System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win") ? "java.exe" : "java").toString();
        ProcessBuilder pb = new ProcessBuilder(exe, "-Xmx128m", "-Dfile.encoding=UTF-8", "-cp", classes.toString(), main);
        pb.directory(dir.toFile()); pb.redirectErrorStream(true);
        // Do not pass DebugBuddy configuration and database credentials to student code.
        pb.environment().keySet().removeIf(k -> k.toUpperCase(Locale.ROOT).startsWith("DEBUGBUDDY_"));
        Process p = pb.start();
        ExecutorService io = Executors.newFixedThreadPool(2, r -> { Thread t = new Thread(r,"debugbuddy-io"); t.setDaemon(true); return t; });
        Future<String> reading = io.submit(() -> {
            try (InputStream in = p.getInputStream(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] b = new byte[4096]; int n; boolean capped = false;
                while ((n = in.read(b)) != -1) { int keep = Math.min(n, Math.max(0, OUTPUT_LIMIT-out.size())); out.write(b,0,keep); if(keep<n) capped=true; }
                return out.toString(StandardCharsets.UTF_8) + (capped ? "\n[Output truncated at 64 KiB]" : "");
            }
        });
        io.submit(() -> { try (OutputStream out = p.getOutputStream()) { if (input != null) out.write(input.getBytes(StandardCharsets.UTF_8)); } catch(IOException ignored) {} });
        try {
            boolean finished = p.waitFor(5, TimeUnit.SECONDS);
            if (!finished) stop(p);
            String output;
            try { output = reading.get(2, TimeUnit.SECONDS); } catch (Exception e) { output = "[Output unavailable]"; }
            if (!finished) return new Result(true,true,false,warnings+output,List.of(new Issue("buddy.timeout","Program exceeded the 5-second execution limit.",-1,-1,true)));
            if (p.exitValue() == 0) return new Result(true,true,true,warnings+output,List.of());
            Matcher m = EXCEPTION.matcher(output);
            if (m.find()) {
                String type = m.group(1), msg = m.group(2) == null ? "" : m.group(2);
                long line = -1; Matcher stack = STACK.matcher(output);
                while (stack.find()) { String cls = stack.group(1); if (cls.equals(main) || cls.startsWith(main+"$")) { line = Long.parseLong(stack.group(2)); break; } }
                return new Result(true,true,false,warnings+output,List.of(new Issue(type, type+(msg.isEmpty()?"":": "+msg),line,-1,true)));
            }
            String code = output.contains("Main method not found") || output.contains("main method is not static") ? "buddy.main" : "buddy.exit";
            return new Result(true,true,false,warnings+output,List.of(new Issue(code, "Program exited with status " + p.exitValue() + ". See output.",-1,-1,true)));
        } finally { if(p.isAlive()) stop(p); io.shutdownNow(); }
    }
    private void stop(Process p) { p.descendants().forEach(h -> { try {h.destroyForcibly();} catch(Exception ignored){} }); p.destroyForcibly(); }
    private Result fail(String code,String message){return new Result(false,false,false,"",List.of(new Issue(code,message,-1,-1,false)));}
    private static void deleteTree(Path path) { try(var paths=Files.walk(path)){ paths.sorted(Comparator.reverseOrder()).forEach(p->{try{Files.deleteIfExists(p);}catch(IOException ignored){}}); }catch(IOException ignored){} }
}
