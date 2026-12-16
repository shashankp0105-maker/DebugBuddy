package debugbuddy;
import javax.swing.*;
import javax.swing.text.StyleConstants;
import java.awt.Color;
public final class MultiStudioTest {
 static int count;static void ok(boolean b,String s){if(!b)throw new AssertionError(s);count++;System.out.println("PASS "+s);}
 static Color color(MultiCodeEditor e,int i){return StyleConstants.getForeground(e.getStyledDocument().getCharacterElement(i).getAttributes());}
 public static void main(String[] args)throws Exception{
  SwingUtilities.invokeAndWait(()->{MultiCodeEditor e=new MultiCodeEditor();String py="if True:\n    print('hello # world') # comment\n    x = 42\n";e.setText(py);e.colorize();ok(color(e,0).equals(MultiCodeEditor.KEYWORD),"Python keyword");ok(color(e,py.indexOf("# world")).equals(MultiCodeEditor.STRING),"Python hash inside string");ok(color(e,py.indexOf("# comment")).equals(MultiCodeEditor.COMMENT),"Python comment");ok(color(e,py.indexOf("42")).equals(MultiCodeEditor.NUMBER),"Python number");String c="#include <stdio.h>\nint main(void) { /* comment */ return 0; }\n";e.language(MultiCompiler.Language.C);e.setText(c);e.colorize();ok(color(e,0).equals(MultiCodeEditor.DIRECTIVE),"C directive");ok(color(e,c.indexOf("int main")).equals(MultiCodeEditor.KEYWORD),"C keyword");ok(color(e,c.indexOf("comment")).equals(MultiCodeEditor.COMMENT),"C block comment");ok(color(e,c.indexOf("0;")).equals(MultiCodeEditor.NUMBER),"C number");ok(e.getText().equals(c),"Styling preserves exact source");});
  var compiler=new MultiCompiler();for(var lang:MultiCompiler.Language.values()){var r=compiler.compile(lang,MultiPanel.example(lang),"",false);var lesson=MultiRules.explain(lang,r);ok(!r.success(),lang+" broken example detected");ok(!MultiHumor.joke(lesson,0).equals(MultiHumor.joke(lesson,1))&&!MultiHumor.joke(lesson,1).equals(MultiHumor.joke(lesson,2)),lang+" three distinct roasts");ok(MultiHumor.meme(lesson,1)[2].contains(lesson.memory()),lang+" meme includes learning tip");ok(MultiHumor.kannada(lesson).cause().matches("(?s).*[\\u0C80-\\u0CFF].*"),lang+" Kannada rule explanation");}
  System.out.println("PASS "+count+" multi-language studio checks");System.exit(0);
 }
}
