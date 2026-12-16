package debugbuddy;
import static debugbuddy.MultiCompiler.Language.*;
public final class MultiCompilerTest {
 static int n; static final MultiCompiler c=new MultiCompiler();
 static void ok(boolean x,String label){if(!x)throw new AssertionError(label);n++;System.out.println("PASS "+label);}
 static void error(MultiCompiler.Language l,String src,String cat,int line,boolean runtime){var r=c.compile(l,src,"",true);ok(!r.success()&&r.runtime()==runtime&&r.line()==line&&MultiRules.explain(l,r).category().equals(cat),l+" "+cat+" line "+r.line()+" "+r.diagnostic());}
 public static void main(String[] args){
  if(MultiCompiler.probe(PYTHON).startsWith("Unavailable")||MultiCompiler.probe(C).startsWith("Unavailable"))throw new AssertionError("Install Python and GCC to run this suite");
  var r=c.compile(PYTHON,"print('Hello Buddy')\n","",true);ok(r.success()&&r.output().strip().equals("Hello Buddy"),"Python run");
  r=c.compile(PYTHON,"raise Exception('should not run')\n","",false);ok(r.success()&&!r.runtime(),"Python syntax-only does not execute");
  r=c.compile(PYTHON,"print(int(input())*2)\n","12\n",true);ok(r.success()&&r.output().strip().equals("24"),"Python stdin");
  error(PYTHON,"if True:\nprint('hello')\n","Indentation error",2,false);
  error(PYTHON,"print(marks)\n","Undefined name",1,true);
  error(PYTHON,"print(5/0)\n","Division by zero",1,true);
  error(PYTHON,"print([1,2][5])\n","Index out of range",1,true);
  error(PYTHON,"if True\n    print(1)\n","Syntax error",1,false);
  r=c.compile(C,"#include <stdio.h>\nint main(void){printf(\"Hello Buddy\\n\");return 0;}","",true);ok(r.success()&&r.output().strip().equals("Hello Buddy"),"C build and run");
  r=c.compile(C,"int main(void){return 1;}","",false);ok(r.success()&&!r.runtime(),"C build only does not run");
  r=c.compile(C,"#include <stdio.h>\nint main(void){int n;scanf(\"%d\",&n);printf(\"%d\\n\",n*2);return 0;}","12\n",true);ok(r.success()&&r.output().strip().equals("24"),"C stdin");
  r=c.compile(C,MultiPanel.example(C),"",true);ok(!r.success()&&!r.runtime()&&r.line()>0&&MultiRules.explain(C,r).category().equals("Missing semicolon"),"C semicolon");
  error(C,"int main(void){return marks;}","Undeclared identifier",1,false);
  error(C,"int main(void){printf(\"Hi\");return 0;}","Missing stdio declaration",1,false);
  r=c.compile(C,"int main(void){return 3;}","",true);ok(!r.success()&&r.runtime()&&r.diagnostic().contains("status 3"),"C nonzero exit");
  r=c.compile(PYTHON,"while True: pass\n","",true);ok(!r.success()&&r.runtime()&&r.diagnostic().contains("5-second"),"Python timeout");
  System.out.println("ALL "+n+" MULTI-LANGUAGE CHECKS PASSED");
 }
}
