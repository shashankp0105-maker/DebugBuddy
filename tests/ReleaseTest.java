package debugbuddy;
import java.util.*;
public final class ReleaseTest {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);System.out.println("PASS  "+m);}
 public static void main(String[] args){
   var a=new HistoryStore.Entry("Student","2026-12-16T01:00:00Z","Syntax","Statement syntax","missing",3);
   var b=new HistoryStore.Entry("Other",a.timestamp(),a.category(),a.concept(),a.message(),a.line());
   check(ReleaseTools.missing(List.of(a,b),List.of()).equals(List.of(a,b)),"migration preserves distinct profiles");
   check(ReleaseTools.missing(List.of(a,b),List.of(a)).equals(List.of(b)),"migration excludes exact duplicate");
   check(ReleaseTools.missing(List.of(a,a),List.of(a)).equals(List.of(a)),"migration preserves duplicate multiplicity");
   check(ReleaseTools.missing(List.of(a,a,b),List.of(a,b,a)).isEmpty(),"repeat migration plans zero records");
   check(ReleaseTools.icon(64).getWidth()==64,"application icon dimensions");
 }
}
