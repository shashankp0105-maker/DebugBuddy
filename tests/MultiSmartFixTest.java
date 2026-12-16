package debugbuddy;
import static debugbuddy.MultiCompiler.Language.*;
public final class MultiSmartFixTest {
 static final MultiCompiler compiler=new MultiCompiler(); static int n;
 static void ok(boolean pass,String name){if(!pass)throw new AssertionError(name);n++;System.out.println("PASS "+name);}
 static void repair(MultiCompiler.Language lang,String broken,String expected,String name){var issue=compiler.compile(lang,broken,"",false);ok(!issue.success(),name+" detected");String corrected=MultiSmartFix.suggest(lang,broken,issue).orElseThrow(()->new AssertionError(issue.diagnostic())).source();ok(!corrected.equals(broken),name+" changed");var check=compiler.compile(lang,corrected,"",false);ok(check.success()&&!check.runtime(),name+" verified without executing: "+check.diagnostic());var run=compiler.compile(lang,corrected,"",true);ok(run.success()&&run.output().strip().equals(expected),name+" correct output");}
 public static void main(String[] args){
  repair(PYTHON,MultiPanel.example(PYTHON),"Hello Buddy","Python indentation");
  repair(PYTHON,"if True\n    print('Hello')\n","Hello","Python colon");
  repair(C,MultiPanel.example(C),"Hello Buddy","C semicolon");
  repair(C,"int main(void){printf(\"Hello\");return 0;}\n","Hello","C stdio header");
  String s="print([1][3])\n";ok(MultiSmartFix.suggest(PYTHON,s,compiler.compile(PYTHON,s,"",true)).isEmpty(),"Runtime issue does not invent a rule fix");
  s="print('hello')\n";ok(MultiSmartFix.suggest(PYTHON,s,compiler.compile(PYTHON,s,"",false)).isEmpty(),"Valid source not modified");
  System.out.println("ALL "+n+" MULTI SMART FIX CHECKS PASSED");
 }
}
