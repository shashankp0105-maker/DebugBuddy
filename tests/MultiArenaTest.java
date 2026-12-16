package debugbuddy;
import java.nio.file.*;import java.util.*;
public class MultiArenaTest {
 static int n; static void check(boolean b,String s){if(!b)throw new AssertionError(s);n++;System.out.println("PASS "+s);}
 public static void main(String[] args)throws Exception{Path dir=Files.createTempDirectory("db43-progress");try{var store=new ProgressStore(dir);var compiler=new MultiCompiler();var owner="Student";var legacy=Challenges.JAVA.get(0);var j=new CompilerService();store.record(owner,legacy,j.compile(legacy.broken().replace("\"Hello Buddy\")","\"Hello Buddy\");"),"",true));check(store.load(owner).xp()==100,"Existing Java reward preserved");
 var fixed=List.of("if True:\n    print('Hello Buddy')\n",
"if True:\n    print('Ready')\n",
"marks = 90\nprint(marks)\n",
"items = [10, 20, 30]\nprint(items[2])\n",
"a = 12\nb = 3\nprint(a // b)\n",
"age = '25'\nprint(int(age) + 1)\n",
"import math\nprint(math.sqrt(25))\n",
"n = int(input())\nprint(n * 2)\n",
"#include <stdio.h>\nint main(void) {\n    printf(\"Hello Buddy\\n\");\n    return 0;\n}\n",
"#include <stdio.h>\nint main(void) {\n    printf(\"Hello\\n\");\n    return 0;\n}\n",
"#include <stdio.h>\nint main(void) {\n    int marks = 90;\n    printf(\"%d\\n\", marks);\n    return 0;\n}\n",
"#include <stdio.h>\nint add(int a, int b) { return a + b; }\nint main(void) {\n    printf(\"%d\\n\", add(3, 4));\n    return 0;\n}\n",
"#include <stdio.h>\nint main(void) {\n    printf(\"5\\n\");\n    return 0;\n}\n",
"#include <stdio.h>\nint main(void) {\n    printf(\"%d\\n\", 25);\n    return 0;\n}\n",
"#include <stdio.h>\nint main(void) {\n    for (int i = 1; i <= 3; i++) { printf(\"%d\\n\", i); }\n    return 0;\n}\n",
"#include <stdio.h>\nint main(void) {\n    int n;\n    if (scanf(\"%d\", &n) != 1) return 1;\n    printf(\"%d\\n\", n * 2);\n    return 0;\n}\n");
 var tasks=Challenges.ALL.subList(8,24);check(Challenges.ALL.size()==24,"24 unique missions");
 var rec=ProgressStore.recommend(store.load(owner),List.of(new HistoryStore.Entry(owner,"now","Python: Index out of range","Python: Indexing","error",2)));check(rec.orElseThrow().challenge().equals(Challenges.PYTHON.get(3)),"Language-specific recommendation");
 for(int i=0;i<tasks.size();i++){var c=tasks.get(i);var lang=Challenges.multiLanguage(c);var broken=compiler.compile(lang,c.broken(),c.input(),true);check(!store.record(owner,c,broken).passed(),"Broken or wrong output rejected: "+c.title());var result=compiler.compile(lang,fixed.get(i),c.input(),true);check(store.record(owner,c,result).newlyCompleted(),"Corrected mission passes: "+c.title()+" / "+result.output());check(!store.record(owner,c,result).newlyCompleted(),"Replay grants no extra XP: "+c.title());}
 var p=new ProgressStore(dir).load(owner);check(p.xp()==1700&&p.count("Java")==1&&p.count("Python")==8&&p.count("C")==8,"Cross-language persistence and counts");check(p.badges().containsAll(List.of("Python Champion","C Champion")),"Track badges");check(store.load("Other").xp()==0,"Profile isolation");var full=new ProgressStore.Snapshot(new HashSet<>(Challenges.ALL.stream().map(Challenges.Challenge::title).toList()));check(full.xp()==2400&&full.level()==13&&full.coverage()==100&&full.badges().contains("Arena Champion"),"Full arena 2400 XP and level 13");check(ProgressStore.recommend(full,List.of()).isEmpty(),"No unfinished mission");System.out.println(n+" checks passed");}finally{try(var files=Files.walk(dir)){for(var f:files.sorted(Comparator.reverseOrder()).toList())Files.deleteIfExists(f);}}}
}
