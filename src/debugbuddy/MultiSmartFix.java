package debugbuddy;

import java.util.Optional;
import java.util.regex.Pattern;

/** Small, diagnostic-specific proposals. Always check the full candidate before applying. */
final class MultiSmartFix {
    record Proposal(String source, String explanation) {}
    static Optional<Proposal> suggest(MultiCompiler.Language lang, String source, MultiCompiler.Result issue) {
        if (issue.success() || issue.runtime()) return Optional.empty();
        String category=MultiRules.explain(lang,issue).category();
        String[] lines=source.split("\n",-1); int i=issue.line()-1;
        if(lang==MultiCompiler.Language.C && category.equals("Missing stdio declaration") && !Pattern.compile("(?m)^\\s*#\\s*include\\s*[<\"]stdio\\.h[>\"]").matcher(source).find())
            return Optional.of(new Proposal("#include <stdio.h>\n"+source,"Add the standard header that declares printf."));
        if(i<0||i>=lines.length)return Optional.empty();
        if(lang==MultiCompiler.Language.PYTHON){
            if(category.equals("Indentation error") && issue.diagnostic().contains("expected an indented block") && i>0){
                String previous=lines[i-1], line=lines[i];
                if(previous.stripTrailing().endsWith(":") && !line.isBlank() && !line.stripLeading().startsWith("#") && !previous.contains("\t") && !line.contains("\t") && indent(line)<=indent(previous)){
                    lines[i]=" ".repeat(indent(previous)+4)+line.stripLeading();
                    return proposal(lines,"Indent the first statement of the block by four spaces relative to its header. Review any following statements for intended scope.");
                }
            }
            if(category.equals("Syntax error") && issue.diagnostic().contains("expected ':'")){
                String line=lines[i].stripTrailing();
                if(line.stripLeading().matches("(?:if|elif|else|for|while|def|class|try|except|finally|with)\\b.*") && !line.endsWith(":") && !line.contains("#") && !line.endsWith("\\")){
                    lines[i]=line+":";return proposal(lines,"Add the colon that opens the Python block.");
                }
            }
        } else if(category.equals("Missing semicolon")) {
            for(int j=i;j>=Math.max(0,i-1);j--){
                String line=lines[j].stripTrailing(), s=line.stripLeading();
                // Restrict to simple single-line call/assignment/return statements; avoid comments and control headers.
                if(s.isEmpty()||s.startsWith("#")||s.contains("//")||s.contains("/*")||s.endsWith(";")||s.endsWith("{")||s.endsWith("}")||s.matches("(?:if|for|while|switch|else|do)\\b.*"))continue;
                if(s.matches("[A-Za-z_]\\w*\\s*\\(.*\\)") || s.matches("(?:[A-Za-z_]\\w*\\s+)?[A-Za-z_]\\w*\\s*=\\s*.+") || s.matches("return\\s+.+")){
                    lines[j]=line+";";return proposal(lines,"Add a missing statement terminator. Inspect the entire change and verify the build.");
                }
            }
        }
        return Optional.empty();
    }
    private static int indent(String line){return line.length()-line.stripLeading().length();}
    private static Optional<Proposal> proposal(String[] lines,String explanation){return Optional.of(new Proposal(String.join("\n",lines),explanation));}
}
