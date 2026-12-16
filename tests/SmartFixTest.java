package debugbuddy;
public final class SmartFixTest {
    static void check(boolean b,String message){if(!b)throw new AssertionError(message);System.out.println("PASS  "+message);}
    public static void main(String[] args)throws Exception {
        var compiler=new CompilerService();String broken=Challenges.ALL.get(0).broken();var issue=compiler.compile(broken,"",false).issues().get(0);
        var proposal=SmartFix.suggest(broken,issue).orElseThrow();
        check(proposal.source().equals(broken.replace("\"Hello Buddy\")","\"Hello Buddy\");")),"Semicolon inserted at actual diagnostic column; rest preserved");
        var result=compiler.compile(proposal.source(),"",false);check(result.success()&&!result.ran(),"Candidate verified without executing");
        check(compiler.compile(proposal.source(),"",true).output().strip().equals("Hello Buddy"),"Verified sample produces intended output");
        check(SmartFix.suggest(broken,new CompilerService.Issue("java.lang.ArrayIndexOutOfBoundsException","Index 5 out of bounds",3,-1,true)).isEmpty(),"No arbitrary runtime repair");
        check(SmartFix.suggest(broken,new CompilerService.Issue("compiler.err.expected","';' expected",3,999,false)).isEmpty(),"Invalid diagnostic rejected");
        check(SmartFix.suggest(broken,new CompilerService.Issue("compiler.err.cant.resolve","cannot find symbol",3,4,false)).isEmpty(),"Unsupported diagnostic uses manual/AI path");
        check(SmartFix.verificationText(result).contains("not executed"),"Compiler-only limitation explicit");
        check(SmartFix.verificationText(compiler.compile(broken,"",false)).contains("FAILED"),"Invalid candidate rejected");
        check(Extras.parseRepair("{\"response\":"+Extras.quote("```java\n"+proposal.source()+"```")+",\"done_reason\":\"stop\"}",broken).equals(proposal.source()),"Fenced AI candidate parsed");
        boolean rejected=false;try{Extras.parseRepair("{\"response\":\"partial\",\"done_reason\":\"length\"}",broken);}catch(java.io.IOException e){rejected=true;}check(rejected,"Truncated AI candidate rejected");
        rejected=false;try{Extras.parseRepair("{\"response\":"+Extras.quote(broken)+"}",broken);}catch(java.io.IOException e){rejected=true;}check(rejected,"Unchanged AI candidate rejected");
    }
}
