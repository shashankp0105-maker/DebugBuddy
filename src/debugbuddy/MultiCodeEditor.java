package debugbuddy;

import javax.swing.*;
import javax.swing.text.*;
import javax.swing.event.*;
import java.awt.*;
import java.util.regex.*;

/** Lightweight language-aware styling; not a full grammar or parser. */
final class MultiCodeEditor extends JTextPane {
    static final Color STRING=BuddyVisuals.MINT, KEYWORD=BuddyVisuals.VIOLET, COMMENT=new Color(133,157,175), NUMBER=new Color(255,194,122), DIRECTIVE=new Color(115,214,255);
    private static final String STRINGS="\"(?:\\\\.|[^\"\\\\\\n])*\"?|\u0027(?:\\\\.|[^\u0027\\\\\\n])*\u0027?";
    private static final String NUM="\\b(?:0[xX][0-9a-fA-F]+|0[bB][01]+|[0-9]+(?:\\.[0-9]+)?)\\b";
    private static final Pattern PY=Pattern.compile("#[^\\n]*|\"\"\"[\\s\\S]*?(?:\"\"\"|\\z)|'''[\\s\\S]*?(?:'''|\\z)|"+STRINGS+"|\\b(?:False|None|True|and|as|assert|async|await|break|class|continue|def|del|elif|else|except|finally|for|from|global|if|import|in|is|lambda|nonlocal|not|or|pass|raise|return|try|while|with|yield)\\b|"+NUM);
    private static final Pattern C=Pattern.compile("//[^\\n]*|/\\*[\\s\\S]*?(?:\\*/|\\z)|(?m:^[ \\t]*#[^\\n]*)|"+STRINGS+"|\\b(?:auto|break|case|char|const|continue|default|do|double|else|enum|extern|float|for|goto|if|inline|int|long|register|restrict|return|short|signed|sizeof|static|struct|switch|typedef|union|unsigned|void|volatile|while|_Bool|_Alignas|_Alignof|_Atomic|_Generic|_Noreturn|_Static_assert|_Thread_local)\\b|"+NUM);
    private MultiCompiler.Language language=MultiCompiler.Language.PYTHON;
    private final Timer timer=new Timer(110,e->colorize());
    MultiCodeEditor(){setFont(new Font("Monospaced",Font.PLAIN,15));setBackground(BuddyVisuals.INK);setForeground(BuddyVisuals.WHITE);setCaretColor(BuddyVisuals.MINT);setMargin(new Insets(10,10,10,10));timer.setRepeats(false);getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){timer.restart();}public void removeUpdate(DocumentEvent e){timer.restart();}public void changedUpdate(DocumentEvent e){}});}
    void language(MultiCompiler.Language l){language=l;timer.restart();}
    int getLineStartOffset(int n){return getDocument().getDefaultRootElement().getElement(n).getStartOffset();}
    int getLineEndOffset(int n){return Math.min(getDocument().getLength(),getDocument().getDefaultRootElement().getElement(n).getEndOffset());}
    @Override public boolean getScrollableTracksViewportWidth(){return getParent() instanceof JViewport v&&getUI().getPreferredSize(this).width<=v.getWidth();}
    @Override public void setSize(Dimension d){if(getParent() instanceof JViewport v)d.width=Math.max(d.width,v.getWidth());super.setSize(d);}
    void colorize(){StyledDocument d=getStyledDocument();String s=getText();style(d,0,d.getLength(),BuddyVisuals.WHITE);if(s.length()>100000)return;Matcher m=(language==MultiCompiler.Language.PYTHON?PY:C).matcher(s);while(m.find()){String t=m.group(),trim=t.stripLeading();Color c=t.startsWith("//")||t.startsWith("/*")||(language==MultiCompiler.Language.PYTHON&&t.startsWith("#"))?COMMENT:trim.startsWith("#")?DIRECTIVE:t.startsWith("\"")||t.startsWith("'")?STRING:Character.isDigit(t.charAt(0))?NUMBER:KEYWORD;style(d,m.start(),m.end()-m.start(),c);}}
    private static void style(StyledDocument d,int start,int length,Color c){SimpleAttributeSet a=new SimpleAttributeSet();StyleConstants.setForeground(a,c);d.setCharacterAttributes(start,length,a,true);}
}
