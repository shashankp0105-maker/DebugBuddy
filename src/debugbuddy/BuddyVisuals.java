package debugbuddy;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.*;
import java.util.regex.*;

/** Dependency-free visual components for the Java Swing workspace. */
final class BuddyVisuals {
    static final Color INK=new Color(12,16,29), WHITE=new Color(232,238,255), VIOLET=new Color(179,159,255), MINT=new Color(103,239,191), PINK=new Color(255,123,157);
    static final class CodeEditor extends JTextPane {
        private static final Pattern TOKENS=Pattern.compile("//[^\\n]*|/\\*[\\s\\S]*?(?:\\*/|\\z)|\"\"\"[\\s\\S]*?(?:\"\"\"|\\z)|\"(?:\\\\.|[^\"\\\\\\n])*\"?|\u0027(?:\\\\.|[^\u0027\\\\\\n])*\u0027?|\\b(?:abstract|assert|boolean|break|byte|case|catch|char|class|const|continue|default|do|double|else|enum|extends|final|finally|float|for|if|implements|import|instanceof|int|interface|long|native|new|package|private|protected|public|return|short|static|super|switch|synchronized|this|throw|throws|transient|try|void|volatile|while|record|sealed|permits|var|yield|null|true|false)\\b|\\b\\d+(?:\\.\\d+)?\\b|\\b[A-Z][\\w$]*\\b");
        private final javax.swing.Timer timer=new javax.swing.Timer(100,e->colorize());
        CodeEditor(){setFont(new Font("Monospaced",Font.PLAIN,14));setBackground(INK);setForeground(WHITE);setCaretColor(MINT);setSelectionColor(new Color(64,57,105));setSelectedTextColor(WHITE);timer.setRepeats(false);getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){public void insertUpdate(javax.swing.event.DocumentEvent e){timer.restart();}public void removeUpdate(javax.swing.event.DocumentEvent e){timer.restart();}public void changedUpdate(javax.swing.event.DocumentEvent e){}});}
        int getLineCount(){return getDocument().getDefaultRootElement().getElementCount();}
        int getLineStartOffset(int line){return getDocument().getDefaultRootElement().getElement(line).getStartOffset();}
        int getLineEndOffset(int line){return Math.min(getDocument().getLength(),getDocument().getDefaultRootElement().getElement(line).getEndOffset());}
        @Override public boolean getScrollableTracksViewportWidth(){return getParent() instanceof JViewport v && getUI().getPreferredSize(this).width<=v.getWidth();}
        @Override public void setSize(Dimension d){if(getParent() instanceof JViewport v)d.width=Math.max(d.width,v.getWidth());super.setSize(d);}
        void colorize(){StyledDocument d=getStyledDocument();String s=getText();SimpleAttributeSet base=new SimpleAttributeSet();StyleConstants.setForeground(base,WHITE);d.setCharacterAttributes(0,d.getLength(),base,true);if(s.length()>100000)return;Matcher m=TOKENS.matcher(s);while(m.find()){String t=m.group();Color c=t.startsWith("/")?new Color(121,148,165):t.startsWith("\"")||t.startsWith("'")?MINT:Character.isDigit(t.charAt(0))?new Color(255,194,122):Character.isUpperCase(t.charAt(0))?new Color(115,214,255):VIOLET;SimpleAttributeSet a=new SimpleAttributeSet();StyleConstants.setForeground(a,c);d.setCharacterAttributes(m.start(),m.end()-m.start(),a,false);}}
    }
    static final class Mascot extends JComponent {
        private String mood="ready";private int tick, celebration; private final javax.swing.Timer timer;
        Mascot(){setPreferredSize(new Dimension(82,76));setMinimumSize(new Dimension(82,76));setMaximumSize(new Dimension(82,76));setToolTipText("Buddy reacts to your compiler results");timer=new javax.swing.Timer(80,e->{tick++;if(celebration>0)celebration--;repaint();});}
        @Override public void addNotify(){super.addNotify();timer.start();}
        @Override public void removeNotify(){timer.stop();super.removeNotify();}
        void mood(String value){if(!mood.equals(value)&&value.equals("success"))celebration=35;mood=value;repaint();}
        String mood(){return mood;}
        @Override protected void paintComponent(Graphics g){Graphics2D p=(Graphics2D)g.create();p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);p.scale(getWidth()/82.0,getHeight()/76.0);int y=(int)Math.round(Math.sin(tick*.18)*2);Color a=mood.equals("error")?PINK:mood.equals("success")?MINT:VIOLET;p.setColor(new Color(a.getRed(),a.getGreen(),a.getBlue(),35));p.fillOval(5,3,72,70);p.setStroke(new BasicStroke(2.5f));p.setColor(a);p.drawLine(41,19+y,41,10+y);p.fillOval(37,5+y,8,8);p.fillRoundRect(10,24+y,62,43,19,19);p.setColor(INK);p.fillRoundRect(16,30+y,50,27,12,12);p.setColor(a);boolean blink=tick%60==0;for(int x:new int[]{27,49}){if(blink)p.fillRoundRect(x,42+y,7,2,2,2);else if(mood.equals("error")){p.drawLine(x,38+y,x+7,44+y);p.drawLine(x,44+y,x+7,38+y);}else p.fillRoundRect(x,37+y,7,10,5,5);}if(mood.equals("success"))p.drawArc(34,43+y,15,10,180,180);else p.drawLine(37,51+y,44,51+y);if(celebration>0){for(int i=0;i<9;i++){double angle=i*2*Math.PI/9;int r=30+(35-celebration)/3;int x=41+(int)(r*Math.cos(angle)),z=37+(int)(r*Math.sin(angle));p.setColor(i%2==0?MINT:VIOLET);p.fillOval(x,z,4,4);}}p.dispose();}
    }
    static String joke(ErrorEngine.Rule r,int variant){String[] alternatives=switch(r.title()){
        case "Missing semicolon" -> new String[]{"Java read your statement and said: nice story, where's the full stop?", "Your semicolon took a lab break without permission.","Plot twist: the smallest character in the room controls the whole statement."};
        case "Array index out of bounds" -> new String[]{"Three seats in the lab. Your code booked seat six.","The array has a guest list. That index is not on it.","Your array is not an unlimited buffet. Check the available slots."};
        case "Cannot find symbol" -> new String[]{"That variable is absent from today's attendance register.","Java searched the entire group chat. Nobody knows that name."};
        case "Null pointer" -> new String[]{"You pressed the doorbell of a house that does not exist.","Your reference is an empty lunchbox. There is no object inside."};
        case "Arithmetic exception" -> new String[]{"Integer division by zero just broke the calculator's brain.","Zero asked to be the divisor. Java declined the invitation."};
        case "Incompatible types" -> new String[]{"You tried to park a bus in a bicycle rack. Check the type.","These types are not a match. Java refuses the blind date."};
        default -> new String[]{"The compiler has filed a bug report. Detective Buddy needs your clues.","The code took a wrong turn. Follow the diagnostic, not the panic."};};
        int n=Math.floorMod(variant,alternatives.length+1);return n==0?r.joke():alternatives[n-1];}
    static String[] meme(ErrorEngine.Rule r){return switch(r.title()){
        case "Missing semicolon" -> new String[]{"ME: It's just one tiny character.","JAVA: I am once again asking for a semicolon.","LESSON: "+r.memory()};
        case "Array index out of bounds" -> new String[]{"ME: The array surely has another seat.","ARRAY: Sorry, all valid indices are accounted for.","LESSON: "+r.memory()};
        case "Cannot find symbol" -> new String[]{"ME: Calls a variable by name.","COMPILER: New phone, who dis?","LESSON: "+r.memory()};
        case "Null pointer" -> new String[]{"ME: Accesses an object.","REFERENCE: There is no object here.","LESSON: "+r.memory()};
        default -> new String[]{"ME: This should work.","COMPILER: "+r.joke(),"LESSON: "+r.memory()};};}
    static final class MemeCard extends JPanel {
        MemeCard(ErrorEngine.Rule r){super(new GridLayout(3,1,0,8));setBackground(INK);setBorder(BorderFactory.createEmptyBorder(12,12,12,12));String[] lines=meme(r);for(int i=0;i<lines.length;i++){JTextArea a=new JTextArea(lines[i]);a.setEditable(false);a.setFocusable(false);a.setLineWrap(true);a.setWrapStyleWord(true);a.setFont(new Font("SansSerif",Font.BOLD,17));a.setBackground(new Color(30,36,56));a.setForeground(i==2?MINT:i==1?PINK:WHITE);a.setBorder(BorderFactory.createEmptyBorder(12,14,12,14));add(a);}setPreferredSize(new Dimension(500,275));}
    }
    static final class SoftButton extends JButton {
        SoftButton(String s){super(s);setContentAreaFilled(false);setOpaque(false);setBorderPainted(false);setRolloverEnabled(true);}
        @Override protected void paintComponent(Graphics g){Graphics2D p=(Graphics2D)g.create();p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);Color c=getBackground();if(!isEnabled())c=new Color(32,37,52);else if(getModel().isPressed())c=c.darker();else if(getModel().isRollover())c=c.brighter();p.setColor(c);p.fillRoundRect(0,0,getWidth(),getHeight(),14,14);if(hasFocus()){p.setColor(MINT);p.drawRoundRect(1,1,getWidth()-3,getHeight()-3,14,14);}p.dispose();super.paintComponent(g);}
    }
    static final class SoftPanel extends JPanel {
        SoftPanel(){super(new BorderLayout(0,10));setOpaque(false);}
        @Override protected void paintComponent(Graphics g){Graphics2D p=(Graphics2D)g.create();p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);p.setColor(getBackground());p.fillRoundRect(0,0,getWidth(),getHeight(),20,20);p.setColor(new Color(48,56,80));p.drawRoundRect(0,0,getWidth()-1,getHeight()-1,20,20);p.dispose();super.paintComponent(g);}
    }
}
