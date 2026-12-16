package debugbuddy;
import javax.swing.*;
import java.awt.*;
import java.lang.reflect.*;
import java.util.concurrent.atomic.AtomicReference;
public final class SmartFixGuiTest {
    static Object field(Object o,String n)throws Exception{Field f=o.getClass().getDeclaredField(n);f.setAccessible(true);return f.get(o);}
    static JButton button(Object o,String name)throws Exception{return (JButton)field(o,name);}
    static void on(Runnable r)throws Exception{SwingUtilities.invokeAndWait(r);}
    static void until(java.util.function.BooleanSupplier f)throws Exception{long end=System.currentTimeMillis()+15000;while(System.currentTimeMillis()<end){AtomicReference<Boolean> b=new AtomicReference<>();on(()->b.set(f.getAsBoolean()));if(Boolean.TRUE.equals(b.get()))return;Thread.sleep(70);}throw new AssertionError("GUI condition timed out");}
    public static void main(String[] args)throws Exception{
        Main[] a=new Main[1];on(()->{a[0]=new Main();a[0].setVisible(true);});Main m=a[0];JButton run=button(m,"run"),fix=button(m,"smartFix"),undo=button(m,"undoFix");var editor=(BuddyVisuals.CodeEditor)field(m,"editor");String original=editor.getText();on(run::doClick);until(fix::isEnabled);
        SwingUtilities.invokeLater(fix::doClick);FixDialog[] d=new FixDialog[1];until(()->{for(Window w:Window.getWindows())if(w instanceof FixDialog fd&&fd.isShowing()){d[0]=fd;return true;}return false;});
        JButton verify=button(d[0],"verify"),apply=button(d[0],"apply");var after=(JTextArea)field(d[0],"after");String candidate=after.getText();if(apply.isEnabled())throw new AssertionError("Apply before verification");on(verify::doClick);until(apply::isEnabled);on(()->after.append("broken"));if(apply.isEnabled())throw new AssertionError("Edited candidate still verified");on(verify::doClick);until(verify::isEnabled);if(apply.isEnabled())throw new AssertionError("Invalid candidate accepted");on(()->after.setText(candidate));on(verify::doClick);until(apply::isEnabled);on(apply::doClick);until(undo::isEnabled);if(!editor.getText().equals(candidate))throw new AssertionError("Apply mismatch");on(undo::doClick);if(!editor.getText().equals(original))throw new AssertionError("Undo mismatch");on(run::doClick);until(fix::isEnabled);on(()->editor.setText(original+" "));if(fix.isEnabled())throw new AssertionError("Stale diagnostic repair enabled");on(m::dispose);System.out.println("PASS  GUI: verify gate, edited/invalid candidate invalidation, apply, undo, stale diagnostic guard");System.exit(0);
    }
}
