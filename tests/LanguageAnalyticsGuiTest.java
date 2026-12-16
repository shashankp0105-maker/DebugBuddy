package debugbuddy;
import javax.swing.*;
import java.time.*;
import java.util.*;
public final class LanguageAnalyticsGuiTest {
 static Object field(Object o,String n)throws Exception {var f=o.getClass().getDeclaredField(n);f.setAccessible(true);return f.get(o);}
 public static void main(String[] args)throws Exception{
  SwingUtilities.invokeAndWait(()->{try{var p=new AnalyticsPanel(()->{},()->{});String t=Instant.now().toString();p.update("Student","Local file",List.of(new HistoryStore.Entry("Student",t,"Python: Indentation error","Python: Blocks","raw",1),new HistoryStore.Entry("Student",t,"C: Missing semicolon","C: Statement syntax","raw",3)),new ProgressStore.Snapshot(Set.of(Challenges.PYTHON.get(0).title())),"");var langs=(JComboBox<?>)field(p,"language");var vals=(JLabel[])field(p,"values");if(!vals[0].getText().equals("2"))throw new AssertionError("All counts");langs.setSelectedItem("Python");if(!vals[0].getText().equals("1")||!vals[3].getText().equals("100 / 1 of 8"))throw new AssertionError("Python scoped metrics");langs.setSelectedItem("Java");if(!vals[0].getText().equals("0")||!vals[3].getText().equals("0 / 0 of 8"))throw new AssertionError("Java scoped metrics");System.out.println("PASS GUI: language selector, filtered counts and track XP");}catch(Exception ex){throw new RuntimeException(ex);}});System.exit(0);
 }
}
