package debugbuddy;

import javax.swing.*;
import java.awt.*;

/** Offline humor and Kannada learning content for Python and C diagnostics. */
final class MultiHumor {
    record Tips(String cause,String hint,String memory){}
    static String[] alternatives(MultiRules.Lesson r){return switch(r.category()){
        case "Indentation error" -> new String[]{"Python has a seating plan. Your print statement moved to the wrong bench.","The colon opened a classroom, but the next line stayed outside."};
        case "Undefined name", "Undeclared identifier" -> new String[]{"The variable missed roll call. Check its name and declaration.","Your code tagged someone who isn't in the group chat."};
        case "Division by zero" -> new String[]{"Zero volunteered to split the pizza. Mathematics rejected the plan.","The calculator just filed a complaint against the denominator."};
        case "Index out of range" -> new String[]{"The list has three chairs and your index is booking the balcony.","That index is not on the guest list. Count from zero."};
        case "Type or value error", "Type mismatch" -> new String[]{"Your data types are wearing mismatched lab uniforms.","The operation asked for one type and got a surprise guest."};
        case "Syntax error" -> new String[]{"Python got the script, but somebody forgot the punctuation.","The parser is asking for subtitles. Check the grammar."};
        case "Import error", "Missing header / file" -> new String[]{"Your dependency is still stuck at the campus gate.","The file is not in the attendance register. Check the path."};
        case "Missing stdio declaration" -> new String[]{"printf needs an introduction before its big speech.","The header is printf's ID card. Bring it to the lab."};
        case "Missing semicolon" -> new String[]{"C read your sentence and asked where the full stop went.","The semicolon is tiny, but it runs the punctuation department."};
        case "Linker error" -> new String[]{"Your function promised to attend the project meeting and never showed up.","The linker has the contact name but no actual teammate."};
        case "Time limit" -> new String[]{"Your loop booked an unlimited lab session.","The program missed its exit gate. Check the condition."};
        default -> new String[]{"Detective Buddy needs the first clue from the diagnostic.","The code has a plot twist. Read the tool's message before guessing."};};}
    static String joke(MultiRules.Lesson r,int variant){String[] a=alternatives(r);int i=Math.floorMod(variant,a.length+1);return i==0?r.roast():a[i-1];}
    static String[] meme(MultiRules.Lesson r,int variant){return new String[]{"ME: This lab program is definitely ready.","BUDDY: "+joke(r,variant),"LESSON: "+r.memory()};}
    static JPanel card(MultiRules.Lesson r,int variant){JPanel p=new JPanel(new GridLayout(3,1,0,8));p.setBackground(BuddyVisuals.INK);p.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));String[] lines=meme(r,variant);for(int i=0;i<3;i++){JTextArea a=new JTextArea(lines[i]);a.setEditable(false);a.setFocusable(false);a.setLineWrap(true);a.setWrapStyleWord(true);a.setFont(new Font("SansSerif",Font.BOLD,17));a.setBackground(new Color(30,36,56));a.setForeground(i==2?BuddyVisuals.MINT:i==1?BuddyVisuals.PINK:BuddyVisuals.WHITE);a.setBorder(BorderFactory.createEmptyBorder(12,14,12,14));p.add(a);}p.setPreferredSize(new Dimension(510,285));return p;}
    static Tips kannada(MultiRules.Lesson r){return switch(r.category()){
        case "Indentation error" -> new Tips("Python ನಲ್ಲಿ ಬ್ಲಾಕ್‌ಗಳನ್ನು ಗುರುತಿಸಲು ಸರಿಯಾದ ಇಂಡೆಂಟೇಶನ್ ಬೇಕು.","ಕೋಲನ್ ನಂತರದ ಸಾಲಿಗೆ ಸೂಕ್ತ ಅಂತರ ನೀಡಿ; ಒಂದೇ ಬ್ಲಾಕ್‌ನ ಸಾಲುಗಳನ್ನು ಸಮಾನವಾಗಿ ಜೋಡಿಸಿ.","ಸಾಮಾನ್ಯವಾಗಿ ಪ್ರತಿ ಹಂತಕ್ಕೆ ನಾಲ್ಕು ಸ್ಪೇಸ್ ಬಳಸಿ.");
        case "Undefined name", "Undeclared identifier" -> new Tips("ಬಳಸಿದ ಹೆಸರು ಈ ವ್ಯಾಪ್ತಿಯಲ್ಲಿ ಲಭ್ಯವಿಲ್ಲ.","ಹೆಸರಿನ ಸ್ಪೆಲ್ಲಿಂಗ್ ಮತ್ತು ಘೋಷಣೆಯನ್ನು ಪರಿಶೀಲಿಸಿ.","ಬಳಸುವ ಮೊದಲು ಹೆಸರನ್ನು ವ್ಯಾಖ್ಯಾನಿಸಿ.");
        case "Division by zero" -> new Tips("ಭಾಜಕ ಶೂನ್ಯವಾಗಿದೆ.","ಭಾಗಾಕಾರ ಮಾಡುವ ಮೊದಲು ಭಾಜಕ ಶೂನ್ಯವಲ್ಲ ಎಂದು ಪರಿಶೀಲಿಸಿ.","ಶೂನ್ಯದಿಂದ ಭಾಗಿಸುವುದು ಮಾನ್ಯವಲ್ಲ.");
        case "Index out of range" -> new Tips("ನೀಡಿದ ಸೂಚ್ಯಂಕ ಪಟ್ಟಿಯ ಮಿತಿಯ ಹೊರಗಿದೆ.","ಪಟ್ಟಿಯ ಉದ್ದ ಮತ್ತು ಸೂಚ್ಯಂಕವನ್ನು ಪರಿಶೀಲಿಸಿ.","ಕೊನೆಯ ಋಣಾತ್ಮಕವಲ್ಲದ ಸೂಚ್ಯಂಕ = ಉದ್ದ - 1.");
        case "Type or value error", "Type mismatch" -> new Tips("ಕ್ರಿಯೆಗೆ ನೀಡಿದ ಡೇಟಾ ಪ್ರಕಾರ ಅಥವಾ ಮೌಲ್ಯ ಸೂಕ್ತವಾಗಿಲ್ಲ.","ಮೌಲ್ಯಗಳ ಪ್ರಕಾರ ಮತ್ತು ಅಗತ್ಯ ಪರಿವರ್ತನೆಗಳನ್ನು ಪರಿಶೀಲಿಸಿ.","ಸರಿಯಾದ ಡೇಟಾ ಪ್ರಕಾರವನ್ನು ಆಯ್ಕೆಮಾಡಿ.");
        case "Syntax error" -> new Tips("Python ಗೆ ಈ ಭಾಗದ ವ್ಯಾಕರಣ ಅರ್ಥವಾಗುತ್ತಿಲ್ಲ.","ಕೋಲನ್, ಉದ್ಧರಣ ಚಿಹ್ನೆ, ಆವರಣ ಮತ್ತು ಹತ್ತಿರದ ಸಾಲುಗಳನ್ನು ಪರಿಶೀಲಿಸಿ.","ಬ್ಲಾಕ್‌ನ ವ್ಯಾಕರಣ ಮತ್ತು ಇಂಡೆಂಟೇಶನ್ ಎರಡೂ ಮುಖ್ಯ.");
        case "Import error" -> new Tips("ಕೋರಿದ ಮಾಡ್ಯೂಲ್ ಅಥವಾ ಹೆಸರು ಆಮದು ಆಗುತ್ತಿಲ್ಲ.","ಹೆಸರು ಮತ್ತು Python ಪರಿಸರದಲ್ಲಿ ಮಾಡ್ಯೂಲ್ ಸ್ಥಾಪನೆಯಾಗಿದೆಯೇ ಪರಿಶೀಲಿಸಿ.","ಬಳಸುವ ಪರಿಸರದಲ್ಲೇ ಮಾಡ್ಯೂಲ್ ಲಭ್ಯವಿರಬೇಕು.");
        case "Missing stdio declaration" -> new Tips("printf ನ ಘೋಷಣೆ ಕಂಪೈಲರ್‌ಗೆ ಲಭ್ಯವಿಲ್ಲ.","stdio.h ಹೆಡರ್ ಸೇರಿಸಲಾಗಿದೆಯೇ ಪರಿಶೀಲಿಸಿ.","ಹೆಡರ್ ಕಾರ್ಯಗಳ ಘೋಷಣೆಗಳನ್ನು ನೀಡುತ್ತದೆ.");
        case "Missing semicolon" -> new Tips("ಹೇಳಿಕೆಯ ಕೊನೆಯಲ್ಲಿ ಸೆಮಿಕೋಲನ್ ಕಾಣೆಯಾಗಿರಬಹುದು.","ದೋಷ ಸೂಚಿಸಿದ ಸಾಲು ಮತ್ತು ಅದರ ಹಿಂದಿನ ಸಾಲನ್ನು ಪರಿಶೀಲಿಸಿ.","C ನಲ್ಲಿ ಅನೇಕ ಹೇಳಿಕೆಗಳು ಸೆಮಿಕೋಲನ್‌ನಿಂದ ಮುಗಿಯುತ್ತವೆ.");
        case "Linker error" -> new Tips("ಲಿಂಕರ್‌ಗೆ ಬಳಸಿದ ಹೆಸರಿನ ವ್ಯಾಖ್ಯಾನ ಸಿಗುತ್ತಿಲ್ಲ.","ಕಾರ್ಯದ ವ್ಯಾಖ್ಯಾನ ಮತ್ತು ಲಿಂಕ್ ಮಾಡಿದ ಫೈಲ್‌ಗಳನ್ನು ಪರಿಶೀಲಿಸಿ.","ಘೋಷಣೆಯ ಜೊತೆಗೆ ಸರಿಯಾದ ವ್ಯಾಖ್ಯಾನವೂ ಬೇಕು.");
        case "Missing header / file" -> new Tips("ಅಗತ್ಯವಾದ ಫೈಲ್ ಅಥವಾ ಹೆಡರ್ ಸಿಗುತ್ತಿಲ್ಲ.","ಹೆಸರು, ಪಥ ಮತ್ತು ಕಂಪೈಲರ್ ಸ್ಥಾಪನೆಯನ್ನು ಪರಿಶೀಲಿಸಿ.","ಸರಿಯಾದ ಹೆಡರ್ ಮತ್ತು ಪಥ ಬಳಸಿ.");
        case "Time limit" -> new Tips("ಕಾರ್ಯಕ್ರಮ ಅಥವಾ ಪರಿಶೀಲನೆ ಸಮಯ ಮಿತಿಯೊಳಗೆ ಮುಗಿಯಲಿಲ್ಲ.","ಲೂಪ್‌ನ ಅಂತ್ಯ ಷರತ್ತು ಮತ್ತು ಬೇಕಾದ ಇನ್‌ಪುಟ್ ಪರಿಶೀಲಿಸಿ.","ಲೂಪ್‌ಗೆ ಅಂತ್ಯಗೊಳ್ಳುವ ಷರತ್ತು ಇರಲಿ.");
        case "Tool / input issue" -> new Tips("ಅಗತ್ಯವಾದ ಸಾಧನ ಅಥವಾ ಇನ್‌ಪುಟ್ ಲಭ್ಯವಿಲ್ಲ.","Check tools ಮೂಲಕ ಆವೃತ್ತಿ ಮತ್ತು PATH ಪರಿಶೀಲಿಸಿ.","ಸಾಧನದ ಸಮಸ್ಯೆ ಮತ್ತು ಕೋಡ್ ದೋಷ ಬೇರೆ ಬೇರೆ.");
        default -> new Tips("ಸಾಧನ ದೋಷ ವರದಿ ಮಾಡಿದೆ; ನಿಖರ ಕಾರಣ ಇನ್ನೂ ತಿಳಿದಿಲ್ಲ.","ಮೂಲ ದೋಷ ಸಂದೇಶವನ್ನು ಓದಿ, ಸಮಸ್ಯೆಯ ಭಾಗವನ್ನು ಪ್ರತ್ಯೇಕಿಸಿ.","ಒಂದೊಂದೇ ಕಾರಣವನ್ನು ಸರಿಪಡಿಸಿ ಮತ್ತೆ ಪರೀಕ್ಷಿಸಿ.");};}
}
