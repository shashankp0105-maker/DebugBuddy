package debugbuddy;

import javax.swing.*;
import javax.swing.event.*;
import javax.swing.text.DefaultHighlighter;
import java.awt.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

/** A modal, explicit review/compile/apply workflow. Verification never runs the candidate. */
final class MultiFixDialog extends JDialog {
    private final String original;
    private final JTextArea before = new JTextArea(), after = new JTextArea(), feedback = new JTextArea();
    private final JButton verify = new JButton("Verify fix"), apply = new JButton("Apply verified fix"), ai = new JButton("Ask local AI for fix"), hint = new JButton("Show hint"), close = new JButton("Close");
    private final MultiCompiler compiler;
    private final MultiCompiler.Language language;
    private final MultiCompiler.Result issue;
    private final MultiRules.Lesson rule;
    private String checkedSource, applied;
    private boolean working;
    MultiFixDialog(Window parent, MultiCompiler compiler, MultiCompiler.Language language, String original, MultiCompiler.Result issue, MultiRules.Lesson rule) {
        super(parent,"DebugBuddy / "+language+" Smart Fix",ModalityType.APPLICATION_MODAL);
        this.compiler=compiler; this.language=language; this.original=original; this.issue=issue; this.rule=rule;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel root=new JPanel(new BorderLayout(10,10));root.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));setContentPane(root);
        JLabel title=new JLabel("SMART FIX  /  Review before applying");title.setFont(title.getFont().deriveFont(Font.BOLD,22));
        JPanel head=new JPanel(new GridLayout(2,1));head.add(title);head.add(new JLabel("Selected error: "+rule.category()+" • Verification compiles only; it does not execute code."));root.add(head,BorderLayout.NORTH);
        for(JTextArea a:new JTextArea[]{before,after,feedback}){a.setBackground(new Color(12,16,29));a.setForeground(new Color(238,243,250));a.setCaretColor(Color.WHITE);a.setMargin(new Insets(8,8,8,8));}
        before.setFont(new Font("Monospaced",Font.PLAIN,14));after.setFont(before.getFont());before.setEditable(false);before.setText(original);
        var proposal=MultiSmartFix.suggest(language,original,issue);after.setText(proposal.map(MultiSmartFix.Proposal::source).orElse(original));
        feedback.setEditable(false);feedback.setLineWrap(true);feedback.setWrapStyleWord(true);feedback.setRows(5);feedback.setText(proposal.map(MultiSmartFix.Proposal::explanation).orElse("No reliable automatic rule for this diagnostic. Use Show hint, edit the candidate yourself, or request an AI proposal. Do not change behavior without understanding the intended output."));
        JSplitPane split=new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,side("BEFORE / Original",before),side("AFTER / Editable candidate",after));split.setResizeWeight(.5);root.add(split,BorderLayout.CENTER);
        JPanel bottom=new JPanel(new BorderLayout(8,8));bottom.add(new JScrollPane(feedback),BorderLayout.CENTER);JPanel buttons=new JPanel(new FlowLayout(FlowLayout.RIGHT));for(JButton b:new JButton[]{hint,ai,verify,apply,close})buttons.add(b);bottom.add(buttons,BorderLayout.SOUTH);root.add(bottom,BorderLayout.SOUTH);
        after.getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){edited();}public void removeUpdate(DocumentEvent e){edited();}public void changedUpdate(DocumentEvent e){}});
        hint.addActionListener(e->message(rule.hint()+"\n\n"+rule.memory()));verify.addActionListener(e->verify());ai.addActionListener(e->askAI());close.addActionListener(e->dispose());
        apply.addActionListener(e->{if(!working&&checkedSource!=null&&checkedSource.equals(after.getText())&&!original.equals(checkedSource)){applied=checkedSource;dispose();}});
        setSize(1060,620);setLocationRelativeTo(parent);SwingUtilities.invokeLater(()->split.setDividerLocation(.5));highlight();buttons();
    }
    String appliedSource(){return applied;}
    private JPanel side(String title,JTextArea text){JPanel panel=new JPanel(new BorderLayout(0,6));panel.add(new JLabel(title),BorderLayout.NORTH);panel.add(new JScrollPane(text));return panel;}
    private void message(String text){feedback.setText(text);feedback.setCaretPosition(0);}
    private void edited(){checkedSource=null;highlight();buttons();if(!working)message("Candidate changed. Verify this exact version before applying.");}
    private void buttons(){after.setEditable(!working);verify.setEnabled(!working&&!original.equals(after.getText())&&!after.getText().isBlank());apply.setEnabled(!working&&checkedSource!=null&&checkedSource.equals(after.getText()));ai.setEnabled(!working&&original.length()<=6000);hint.setEnabled(!working);}
    private void highlight(){String a=before.getText(),b=after.getText();int p=0,q=0;while(p<Math.min(a.length(),b.length())&&a.charAt(p)==b.charAt(p))p++;while(q<Math.min(a.length(),b.length())-p&&a.charAt(a.length()-q-1)==b.charAt(b.length()-q-1))q++;before.getHighlighter().removeAllHighlights();after.getHighlighter().removeAllHighlights();try{if(p<a.length()-q)before.getHighlighter().addHighlight(p,a.length()-q,new DefaultHighlighter.DefaultHighlightPainter(new Color(107,42,56)));if(p<b.length()-q)after.getHighlighter().addHighlight(p,b.length()-q,new DefaultHighlighter.DefaultHighlightPainter(new Color(26,91,66)));}catch(Exception ignored){}}
    private void verify(){String candidate=after.getText();checkedSource=null;message("Checking the candidate with the local language tool. No program execution.");work(()->compiler.compile(language,candidate,"",false),r->{if(r.success()&&!r.runtime()&&candidate.equals(after.getText()))checkedSource=candidate;message(r.success()?"CHECK PASSED. Syntax/build only; run trusted code to verify behavior.":"CHECK FAILED. Candidate not applied.\n"+r.diagnostic());});}
    private void askAI(){String model=JOptionPane.showInputDialog(this,"Installed Ollama model:",System.getenv().getOrDefault("DEBUGBUDDY_OLLAMA_MODEL","qwen2.5-coder:1.5b"));if(model==null||model.isBlank())return;if(JOptionPane.showConfirmDialog(this,"Send the original "+language+" source and diagnostic to the local Ollama server? Do not include secrets. AI suggestions may be incorrect. Review before applying.","Approve local AI repair",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;checkedSource=null;message("Requesting a local AI candidate. Your original source is unchanged.");work(()->Extras.suggestMultiRepair(model.strip(),language,issue,original),s->{after.setText(s);message("AI candidate received. Review all highlighted changes; verify compilation before applying. A passing compile does not establish a runtime or logic fix.");});}
    private <T> void work(Callable<T> action,Consumer<T> success){working=true;buttons();new SwingWorker<T,Void>(){protected T doInBackground()throws Exception{return action.call();}protected void done(){if(!isDisplayable())return;try{success.accept(get());}catch(Exception e){message("Operation failed: "+(e.getCause()==null?e.getMessage():e.getCause().getMessage()));}finally{working=false;buttons();}}}.execute();}
}
