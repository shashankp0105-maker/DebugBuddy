package debugbuddy;

import java.util.Locale;

final class MultiRules {
    record Lesson(String category,String concept,String roast,String cause,String hint,String example,String memory) {}
    static Lesson explain(MultiCompiler.Language l,MultiCompiler.Result r){
        String d=r.diagnostic().toLowerCase(Locale.ROOT);
        if(d.startsWith("tool unavailable")||d.startsWith("enter source")||d.startsWith("source exceeds"))return lesson("Tool / input issue","Setup","Buddy can't start the lab without its tools.","The interpreter/compiler or input is unavailable.","Check the tool version and PATH.","Use Check tools before compiling.","Tool setup is separate from code errors.");
        if(d.contains("exceeded the")&&d.contains("limit"))return lesson("Time limit","Loops and input","Your loop missed the last bus home.","The check or program did not finish within the allowed time.","Check loop exit conditions and required input.","Supply stdin or correct the loop condition.","Every loop needs an exit plan.");
        if(l==MultiCompiler.Language.PYTHON){
            if(d.contains("indentationerror")||d.contains("taberror"))return lesson("Indentation error","Blocks","Python's classroom assembly requires straight lines!","Python uses indentation to define blocks.","Look at the indentation after a colon and align statements in the same block.","if True:\n    print('Hello')","Four spaces per indentation level is the usual style.");
            if(d.contains("nameerror"))return lesson("Undefined name","Names and scope","You called a student who isn't on the attendance list.","A name is not defined in the current scope.","Check spelling and declare or assign the name before using it.","marks = 90\nprint(marks)","Define before you use.");
            if(d.contains("zerodivisionerror"))return lesson("Division by zero","Arithmetic","Even Buddy can't share pizza with zero people.","The divisor is zero.","Check the denominator before division.","if b != 0:\n    print(a / b)","Zero is not a valid divisor.");
            if(d.contains("indexerror"))return lesson("Index out of range","Indexing","Three seats, and you're looking for seat six!","The requested sequence index is outside its allowed range.","Check the length and index; remember zero-based indexing.","items = [1, 2, 3]\nprint(items[2])","Last nonnegative index = length - 1.");
            if(d.contains("typeerror")||d.contains("valueerror"))return lesson("Type or value error","Data types","Your data types are arguing over the group project.","An operation received an unsuitable type or value.","Inspect the operands and check conversions.","int('42') + 1","Convert intentionally, not blindly.");
            if(d.contains("syntaxerror"))return lesson("Syntax error","Syntax","Python found a plot hole in your script.","The parser cannot understand the syntax near the reported location.","Check colons, quotes, brackets and surrounding lines.","if True:\n    print('Hi')","A colon opens a block; indentation shows it.");
            if(d.contains("modulenotfounderror")||d.contains("importerror"))return lesson("Import error","Modules","Your invited module hasn't arrived at the party.","Python cannot import the requested module or name.","Check the spelling and installed environment.","import math","Imports must exist in the interpreter you run.");
        }else{
            if(d.contains("implicit declaration of function")&&d.contains("printf"))return lesson("Missing stdio declaration","Headers","You invited printf without its invitation letter.","The compiler has no visible declaration for printf.","Check which header declares the function.","#include <stdio.h>","Headers declare functions before use.");
            if(d.contains("expected")&&(d.contains("';'")||d.contains("‘;’")))return lesson("Missing semicolon","Statement syntax","Your semicolon took a lab break.","A semicolon may be missing near or before the reported line.","Inspect the preceding statement.","printf(\"Hello\\n\");","Semicolons finish many C statements.");
            if(d.contains("undeclared"))return lesson("Undeclared identifier","Names and scope","That variable never signed the attendance sheet.","An identifier has no visible declaration.","Check spelling, declarations and scope.","int marks = 90;","Declare names before use.");
            if(d.contains("undefined reference"))return lesson("Linker error","Linking","The group project has a name but a missing teammate.","The linker cannot find a definition for a referenced symbol.","Check function definitions and linked files.","int main(void) { return 0; }","A declaration is a promise; a definition fulfills it.");
            if(d.contains("no such file or directory"))return lesson("Missing header / file","Headers","The compiler knocked, but nobody was home.","A required file could not be found.","Check include spelling and compiler installation.","#include <stdio.h>","Use installed headers and correct paths.");
            if(d.contains("incompatible")||d.contains("conversion"))return lesson("Type mismatch","Data types","The compiler says these two types are not lab partners.","Types in an operation may be incompatible.","Inspect the declaration and required parameter types.","int marks = 90;","Match the value to its declared type.");
        }
        return lesson(r.runtime()?"Runtime failure":"Build error",r.runtime()?"Runtime debugging":"Syntax / build","Buddy found a plot twist in the program.","The tool reported a failure; inspect the original message. A precise cause is not known.","Read the first relevant diagnostic and isolate the failing statement.","No automatic correction for this diagnostic.","Fix one cause at a time and run again.");
    }
    private static Lesson lesson(String a,String b,String c,String d,String e,String f,String g){return new Lesson(a,b,c,d,e,f,g);}
}
