package debugbuddy;
import java.time.*;
import java.util.*;
public final class AnalyticsTest {
 static void check(boolean x,String name){if(!x)throw new AssertionError(name);System.out.println("PASS  "+name);}
 static HistoryStore.Entry e(String p,String t,String c,String concept){return new HistoryStore.Entry(p,t,c,concept,"private raw message",3);}
 public static void main(String[] args){
 var now=Instant.parse("2026-12-16T08:00:00Z");var h=List.of(e("Student","2026-12-16T01:00:00Z","Array","Array indexing"),e("Student","2026-12-10T00:00:00Z","Array","Array indexing"),e("Student","2026-12-09T23:59:59Z","Syntax","Statement syntax"),e("Student","2026-10-01T00:00:00Z","Syntax","Statement syntax"),e("Other","2026-12-16T00:00:00Z","Array","Array indexing"),e("Student","bad","Unknown","Unknown"));
 var seven=LearningAnalytics.summarize(h,"Student",7,now);var thirty=LearningAnalytics.summarize(h,"Student",30,now);var all=LearningAnalytics.summarize(h,"Student",0,now);
 check(seven.entries().size()==2,"7-day UTC boundary and profile isolation");check(thirty.entries().size()==3,"30-day filter");check(all.entries().size()==5&&all.unknownDates()==1,"all-time undated records");check(seven.repeated()==1&&all.repeated()==2,"repeat counts");check(seven.categories().get(0).name().equals("Array")&&seven.concepts().get(0).count()==2,"category and concept rankings");check(seven.days().size()==7&&seven.days().get(0).count()==1&&seven.days().get(1).count()==0,"zero-filled daily series");check(all.days().size()==30,"all-time recent trend window");check(seven.activeDays()==2,"active days");
 var p=new ProgressStore.Snapshot(Set.of(Challenges.ALL.get(0).title()));var report=LearningAnalytics.report(seven,p,"<script>","Local file",7,now);check(report.contains("100 XP")&&report.contains("Beyond the array")&&report.contains("1/24 missions"),"report XP and recommendation");check(!report.contains("<script>")&&report.contains("&lt;script&gt;"),"HTML escaping");check(!report.contains("private raw message")&&!LearningAnalytics.csv(all).contains("private raw message"),"exports omit raw diagnostics");check(LearningAnalytics.csvCell(" =1+1").startsWith("\"'"),"spreadsheet formula protection");check(LearningAnalytics.csvCell("a,\"b").equals("\"a,\"\"b\""),"CSV quoting");check(LearningAnalytics.summarize(h,"Nobody",0,now).entries().isEmpty(),"empty profile");
 }
}
