package debugbuddy;
import javax.swing.*;
import java.awt.*;
import java.lang.reflect.*;
import java.nio.file.*;
public final class ProgressGuiTest {
    static Object field(Main m,String n)throws Exception {var f=Main.class.getDeclaredField(n);f.setAccessible(true);return f.get(m);}
    static void on(Runnable r)throws Exception{SwingUtilities.invokeAndWait(r);}
    static void until(java.util.function.BooleanSupplier f)throws Exception{long end=System.currentTimeMillis()+15000;while(System.currentTimeMillis()<end){boolean[] b={false};on(()->b[0]=f.getAsBoolean());if(b[0])return;Thread.sleep(50);}throw new AssertionError("GUI timeout");}
    public static void main(String[] args)throws Exception{
        Path home=Files.createTempDirectory("buddy-gui-progress-");System.setProperty("user.home",home.toString());
        Main[] a=new Main[1];on(()->{a[0]=new Main();a[0].setVisible(true);});Main m=a[0];
        var editor=(BuddyVisuals.CodeEditor)field(m,"editor");var check=(JButton)field(m,"check");var xp=(JLabel)field(m,"xpLabel");var bar=(JProgressBar)field(m,"masteryBar");var nav=(java.util.Map<?,?>)field(m,"navigation");
        on(()->{((JButton)nav.get("challenges")).doClick();});
        // Use actual load button.
        JButton load=find(m,"Load into code lab");if(load==null)throw new AssertionError("Load button missing");on(load::doClick);
        on(()->editor.setText(Challenges.ALL.get(0).broken().replace("\"Hello Buddy\")","\"Hello Buddy\");")));
        SwingUtilities.invokeLater(check::doClick);
        until(()->xp.getText().startsWith("100 XP"));
        on(()->{for(Window w:Window.getWindows())if(w instanceof JDialog d&&d.isShowing())d.dispose();});
        until(check::isEnabled);
        on(()->((JButton)nav.get("challenges")).doClick());
        if(bar.getValue()!=4)throw new AssertionError("Coverage bar wrong");
        on(m::dispose);
        Main[] b=new Main[1];on(()->{b[0]=new Main();b[0].setVisible(true);});var loaded=(JLabel)field(b[0],"xpLabel");if(!loaded.getText().startsWith("100 XP"))throw new AssertionError("Progress not restored on restart");
        on(b[0]::dispose);System.out.println("PASS  GUI: load mission, award XP, coverage display and restart persistence");System.exit(0);
    }
    static JButton find(Container parent,String text){for(Component c:parent.getComponents()){if(c instanceof JButton b&&b.getText().equals(text))return b;if(c instanceof Container child){var b=find(child,text);if(b!=null)return b;}}return null;}
}
