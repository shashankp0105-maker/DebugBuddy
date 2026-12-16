package debugbuddy;
import javax.swing.*;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
public final class AnalyticsGuiTest {
 static Object field(Object m,String n)throws Exception{var f=m.getClass().getDeclaredField(n);f.setAccessible(true);return f.get(m);}
 public static void main(String[] args)throws Exception{
  Path home=Files.createTempDirectory("db-insights-");System.setProperty("user.home",home.toString());
  HistoryStore.local(home.resolve(".debugbuddy/history.tsv")).add(List.of(new HistoryStore.Entry("Student",Instant.now().toString(),"Missing semicolon","Statement syntax","test",3),new HistoryStore.Entry("Other",Instant.now().toString(),"Other","Other","test",1)));
  Main[] frames=new Main[1];SwingUtilities.invokeAndWait(()->{frames[0]=new Main();frames[0].setVisible(true);});Main m=frames[0];
  try{var nav=(Map<?,?>)field(m,"navigation");SwingUtilities.invokeAndWait(()->((JButton)nav.get("analytics")).doClick());var panel=(AnalyticsPanel)field(m,"learningAnalytics");var values=(JLabel[])field(panel,"values");var range=(JComboBox<?>)field(panel,"range");SwingUtilities.invokeAndWait(()->{if(!panel.isShowing()||!values[0].getText().equals("1"))throw new AssertionError("Dashboard data");range.setSelectedIndex(1);if(!values[0].getText().equals("1"))throw new AssertionError("Filtered data");panel.update("Other","Local file",List.of(),new ProgressStore.Snapshot(Set.of()),"Unavailable");});if(((JButton)field(panel,"report")).isEnabled())throw new AssertionError("Export enabled on unavailable data");System.out.println("PASS  GUI: insights navigation, profile data, date filter, export disabled on unavailable data");}finally{SwingUtilities.invokeAndWait(m::dispose);}System.exit(0);
 }
}
