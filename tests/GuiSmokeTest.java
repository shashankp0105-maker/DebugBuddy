package debugbuddy;
import javax.swing.*;
import java.lang.reflect.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
public final class GuiSmokeTest {
 static Object field(Main m,String n)throws Exception{Field f=Main.class.getDeclaredField(n);f.setAccessible(true);return f.get(m);}
 public static void main(String[] args)throws Exception{
   Main[] frame=new Main[1];SwingUtilities.invokeAndWait(()->{frame[0]=new Main();frame[0].setVisible(true);});Main m=frame[0];
   JButton run=(JButton)field(m,"run");SwingUtilities.invokeAndWait(run::doClick);
   long limit=System.currentTimeMillis()+15000;while(System.currentTimeMillis()<limit){final boolean[] enabled={false};SwingUtilities.invokeAndWait(()->enabled[0]=run.isEnabled());if(enabled[0])break;Thread.sleep(100);}
   SwingUtilities.invokeAndWait(()->{try{JLabel title=(JLabel)field(m,"resultTitle");if(!title.getText().equals("Missing semicolon"))throw new AssertionError(title.getText());BuddyVisuals.CodeEditor editor=(BuddyVisuals.CodeEditor)field(m,"editor");if(editor.getHighlighter().getHighlights().length!=1)throw new AssertionError("Expected one highlight");JTextArea exp=(JTextArea)field(m,"explanation");if(!exp.getText().contains("Statement syntax"))throw new AssertionError("Roast missing");}catch(Exception e){throw new RuntimeException(e);}});
   SwingUtilities.invokeAndWait(()->{try{
      JTextArea exp=(JTextArea)field(m,"explanation");String before=exp.getText();((JButton)field(m,"reroll")).doClick();if(before.equals(exp.getText()))throw new AssertionError("New roast did not change");
      BuddyVisuals.CodeEditor editor=(BuddyVisuals.CodeEditor)field(m,"editor");editor.colorize();if(!m.getTitle().contains("DebugBuddy"))throw new AssertionError("Title");
      if(!javax.swing.text.StyleConstants.getForeground(editor.getStyledDocument().getCharacterElement(0).getAttributes()).equals(BuddyVisuals.VIOLET))throw new AssertionError("Keyword not highlighted");
      if(!((BuddyVisuals.Mascot)field(m,"mascot")).mood().equals("error"))throw new AssertionError("Mascot error state");
      if(!((JButton)field(m,"meme")).isEnabled())throw new AssertionError("Meme action disabled");
   }catch(Exception e){throw new RuntimeException(e);}});
   if(args.length>0){Thread.sleep(500);Rectangle bounds=m.getBounds();BufferedImage shot=new Robot().createScreenCapture(bounds);ImageIO.write(shot,"png",new File(args[0]));}
   SwingUtilities.invokeAndWait(()->{try{((BuddyVisuals.CodeEditor)field(m,"editor")).setText("public class Main { public static void main(String[] a) { System.out.println(42); }}");run.doClick();}catch(Exception e){throw new RuntimeException(e);}});
   limit=System.currentTimeMillis()+15000;while(System.currentTimeMillis()<limit){final boolean[] enabled={false};SwingUtilities.invokeAndWait(()->enabled[0]=run.isEnabled());if(enabled[0])break;Thread.sleep(100);}
   SwingUtilities.invokeAndWait(()->{try{if(!((BuddyVisuals.Mascot)field(m,"mascot")).mood().equals("success"))throw new AssertionError("Mascot success state");if(!((JTextArea)field(m,"console")).getText().strip().equals("42"))throw new AssertionError("Program output");}catch(Exception e){throw new RuntimeException(e);}});
   SwingUtilities.invokeAndWait(m::dispose);System.out.println("PASS  GUI opens; error highlight, syntax colors, new roast, meme availability, mascot error/success and successful run");System.exit(0);
 }
}
