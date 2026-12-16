package debugbuddy;
import javax.swing.*;
import java.lang.reflect.Field;
import java.nio.file.*;
public final class MultiGuiTest {
 static Object field(Object o,String name)throws Exception {Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}
 static Object fieldUnchecked(Object o,String n){try{return field(o,n);}catch(Exception e){throw new RuntimeException(e);}}
 static void await(JButton b)throws Exception{for(int i=0;i<200;i++){boolean[] enabled={false};SwingUtilities.invokeAndWait(()->enabled[0]=b.isEnabled());if(enabled[0])return;Thread.sleep(100);}throw new AssertionError("GUI operation timed out");}
 static void expect(boolean condition,String msg){if(!condition)throw new AssertionError(msg);}
 public static void main(String[] args)throws Exception{
  Path home=Files.createTempDirectory("buddy-multi-gui-");System.setProperty("user.home",home.toString());
  Main[] frame=new Main[1];SwingUtilities.invokeAndWait(()->{frame[0]=new Main();frame[0].setVisible(true);});Main main=frame[0];
  MultiPanel panel=(MultiPanel)field(main,"multiPanel");JButton run=(JButton)field(panel,"run");MultiCodeEditor code=(MultiCodeEditor)field(panel,"code");JTextArea lesson=(JTextArea)field(panel,"lesson"), output=(JTextArea)field(panel,"output");JComboBox<?> lang=(JComboBox<?>)field(panel,"language");
  try{var nav=(java.util.Map<?,?>)field(main,"navigation");SwingUtilities.invokeAndWait(()->{((JComboBox<?>)fieldUnchecked(main,"studioLanguage")).setSelectedItem("Python");run.doClick();});await(run);
  SwingUtilities.invokeAndWait(()->{expect(lesson.getText().contains("indentation"),"Python lesson");expect(code.getHighlighter().getHighlights().length==1,"Python line highlight");try{JButton roast=(JButton)field(panel,"roast"),meme=(JButton)field(panel,"meme");JComboBox<?> mode=(JComboBox<?>)field(panel,"mode");String old=lesson.getText();roast.doClick();expect(!old.equals(lesson.getText()),"New roast changes lesson");expect(meme.isEnabled(),"Meme available");mode.setSelectedItem("Kannada");expect(lesson.getText().contains("ಕಾರಣ"),"Kannada displayed");expect(!roast.isEnabled()&&!meme.isEnabled(),"Roast controls disabled in Kannada mode");mode.setSelectedItem("Roast");}catch(Exception x){throw new RuntimeException(x);}code.setText("print('Hello Buddy')");run.doClick();});await(run);
  SwingUtilities.invokeAndWait(()->{expect(output.getText().strip().equals("Hello Buddy"),"Python output");lang.setSelectedItem(MultiCompiler.Language.C);run.doClick();});await(run);
  SwingUtilities.invokeAndWait(()->{expect(lesson.getText().contains("semicolon"),"C lesson");expect(code.getHighlighter().getHighlights().length==1,"C line highlight");});
  var history=HistoryStore.local(home.resolve(".debugbuddy/history.tsv")).list("Student");expect(history.size()==2&&history.stream().anyMatch(e->e.category().startsWith("Python: "))&&history.stream().anyMatch(e->e.category().startsWith("C: ")),"Shared language-labelled history");
  if(args.length>0){Thread.sleep(300);javax.imageio.ImageIO.write(new java.awt.Robot().createScreenCapture(main.getBounds()),"png",new java.io.File(args[0]));}
  System.out.println("PASS Multi-language navigation, real Python and C runs, explanations, line highlights and shared history");
  }finally{SwingUtilities.invokeAndWait(main::dispose);try(var files=Files.walk(home)){files.sorted(java.util.Comparator.reverseOrder()).forEach(p->{try{Files.deleteIfExists(p);}catch(Exception ignored){}});}}System.exit(0);
 }
}
