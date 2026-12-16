package debugbuddy;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.*;
import java.time.Instant;
import java.util.*;

public interface HistoryStore {
    record Entry(String profile, String timestamp, String category, String concept, String message, long line) {}
    List<Entry> list(String profile) throws Exception;
    void add(List<Entry> entries) throws Exception;
    void clear(String profile) throws Exception;
    String label();
    static HistoryStore local(Path path) { return new Local(path); }
    static HistoryStore open() throws Exception {
        String url = System.getenv("DEBUGBUDDY_DB_URL");
        if (url != null && !url.isBlank()) return new Postgres(url, System.getenv("DEBUGBUDDY_DB_USER"), System.getenv("DEBUGBUDDY_DB_PASSWORD"));
        return local(Path.of(System.getProperty("user.home"), ".debugbuddy", "history.tsv"));
    }
    final class Local implements HistoryStore {
        private final Path path;
        Local(Path path){this.path=path;}
        private String enc(String s){return Base64.getUrlEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8));}
        private String dec(String s){return new String(Base64.getUrlDecoder().decode(s), StandardCharsets.UTF_8);}
        List<Entry> all() throws IOException {
            if(!Files.exists(path)) return new ArrayList<>();
            List<Entry> all=new ArrayList<>();
            for(String line:Files.readAllLines(path, StandardCharsets.UTF_8)) {String[] a=line.split("\t",-1);if(a.length!=6)continue;try{all.add(new Entry(dec(a[0]),dec(a[1]),dec(a[2]),dec(a[3]),dec(a[4]),Long.parseLong(a[5])));}catch(IllegalArgumentException ignored){}}
            return all;
        }
        private void write(List<Entry> entries)throws IOException{
            Path parent=path.toAbsolutePath().getParent(); Files.createDirectories(parent);
            Path tmp=Files.createTempFile(parent,"history-",".tmp");
            try {List<String> lines=new ArrayList<>(); for(Entry e:entries)lines.add(String.join("\t",enc(e.profile()),enc(e.timestamp()),enc(e.category()),enc(e.concept()),enc(e.message()),Long.toString(e.line()))); Files.write(tmp,lines,StandardCharsets.UTF_8); try{Files.move(tmp,path,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(AtomicMoveNotSupportedException e){Files.move(tmp,path,StandardCopyOption.REPLACE_EXISTING);} }finally{Files.deleteIfExists(tmp);}
        }
        public synchronized List<Entry> list(String p)throws IOException{return all().stream().filter(e->e.profile().equals(p)).toList();}
        public synchronized void add(List<Entry> e)throws IOException{if(e.isEmpty())return;var a=all();a.addAll(e);write(a);}
        public synchronized void clear(String p)throws IOException{var a=all();a.removeIf(e->e.profile().equals(p));write(a);}
        public String label(){return "Local file";}
    }
    final class Postgres implements HistoryStore {
        private final String url,user,password;
        Postgres(String u,String n,String p)throws SQLException{url=u;user=n==null?"":n;password=p==null?"":p; try(Connection c=connect();Statement s=c.createStatement()){s.executeUpdate("CREATE TABLE IF NOT EXISTS debugbuddy_history (id BIGSERIAL PRIMARY KEY, profile TEXT NOT NULL, recorded_at TEXT NOT NULL, category TEXT NOT NULL, concept TEXT NOT NULL, message TEXT NOT NULL, line BIGINT NOT NULL)");}}
        private Connection connect()throws SQLException{return DriverManager.getConnection(url,user,password);}
        public List<Entry> list(String p)throws SQLException{List<Entry>a=new ArrayList<>();try(Connection c=connect();PreparedStatement s=c.prepareStatement("SELECT profile,recorded_at,category,concept,message,line FROM debugbuddy_history WHERE profile=? ORDER BY id")){s.setString(1,p);try(ResultSet r=s.executeQuery()){while(r.next())a.add(new Entry(r.getString(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5),r.getLong(6)));}}return a;}
        public void add(List<Entry> entries)throws SQLException{if(entries.isEmpty())return;try(Connection c=connect();PreparedStatement s=c.prepareStatement("INSERT INTO debugbuddy_history(profile,recorded_at,category,concept,message,line) VALUES(?,?,?,?,?,?)")){for(Entry e:entries){s.setString(1,e.profile());s.setString(2,e.timestamp());s.setString(3,e.category());s.setString(4,e.concept());s.setString(5,e.message());s.setLong(6,e.line());s.addBatch();}c.setAutoCommit(false);try{s.executeBatch();c.commit();}catch(SQLException e){c.rollback();throw e;}}}
        public void clear(String p)throws SQLException{try(Connection c=connect();PreparedStatement s=c.prepareStatement("DELETE FROM debugbuddy_history WHERE profile=?")){s.setString(1,p);s.executeUpdate();}}
        public String label(){return "PostgreSQL / JDBC";}
    }
    static List<Entry> from(String p,List<CompilerService.Issue> issues,ErrorEngine engine){
        List<Entry> entries=new ArrayList<>();Set<String> seen=new HashSet<>();String timestamp=Instant.now().toString();
        for(var issue:issues){var r=engine.classify(issue);if(issue.code().equals("buddy.empty")||issue.code().equals("buddy.jdk")||issue.code().equals("buddy.internal"))continue;if(seen.add(r.title()))entries.add(new Entry(p,timestamp,r.title(),r.concept(),issue.message(),issue.line()));}return entries;
    }
}
