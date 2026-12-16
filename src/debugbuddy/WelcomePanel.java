package debugbuddy;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.sql.*;
import javax.tools.ToolProvider;

/** A non-executing onboarding and faculty demo guide, with optional live health probes. */
final class WelcomePanel extends JPanel {
    private static final Color BG=new Color(12,16,29), CARD=new Color(23,28,45), TEXT=new Color(238,243,250), MINT=new Color(103,239,191), MUTED=new Color(158,174,196);
    private final JTextArea healthText=new JTextArea("Check your local tools before a laboratory session or demonstration.");
    private final JButton healthButton=button("Run system health check");
    private final JComboBox<String> demoLanguage=new JComboBox<>(new String[]{"Java","Python","C"});
    WelcomePanel(Runnable studio, Consumer<String> demo, Supplier<String> backend){
        super(new BorderLayout());setBackground(BG);
        JPanel body=new JPanel();body.setLayout(new BoxLayout(body,BoxLayout.Y_AXIS));body.setBackground(BG);
        JPanel hero=section();JLabel title=label("Your coding lab, with a buddy.",28,MINT);hero.add(label("DEBUGBUDDY 5.0  /  GET STARTED",12,MUTED));hero.add(Box.createVerticalStrut(7));hero.add(title);hero.add(label("Java  •  Python  •  C   |   24 practice missions",15,TEXT));hero.add(Box.createVerticalStrut(12));JButton open=button("Open Code Studio");open.addActionListener(e->studio.run());hero.add(open);body.add(hero);body.add(Box.createVerticalStrut(12));
        JPanel how=section();how.add(label("01  /  Learn the workflow",20,MINT));how.add(paragraph("Choose a language at the top of the window. Enter trusted source code and any input, then run or check it. Review the original error, Buddy's explanation, hint and memory trick. Verify a Smart Fix before applying it, then run again. Try Learning arena for XP and Learning insights for your report."));body.add(how);body.add(Box.createVerticalStrut(12));
        JPanel demoCard=section();demoCard.add(label("02  /  Faculty demonstration",20,MINT));demoCard.add(paragraph("Load a known broken sample into a dedicated Faculty demo profile. Then demonstrate error highlighting, roast and meme, Smart Fix, successful execution, optional local AI and the Learning Arena. No code is executed automatically. Use Switch profile to return to Student. Save your own draft first."));JPanel row=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));row.setOpaque(false);row.setAlignmentX(LEFT_ALIGNMENT);row.add(demoLanguage);JButton load=button("Load faculty demo");load.addActionListener(e->demo.accept((String)demoLanguage.getSelectedItem()));row.add(load);demoCard.add(row);body.add(demoCard);body.add(Box.createVerticalStrut(12));
        JPanel health=section();health.add(label("03  /  System health",20,MINT));health.add(healthButton);healthText.setEditable(false);healthText.setLineWrap(true);healthText.setWrapStyleWord(true);healthText.setBackground(CARD);healthText.setForeground(TEXT);healthText.setFont(new Font("Monospaced",Font.PLAIN,13));healthText.setRows(7);healthText.setAlignmentX(LEFT_ALIGNMENT);health.add(healthText);body.add(health);body.add(Box.createVerticalStrut(12));
        JPanel safety=section();safety.add(label("04  /  Responsible debugging",20,MINT));safety.add(paragraph("Only run code you trust. Time limits do not create a sandbox. AI may make mistakes; syntax/build checks do not prove a program is correct. Profiles are local labels, not secure user accounts. Optional database and AI configuration is managed through SETUP_WINDOWS.bat."));body.add(safety);body.add(Box.createVerticalGlue());
        JScrollPane scroll=new JScrollPane(body);scroll.setBorder(null);scroll.getVerticalScrollBar().setUnitIncrement(16);add(scroll);
        healthButton.addActionListener(e->{healthButton.setEnabled(false);healthText.setText("Checking local tools and connections…");String current=backend.get();new SwingWorker<String,Void>(){protected String doInBackground(){return health(current);}protected void done(){try{healthText.setText(get());}catch(Exception ex){healthText.setText("Health check failed. Use SYSTEM_HEALTH.bat for more information.");}finally{healthButton.setEnabled(true);}}}.execute();});
    }
    static String health(String backend){
        String db="Not configured (local storage)";
        String url=System.getenv("DEBUGBUDDY_DB_URL");if(url!=null&&!url.isBlank()){
            try(Connection c=ReleaseTools.connect();Statement st=c.createStatement()){st.setQueryTimeout(8);try(ResultSet r=st.executeQuery("SELECT 1")){db=r.next()&&r.getInt(1)==1?"Connected":"Check failed";}}
            catch(Exception ex){db="Unavailable; check credentials and driver";}
        }
        return "Java JDK: "+(Runtime.version().feature()>=17&&ToolProvider.getSystemJavaCompiler()!=null?"Ready ("+Runtime.version().feature()+")":"Not ready")+"\nPython: "+first(MultiCompiler.probe(MultiCompiler.Language.PYTHON))+"\nC / GCC: "+first(MultiCompiler.probe(MultiCompiler.Language.C))+"\nPostgreSQL: "+db+"\nCurrent history: "+backend+"\nOllama: "+(AIStream.available()?"Server online (model not checked)":"Offline (optional)");
    }
    private static String first(String s){String line=s.lines().findFirst().orElse("Unknown");return line.length()>180?line.substring(0,180)+"…":line;}
    private static JPanel section(){JPanel p=new JPanel();p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));p.setBackground(CARD);p.setBorder(new EmptyBorder(18,20,16,20));p.setAlignmentX(LEFT_ALIGNMENT);return p;}
    private static JLabel label(String text,int size,Color color){JLabel l=new JLabel(text);l.setFont(new Font("SansSerif",Font.BOLD,size));l.setForeground(color);l.setAlignmentX(LEFT_ALIGNMENT);return l;}
    private static JTextArea paragraph(String text){JTextArea a=new JTextArea(text,3,48);a.setFont(new Font("SansSerif",Font.PLAIN,15));a.setBackground(CARD);a.setForeground(TEXT);a.setLineWrap(true);a.setWrapStyleWord(true);a.setEditable(false);a.setAlignmentX(LEFT_ALIGNMENT);a.setBorder(new EmptyBorder(8,0,6,0));a.setMaximumSize(new Dimension(Integer.MAX_VALUE,100));return a;}
    private static JButton button(String text){JButton b=new BuddyVisuals.SoftButton(text);b.setBackground(MINT);b.setForeground(BG);b.setFont(new Font("SansSerif",Font.BOLD,13));b.setBorder(new EmptyBorder(10,14,10,14));b.setAlignmentX(LEFT_ALIGNMENT);return b;}
}
