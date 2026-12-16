package debugbuddy;
import java.nio.file.*;
import java.util.*;
public final class ProgressTest {
    static void check(boolean condition,String name){if(!condition)throw new AssertionError(name);System.out.println("PASS  "+name);}
    public static void main(String[] args)throws Exception{
        Path dir=Files.createTempDirectory("buddy-progress-");
        try{
            var store=new ProgressStore(dir);var compiler=new CompilerService();var c=Challenges.ALL.get(0);
            check(store.load("A").xp()==0&&store.load("A").level()==1,"New profile starts at zero XP, level 1");
            var failed=compiler.compile(c.broken(),c.input(),true);
            check(!store.record("A",c,failed).passed()&&store.load("A").count()==0,"Failed compilation earns no XP");
            var corrected=c.broken().replace("\"Hello Buddy\")","\"Hello Buddy\");");
            check(!store.record("A",c,compiler.compile(corrected,"",false)).passed(),"Compile-only is not a mission pass");
            var wrong=compiler.compile(corrected.replace("Hello Buddy","Wrong"),"",true);
            check(!store.record("A",c,wrong).passed(),"Wrong output earns no XP");
            var passed=compiler.compile(corrected,"",true);var first=store.record("A",c,passed);
            check(first.newlyCompleted()&&first.snapshot().xp()==100&&first.snapshot().badges().contains("First Fix"),"First real mission pass gives 100 XP and badge");
            check(!store.record("A",c,passed).newlyCompleted()&&store.load("A").xp()==100,"Repeating mission cannot farm XP");
            check(new ProgressStore(dir).load("A").xp()==100,"Progress survives new store instance");
            check(store.load("B").xp()==0,"Profiles isolated");
            var entries=List.of(new HistoryStore.Entry("A","now","Array index out of bounds","Array indexing","error",4));
            check(ProgressStore.recommend(store.load("A"),entries).orElseThrow().challenge().equals(Challenges.ALL.get(3)),"Recommendation follows error concept");
            check(ProgressStore.recommend(store.load("A"),List.of()).orElseThrow().challenge().equals(Challenges.ALL.get(1)),"Default recommendation skips completed mission");
            String[] fixes={corrected,Challenges.ALL.get(1).broken().replace("println(mark)","println(marks)"),Challenges.ALL.get(2).broken().replace("\"25\"","25"),Challenges.ALL.get(3).broken().replace("a[3]","a[2]"),Challenges.ALL.get(4).broken().replace("= null","= \"Buddy\""),Challenges.ALL.get(5).broken().replace("return n * fact(n-1);","return n <= 1 ? 1 : n * fact(n-1);"),Challenges.ALL.get(6).broken().replace("nextLine()","nextInt()"),Challenges.ALL.get(7).broken().replace("int sum = a + b;","int sum = a + b; return sum;")};
            for(int i=1;i<fixes.length;i++){var ch=Challenges.ALL.get(i);var award=store.record("A",ch,compiler.compile(fixes[i],ch.input(),true));check(award.newlyCompleted(),"Actual corrected mission passes: "+ch.title());if(i==1)check(award.snapshot().level()==2,"Level 2 at 200 XP");}
            var full=store.load("A");check(full.xp()==800&&full.level()==5&&full.coverage()==33&&full.badges().contains("Java Champion"),"Java track grants 800 XP, level 5 and Java Champion");
            check(ProgressStore.recommend(full,entries).isPresent(),"Other tracks remain available");
            check(store.load("B").completed().isEmpty(),"Other profile remains untouched");
        }finally{try(var paths=Files.walk(dir)){for(var p:paths.sorted(Comparator.reverseOrder()).toList())Files.deleteIfExists(p);}}
    }
}
