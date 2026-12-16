package debugbuddy;
import java.nio.file.*;
import java.util.*;
public final class SmokeTest {
 static int tests=0;
 static CompilerService c=new CompilerService(); static ErrorEngine e=new ErrorEngine();
 static void check(boolean ok,String message){tests++;if(!ok)throw new AssertionError(message);System.out.println("PASS  "+message);}
 static String src(String statements){return "public class Main { public static void main(String[] args) { "+statements+" } }";}
 static void issue(String code,String title,boolean runtime){var r=c.compile(code,"",true);check(!r.success()&&!r.issues().isEmpty()&&e.classify(r.issues().get(0)).title().equals(title)&&r.issues().get(0).runtime()==runtime,title+" | "+r.issues());}
 public static void main(String[] args)throws Exception{
  var r=c.compile(src("System.out.println(42);"),"",true);check(r.success()&&r.output().strip().equals("42"),"Successful compile and run");
  r=c.compile(src("System.out.println(42);"),"",false);check(r.success()&&!r.ran(),"Compile only");
  r=c.compile("package demo; public class Example { public static void main(String[] args){System.out.println(7);} }","",true);check(r.success()&&r.output().strip().equals("7"),"Package and class detection");
  r=c.compile("import java.util.Scanner;"+src("Scanner s=new Scanner(System.in);System.out.println(s.nextInt()*2);"),"12\n",true);check(r.success()&&r.output().strip().equals("24"),"Scanner input");
  issue(src("System.out.println(42)"),"Missing semicolon",false);
  issue(src("System.out.println(missing);"),"Cannot find symbol",false);
  issue(src("int n=\"hi\";"),"Incompatible types",false);
  issue("public class Main { public static void main(String[] a) {", "Unclosed or misplaced block",false);
  issue(src("String x=\"hello;"),"Unclosed string literal",false);
  issue(src("int n=1; int n=2;"),"Duplicate declaration",false);
  issue("public class Main { int x; public static void main(String[] a){System.out.println(x);} }","Non-static reference",false);
  issue("public class Main { static int x(){} public static void main(String[] a){} }","Missing or invalid return",false);
  issue(src("int x; System.out.println(x);"),"Uninitialized variable",false);
  issue(src("Thread.sleep(1);"),"Unhandled checked exception",false);
  issue(src("int[] a={1};System.out.println(a[2]);"),"Array index out of bounds",true);
  issue(src("String a=null;System.out.println(a.length());"),"Null pointer",true);
  issue(src("int a=0;System.out.println(1/a);"),"Arithmetic exception",true);
  issue(src("Integer.parseInt(\"a\");"),"Invalid number format",true);
  issue(src("new java.util.Scanner(System.in).nextInt();"),"Invalid or exhausted input",true);
  issue(src("\"abc\".charAt(4);"),"Index out of bounds",true);
  issue(src("Object n=1;String t=(String)n;"),"Invalid class cast",true);
  issue("public class Main { static void go(){go();} public static void main(String[] a){go();} }","Stack overflow",true);
  issue(src("while(true){}"),"Execution timed out",true);
  issue("class NoMain {}","Main method missing",true);
  var sample=c.compile(Challenges.ALL.get(0).broken(),"",true);check(sample.issues().get(0).line()==3,"Exact diagnostic line");
  var rule=e.classify(sample.issues().get(0));for(var m:ErrorEngine.Mode.values())check(!rule.explain(m).isBlank(),"Explanation mode: "+m);
  check(!rule.explain(ErrorEngine.Mode.HINT).contains("System.out.println"),"Hint does not show correction");
  Path dir=Files.createTempDirectory("buddy-test-");try{var h=HistoryStore.local(dir.resolve("history.tsv"));h.add(HistoryStore.from("A",sample.issues(),e));h.add(HistoryStore.from("A",sample.issues(),e));h.add(HistoryStore.from("B",sample.issues(),e));check(h.list("A").size()==2&&h.list("B").size()==1,"Persistent per-profile history");check(HistoryStore.local(dir.resolve("history.tsv")).list("A").size()==2,"Reload history from disk");h.clear("A");check(h.list("A").isEmpty()&&h.list("B").size()==1,"Clear one profile only");}finally{Files.deleteIfExists(dir.resolve("history.tsv"));Files.deleteIfExists(dir);}
  for(var challenge:Challenges.JAVA)check(!Challenges.passes(challenge,c.compile(challenge.broken(),challenge.input(),true)),"Broken challenge rejected: "+challenge.title());
  check(Challenges.passes(Challenges.ALL.get(0),c.compile(Challenges.ALL.get(0).broken().replace("\"Hello Buddy\")","\"Hello Buddy\");"),"",true)),"Fixed challenge accepted");
  check(!Challenges.passes(Challenges.ALL.get(0),c.compile(src("System.out.println(1);"),"",true)),"Wrong output rejected");
  check(Extras.unescape("a\\n\\u0042\\\"").equals("a\nB\""),"Local AI JSON decode");
  System.out.println("ALL "+tests+" CHECKS PASSED");
 }
}
