package debugbuddy;
public final class StudioTest {
 public static void main(String[] args){
  var engine=new ErrorEngine();var issue=new CompilerService.Issue("compiler.err.expected","';' expected",3,42,false);var rule=engine.classify(issue);
  if(BuddyVisuals.joke(rule,0).equals(BuddyVisuals.joke(rule,1)))throw new AssertionError("Roast variety");
  if(!BuddyVisuals.meme(rule)[2].contains(rule.memory()))throw new AssertionError("Meme lesson");
  String p=Extras.buildPrompt(issue,ErrorEngine.Mode.ROAST,"System.out.println(\"hello\")");
  if(!p.contains("System.out.println")||!p.contains("Line: 3"))throw new AssertionError("Source aware prompt");
  if(!Extras.buildPrompt(issue,ErrorEngine.Mode.HINT,null).contains("No source supplied"))throw new AssertionError("Diagnostic only");
  var r=new CompilerService().compile("class Main { public static void main(String[] a){ System.out.println(System.getenv(\"DEBUGBUDDY_DB_PASSWORD\")); }}","",true);
  if(!r.success()||!r.output().strip().equals("null"))throw new AssertionError("Credential env inherited");
  System.out.println("PASS  5 studio checks: roast variety, meme lesson, source prompt, diagnostic-only prompt, child environment filtering");
 }
}
