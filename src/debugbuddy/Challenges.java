package debugbuddy;
import java.util.List;
public final class Challenges {
    public record Challenge(String title,String description,String hint,String broken,String expected,String input) {}
    public static final List<Challenge> JAVA=List.of(
        new Challenge("01  The missing full stop","Print Hello Buddy exactly once.","Look at the end of the print statement.","public class Main {\n    public static void main(String[] args) {\n        System.out.println(\"Hello Buddy\")\n    }\n}\n","Hello Buddy",""),
        new Challenge("02  Ghost variable","Print the value 90.","Which identifier was declared?","public class Main {\n    public static void main(String[] args) {\n        int marks = 90;\n        System.out.println(mark);\n    }\n}\n","90",""),
        new Challenge("03  The wrong container","Print the integer 25.","Compare the type on both sides of the assignment.","public class Main {\n    public static void main(String[] args) {\n        int age = \"25\";\n        System.out.println(age);\n    }\n}\n","25",""),
        new Challenge("04  Beyond the array","Print the last number of the given array: 30.","The first index is zero.","public class Main {\n    public static void main(String[] args) {\n        int[] a = {10, 20, 30};\n        System.out.println(a[3]);\n    }\n}\n","30",""),
        new Challenge("05  Empty reference","Print the length of the word Buddy (5).","Give the reference a real string before calling length().","public class Main {\n    public static void main(String[] args) {\n        String name = null;\n        System.out.println(name.length());\n    }\n}\n","5",""),
        new Challenge("06  Recursion rescue","Print the factorial of 4 (24).","A factorial needs a reachable base case.","public class Main {\n    static int fact(int n) {\n        return n * fact(n-1);\n    }\n    public static void main(String[] args) {\n        System.out.println(fact(4));\n    }\n}\n","24",""),
        new Challenge("07  Scanner mismatch","Read the supplied integer 12 and print 24.","Check which Scanner method returns an integer.","import java.util.Scanner;\npublic class Main {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        int n = sc.nextLine();\n        System.out.println(n * 2);\n    }\n}\n","24","12\n"),
        new Challenge("08  The return promise","Return and print the sum of 3 and 4.","The method must return its computed value.","public class Main {\n    static int add(int a, int b) {\n        int sum = a + b;\n    }\n    public static void main(String[] args) {\n        System.out.println(add(3,4));\n    }\n}\n","7","")
    );
    public static final List<Challenge> PYTHON=List.of(
        new Challenge("Python 01  Indentation station","Print Hello Buddy.","Indent the body of the if statement.","if True:\nprint('Hello Buddy')\n","Hello Buddy",""),
        new Challenge("Python 02  Colon on leave","Print Ready.","An if header needs a colon.","if True\n    print('Ready')\n","Ready",""),
        new Challenge("Python 03  Ghost name","Print 90.","Use the name that was assigned.","marks = 90\nprint(mark)\n","90",""),
        new Challenge("Python 04  List limits","Print the last element, 30.","The last nonnegative index is length minus one.","items = [10, 20, 30]\nprint(items[3])\n","30",""),
        new Challenge("Python 05  Pizza division","Divide 12 by 3 and print 4.","Change the denominator to the required divisor.","a = 12\nb = 0\nprint(a // b)\n","4",""),
        new Challenge("Python 06  Type tangle","Add 1 to the numeric value 25 and print 26.","Convert the string to an integer before adding.","age = '25'\nprint(age + 1)\n","26",""),
        new Challenge("Python 07  Module meetup","Use math.sqrt to print 5.0.","Check the standard library module name.","import maths\nprint(maths.sqrt(25))\n","5.0",""),
        new Challenge("Python 08  Input rescue","Read 12 and print twice its value.","Convert input text to an integer.","n = input()\nprint(n * 2)\n","24","12\n")
    );
    public static final List<Challenge> C=List.of(
        new Challenge("C 01  Missing full stop","Print Hello Buddy.","End the printf statement with a semicolon.","#include <stdio.h>\nint main(void) {\n    printf(\"Hello Buddy\\n\")\n    return 0;\n}\n","Hello Buddy",""),
        new Challenge("C 02  Header invitation","Print Hello.","Include the header declaring printf.","int main(void) {\n    printf(\"Hello\\n\");\n    return 0;\n}\n","Hello",""),
        new Challenge("C 03  Ghost identifier","Print 90.","Use the variable declared above.","#include <stdio.h>\nint main(void) {\n    int marks = 90;\n    printf(\"%d\\n\", mark);\n    return 0;\n}\n","90",""),
        new Challenge("C 04  Linker promise","Define add and print 7.","Supply the function definition matching its declaration.","#include <stdio.h>\nint add(int a, int b);\nint main(void) {\n    printf(\"%d\\n\", add(3, 4));\n    return 0;\n}\n","7",""),
        new Challenge("C 05  Header typo","Print 5.","Correct the header spelling.","#include <stdoi.h>\nint main(void) {\n    printf(\"5\\n\");\n    return 0;\n}\n","5",""),
        new Challenge("C 06  Bracket trouble","Print 25.","Close the parenthesized argument list.","#include <stdio.h>\nint main(void) {\n    printf(\"%d\\n\", 25;\n    return 0;\n}\n","25",""),
        new Challenge("C 07  Loop rescue","Print 1, 2, and 3 on separate lines.","Stop after the third iteration.","#include <stdio.h>\nint main(void) {\n    for (int i = 1; i < 3; i++) { printf(\"%d\\n\", i); }\n    return 0;\n}\n","1\n2\n3",""),
        new Challenge("C 08  Input arithmetic","Read 12 and print 24.","Multiply the input by two.","#include <stdio.h>\nint main(void) {\n    int n;\n    if (scanf(\"%d\", &n) != 1) return 1;\n    printf(\"%d\\n\", n + 2);\n    return 0;\n}\n","24","12\n")
    );
    public static final List<Challenge> ALL=java.util.stream.Stream.of(JAVA,PYTHON,C).flatMap(List::stream).toList();
    public static String language(Challenge c){return PYTHON.contains(c)?"Python":C.contains(c)?"C":"Java";}
    static MultiCompiler.Language multiLanguage(Challenge c){if(PYTHON.contains(c))return MultiCompiler.Language.PYTHON;if(C.contains(c))return MultiCompiler.Language.C;throw new IllegalArgumentException("Not a Python/C mission");}
    static boolean passes(Challenge c,MultiCompiler.Result r){return !JAVA.contains(c)&&r.success()&&r.runtime()&&r.output().strip().replace("\r\n","\n").equals(c.expected());}
    public static boolean passes(Challenge c,CompilerService.Result result){return JAVA.contains(c)&&result.success()&&result.ran()&&result.output().strip().replace("\r\n","\n").equals(c.expected());}
}
