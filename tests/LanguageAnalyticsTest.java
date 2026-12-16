package debugbuddy;
import java.time.*;
import java.util.*;
public final class LanguageAnalyticsTest {
 static int checks; static void check(boolean ok,String name){if(!ok)throw new AssertionError(name);checks++;System.out.println("PASS  "+name);}
 static HistoryStore.Entry e(String p,String date,String cat,String concept){return new HistoryStore.Entry(p,date,cat,concept,"RAW SECRET",2);}
 public static void main(String[] args){
  var now=Instant.parse("2026-12-16T12:00:00Z");String today="2026-12-16T01:00:00Z";
  var h=List.of(e("Student",today,"Missing semicolon","Statement syntax"),e("Student",today,"Python: Indentation error","Python: Blocks"),e("Student",today,"Python: Indentation error","Python: Blocks"),e("Student","2026-10-01T00:00:00Z","Python: Name error","Python: Names and scope"),e("Student",today,"C: Missing semicolon","C: Statement syntax"),e("Other",today,"C: Missing semicolon","C: Statement syntax"));
  var all=LearningAnalytics.summarize(h,"Student",7,now);var py=LearningAnalytics.summarize(h,"Student",7,now,"Python");var c=LearningAnalytics.summarize(h,"Student",7,now,"C");var j=LearningAnalytics.summarize(h,"Student",7,now,"Java");
  check(all.entries().size()==4,"all tracks plus profile and date isolation");check(py.entries().size()==2&&py.repeated()==1,"Python date filter and repeated count");check(c.entries().size()==1&&c.repeated()==0,"C filter");check(j.entries().size()==1,"legacy Java classification");check(LearningAnalytics.summarize(h,"Student",0,now,"Python").entries().size()==3,"Python all-time filter");check(LearningAnalytics.languageCounts(all).stream().map(LearningAnalytics.Count::count).toList().equals(List.of(1L,2L,1L)),"language counts");
  var p=new ProgressStore.Snapshot(Set.of(Challenges.JAVA.get(0).title()));check(LearningAnalytics.completed(p,"Java")==1&&LearningAnalytics.completed(p,"Python")==0,"track progress");check(LearningAnalytics.missions("C").size()==8&&LearningAnalytics.missions("All languages").size()==24,"mission totals");check(ProgressStore.recommend(p,py.entries(),"Python").orElseThrow().challenge().equals(Challenges.PYTHON.get(0)),"Python recommendation by concept");check(Challenges.language(ProgressStore.recommend(p,List.of(),"C").orElseThrow().challenge()).equals("C"),"no-history track recommendation");check(ProgressStore.recommend(new ProgressStore.Snapshot(new HashSet<>(Challenges.C.stream().map(Challenges.Challenge::title).toList())),h,"C").isEmpty(),"finished track has no recommendation");
  String csv=LearningAnalytics.csv(py);check(csv.contains("timestamp_utc,language")&&csv.contains("\"Python\"")&&!csv.contains("\"Java\"")&&!csv.contains("RAW SECRET"),"filtered CSV with language column");String report=LearningAnalytics.report(py,p,"Student","Local file",7,now,"Python");check(report.contains("Language: Python")&&report.contains("0/8 missions")&&report.contains("Indentation station")&&!report.contains("Header invitation")&&!report.contains("RAW SECRET"),"filtered report with scoped mission progress");
  try{LearningAnalytics.summarize(h,"Student",7,now,"Rust");throw new AssertionError("invalid language accepted");}catch(IllegalArgumentException ok){check(true,"invalid language rejected");}
  System.out.println("TOTAL: "+checks);
 }
}
