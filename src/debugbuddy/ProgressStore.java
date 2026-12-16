package debugbuddy;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

/** Local, per-profile practice achievements. Never changes the error-history database. */
public final class ProgressStore {
    public static final int XP_PER_MISSION = 100, XP_PER_LEVEL = 200;
    private static final List<List<String>> CONCEPTS = List.of(
        List.of("Statement syntax"), List.of("Declaration and scope"), List.of("Data types"),
        List.of("Array indexing"), List.of("Object references"), List.of("Recursion"),
        List.of("Scanner and input", "Data types"), List.of("Methods and return values"),
        List.of("Python: Blocks"), List.of("Python: Syntax"), List.of("Python: Names and scope"), List.of("Python: Indexing"), List.of("Python: Arithmetic"), List.of("Python: Data types"), List.of("Python: Modules"), List.of("Python: Data types"), List.of("C: Statement syntax"), List.of("C: Headers"), List.of("C: Names and scope"), List.of("C: Linking"), List.of("C: Headers"), List.of("C: Syntax / build"), List.of("C: Loops and input"), List.of("C: Loops and input"));
    private final Path directory;
    public ProgressStore(Path directory) { this.directory = directory; }
    public static ProgressStore open() { return new ProgressStore(Path.of(System.getProperty("user.home"), ".debugbuddy", "progress")); }
    public record Snapshot(Set<String> completed) {
        public Snapshot { completed = Set.copyOf(completed); }
        public int count() { return (int) Challenges.ALL.stream().filter(c -> completed.contains(c.title())).count(); }
        public int count(String language) { return (int) Challenges.ALL.stream().filter(c -> Challenges.language(c).equals(language)&&completed.contains(c.title())).count(); }
        public int xp() { return count() * XP_PER_MISSION; }
        public int level() { return 1 + xp()/XP_PER_LEVEL; }
        public int coverage() { return 100 * count() / Challenges.ALL.size(); }
        public List<String> badges() {
            List<String> badges = new ArrayList<>();
            if (count() >= 1) badges.add("First Fix");
            if (count() >= 3) badges.add("Bug Hunter");
            if (count() >= 5) badges.add("Debug Detective");
            for(String lang:List.of("Java","Python","C")) if(count(lang)==8) badges.add(lang+" Champion");
            if (count() == Challenges.ALL.size()) badges.add("Arena Champion");
            return List.copyOf(badges);
        }
    }
    public record Award(Snapshot snapshot, boolean passed, boolean newlyCompleted) {}
    private String key(String profile) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(profile.getBytes(StandardCharsets.UTF_8))); }
        catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
    private Path file(String profile) { return directory.resolve(key(profile)+".txt"); }
    public Snapshot load(String profile) throws IOException {
        Path file = file(profile);
        if (Files.notExists(file)) return new Snapshot(Set.of());
        Set<String> saved = new HashSet<>(Files.readAllLines(file, StandardCharsets.UTF_8));
        saved.retainAll(Challenges.ALL.stream().map(Challenges.Challenge::title).toList());
        return new Snapshot(saved);
    }
    public Award record(String profile, Challenges.Challenge challenge, CompilerService.Result result) throws IOException {
        if (!Challenges.ALL.contains(challenge)) throw new IllegalArgumentException("Unknown mission");
        return recordPass(profile,challenge,Challenges.passes(challenge,result));
    }
    Award record(String profile, Challenges.Challenge challenge, MultiCompiler.Result result) throws IOException {
        if (!Challenges.ALL.contains(challenge)) throw new IllegalArgumentException("Unknown mission");
        return recordPass(profile,challenge,Challenges.passes(challenge,result));
    }
    private Award recordPass(String profile, Challenges.Challenge challenge, boolean passed) throws IOException {
        if (!passed) return new Award(load(profile),false,false);
        Files.createDirectories(directory);
        // File lock plus JVM monitor prevents simultaneous awards from double-counting/losing missions.
        synchronized (ProgressStore.class) {
            try (var channel = FileChannel.open(directory.resolve(key(profile)+".lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                 var lock = channel.lock()) {
                var prior = load(profile);
                Set<String> completed = new HashSet<>(prior.completed());
                if (!completed.add(challenge.title())) return new Award(prior,true,false);
                Path temp = Files.createTempFile(directory,"progress-",".tmp");
                try {
                    Files.write(temp, completed.stream().sorted().toList(), StandardCharsets.UTF_8);
                    try { Files.move(temp,file(profile),StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE); }
                    catch (AtomicMoveNotSupportedException e) { Files.move(temp,file(profile),StandardCopyOption.REPLACE_EXISTING); }
                } finally { Files.deleteIfExists(temp); }
                return new Award(new Snapshot(completed),true,true);
            }
        }
    }
    public record Recommendation(Challenges.Challenge challenge, String reason) {}
    public static Optional<Recommendation> recommend(Snapshot snapshot,List<HistoryStore.Entry> history) {
        return recommend(snapshot,history,"All languages");
    }
    public static Optional<Recommendation> recommend(Snapshot snapshot,List<HistoryStore.Entry> history,String language) {
        LearningAnalytics.validateLanguage(language);
        Map<String,Long> counts = new HashMap<>();
        for (var e:history) if(LearningAnalytics.matches(language,LearningAnalytics.language(e))) counts.merge(e.concept(),1L,Long::sum);
        int chosen=-1; long best=-1;
        for (int i=0;i<Challenges.ALL.size();i++) {
            if (snapshot.completed().contains(Challenges.ALL.get(i).title())||!LearningAnalytics.matches(language,Challenges.language(Challenges.ALL.get(i)))) continue;
            long score=CONCEPTS.get(i).stream().mapToLong(c->counts.getOrDefault(c,0L)).sum();
            if(score>best){best=score;chosen=i;}
        }
        if(chosen<0)return Optional.empty();
        String reason=best>0?"Practice a concept seen in your error history ("+best+" recorded encounters).":"Next unsolved mission in the arena.";
        return Optional.of(new Recommendation(Challenges.ALL.get(chosen),reason));
    }
}
