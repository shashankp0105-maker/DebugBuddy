package debugbuddy;
import javax.swing.*;
import java.nio.file.*;
import java.awt.*;
public final class UnifiedStudioTest {
 static Object field(Object o,String n){try{var f=o.getClass().getDeclaredField(n);f.setAccessible(true);return f.get(o);}catch(Exception e){throw new RuntimeException(e);}}
 static void check(boolean v,String m){if(!v)throw new AssertionError(m);System.out.println("PASS  "+m);}
 public static void main(String[] args)throws Exception{
  Path home=Files.createTempDirectory("db5-unified");System.setProperty("user.home",home.toString());Main[] a={null};
  SwingUtilities.invokeAndWait(()->{a[0]=new Main();a[0].setVisible(true);});Main m=a[0];
  try{SwingUtilities.invokeAndWait(()->{var sel=(JComboBox<?>)field(m,"studioLanguage");var p=(MultiPanel)field(m,"multiPanel");var code=(MultiCodeEditor)field(p,"code");var input=(JTextArea)field(p,"input");var java=(BuddyVisuals.CodeEditor)field(m,"editor");var nav=(java.util.Map<?,?>)field(m,"navigation");
   java.setText("// Java draft");sel.setSelectedItem("Python");check(p.isVisible()&&p.selectedLanguage()==MultiCompiler.Language.PYTHON,"Unified selector opens Python");code.setText("print('draft')");input.setText("python input");sel.setSelectedItem("C");check(p.selectedLanguage()==MultiCompiler.Language.C,"Unified selector opens C");code.setText("// C draft");input.setText("c input");sel.setSelectedItem("Java");check(java.isShowing()&&java.getText().equals("// Java draft"),"Java draft retained");sel.setSelectedItem("Python");check(code.getText().equals("print('draft')")&&input.getText().equals("python input"),"Python draft and input retained");sel.setSelectedItem("C");check(code.getText().equals("// C draft")&&input.getText().equals("c input"),"C draft and input retained");((JButton)nav.get("welcome")).doClick();check(((WelcomePanel)field(m,"welcome")).isVisible(),"Onboarding and demo guide opens");((JButton)nav.get("workspace")).doClick();check(p.isVisible()&&p.selectedLanguage()==MultiCompiler.Language.C,"Code Studio returns to selected language");});
   if(args.length>0){Thread.sleep(300);javax.imageio.ImageIO.write(new Robot().createScreenCapture(m.getBounds()),"png",new java.io.File(args[0]));}
  }finally{SwingUtilities.invokeAndWait(m::dispose);}System.exit(0);
 }
}
