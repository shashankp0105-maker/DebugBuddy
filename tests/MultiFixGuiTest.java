package debugbuddy;
import javax.swing.*;
import java.awt.*;
import java.lang.reflect.Field;
public final class MultiFixGuiTest {
 static Object field(Object o,String n)throws Exception{Field f=o.getClass().getDeclaredField(n);f.setAccessible(true);return f.get(o);}
 static void ok(boolean v,String s){if(!v)throw new AssertionError(s);}
 public static void main(String[] args)throws Exception{
  final MultiFixDialog[] d=new MultiFixDialog[1]; var compiler=new MultiCompiler();var lang=MultiCompiler.Language.C;String original=MultiPanel.example(lang);var issue=compiler.compile(lang,original,"",false);
  SwingUtilities.invokeAndWait(()->d[0]=new MultiFixDialog((Window)null,compiler,lang,original,issue,MultiRules.explain(lang,issue)));
  JButton verify=(JButton)field(d[0],"verify"),apply=(JButton)field(d[0],"apply");JTextArea after=(JTextArea)field(d[0],"after");
  SwingUtilities.invokeLater(()->d[0].setVisible(true));
  try{SwingUtilities.invokeAndWait(()->{ok(!apply.isEnabled(),"Must verify first");verify.doClick();});
  for(int i=0;i<100;i++){boolean[] a={false};SwingUtilities.invokeAndWait(()->a[0]=apply.isEnabled());if(a[0])break;Thread.sleep(100);}
  SwingUtilities.invokeAndWait(()->{ok(apply.isEnabled(),"Verified candidate enabled");String correct=after.getText();after.setText(correct+"\ninvalid");ok(!apply.isEnabled(),"Editing invalidates verification");after.setText(correct);verify.doClick();});
  for(int i=0;i<100;i++){boolean[] a={false};SwingUtilities.invokeAndWait(()->a[0]=apply.isEnabled());if(a[0])break;Thread.sleep(100);}
  SwingUtilities.invokeAndWait(()->{ok(apply.isEnabled(),"Reverified");apply.doClick();});ok(d[0].appliedSource()!=null,"Apply returned candidate");System.out.println("PASS Multi Smart Fix modal: verify gate, edit invalidation, explicit apply");
  }finally{SwingUtilities.invokeAndWait(d[0]::dispose);}System.exit(0);
 }
}
