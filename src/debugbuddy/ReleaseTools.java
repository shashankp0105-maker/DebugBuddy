package debugbuddy;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import java.util.List;
import javax.tools.ToolProvider;

/** Explicit maintenance operations. No credentials or source code are printed. */
public final class ReleaseTools {
    private ReleaseTools() {}
    static BufferedImage icon(int n) {
        BufferedImage image=new BufferedImage(n,n,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=image.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.scale(n/64.0,n/64.0);
        g.setColor(new Color(23,28,45));g.fillRoundRect(0,0,64,64,17,17);g.setColor(new Color(103,239,191));g.fillRoundRect(9,19,46,34,12,12);g.setStroke(new BasicStroke(3));g.drawLine(32,19,32,9);g.fillOval(28,5,8,8);
        g.setColor(new Color(12,16,29));g.fillRoundRect(15,25,34,22,8,8);g.setColor(new Color(103,239,191));g.fillOval(21,30,6,8);g.fillOval(37,30,6,8);g.drawArc(27,32,10,10,180,180);g.dispose();return image;
    }
    static List<HistoryStore.Entry> missing(List<HistoryStore.Entry> local, List<HistoryStore.Entry> remote) {
        Map<HistoryStore.Entry,Integer> counts=new HashMap<>();for(var e:remote)counts.merge(e,1,Integer::sum);
        List<HistoryStore.Entry> result=new ArrayList<>();for(var e:local){int n=counts.getOrDefault(e,0);if(n>0)counts.put(e,n-1);else result.add(e);}return result;
    }
    static Connection connect() throws SQLException {
        String url=System.getenv("DEBUGBUDDY_DB_URL");if(url==null||url.isBlank())throw new SQLException("PostgreSQL is not configured");
        DriverManager.setLoginTimeout(8);return DriverManager.getConnection(url,System.getenv("DEBUGBUDDY_DB_USER"),System.getenv("DEBUGBUDDY_DB_PASSWORD"));
    }
    static boolean health() {
        boolean jdk=Runtime.version().feature()>=17&&ToolProvider.getSystemJavaCompiler()!=null;
        System.out.println("JDK / compiler: "+(jdk?"READY":"NOT READY"));
        boolean db=true;String url=System.getenv("DEBUGBUDDY_DB_URL");
        if(url==null||url.isBlank())System.out.println("Storage: local file mode (selected)");
        else {try(Connection c=connect();Statement s=c.createStatement()){s.setQueryTimeout(8);try(ResultSet r=s.executeQuery("SELECT 1")){db=r.next()&&r.getInt(1)==1;}System.out.println("PostgreSQL / JDBC: "+(db?"CONNECTED":"NOT READY"));}catch(SQLException e){db=false;System.out.println("PostgreSQL / JDBC: FAILED (SQLState "+e.getSQLState()+"). Check driver, server, and credentials.");}}
        boolean ai=AIStream.available();System.out.println("Ollama server: "+(ai?"ONLINE":"OFFLINE (optional)"));
        System.out.println("Python (optional): "+MultiCompiler.probe(MultiCompiler.Language.PYTHON));
        System.out.println("GCC (optional): "+MultiCompiler.probe(MultiCompiler.Language.C));
        return jdk&&db;
    }
    static int migrate() throws Exception {
        Path path=Path.of(System.getProperty("user.home"),".debugbuddy","history.tsv");
        List<HistoryStore.Entry> local=new HistoryStore.Local(path).all();
        if(local.isEmpty()){System.out.println("No local history records found. Nothing copied.");return 0;}
        // Initialize the existing history schema using the application store.
        HistoryStore.open();
        try(Connection c=connect()){c.setAutoCommit(false);try {
            List<HistoryStore.Entry> remote=new ArrayList<>();
            try(Statement s=c.createStatement()){s.setQueryTimeout(20);s.execute("LOCK TABLE debugbuddy_history IN SHARE ROW EXCLUSIVE MODE");try(ResultSet r=s.executeQuery("SELECT profile,recorded_at,category,concept,message,line FROM debugbuddy_history")){while(r.next())remote.add(new HistoryStore.Entry(r.getString(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5),r.getLong(6)));}}
            List<HistoryStore.Entry> pending=missing(local,remote);
            try(PreparedStatement s=c.prepareStatement("INSERT INTO debugbuddy_history(profile,recorded_at,category,concept,message,line) VALUES (?,?,?,?,?,?)")){s.setQueryTimeout(30);for(var e:pending){s.setString(1,e.profile());s.setString(2,e.timestamp());s.setString(3,e.category());s.setString(4,e.concept());s.setString(5,e.message());s.setLong(6,e.line());s.addBatch();}if(!pending.isEmpty())s.executeBatch();}
            c.commit();System.out.println("Copied "+pending.size()+" local records; "+(local.size()-pending.size())+" already present. Local file unchanged.");return pending.size();
        }catch(Exception e){c.rollback();throw e;}}
    }
    public static void main(String[] args) {
        try {
            if(args.length==1&&args[0].equals("--health")){if(!health())System.exit(1);return;}
            if(args.length==1&&args[0].equals("--import-confirmed")){if(System.getenv("DEBUGBUDDY_DB_URL")==null||System.getenv("DEBUGBUDDY_DB_URL").isBlank())throw new IllegalStateException("Select PostgreSQL first.");migrate();return;}
            System.out.println("Use --health or --import-confirmed (copies all local profiles, no deletion).");System.exit(2);
        } catch(Exception e){System.err.println("Maintenance failed: "+e.getClass().getSimpleName()+(e instanceof SQLException s?" (SQLState "+s.getSQLState()+")":"")+". Local history has not been deleted.");System.exit(1);}
    }
}
