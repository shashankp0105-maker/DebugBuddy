package debugbuddy;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

/** Read-only analytics over one profile's recorded encounters. All dates are UTC. */
public final class LearningAnalytics {
    private LearningAnalytics() {}
    public record Count(String name,long count) {}
    public record Summary(List<HistoryStore.Entry> entries,List<Count> categories,List<Count> concepts,
                          List<Count> days,long repeated,int activeDays,int unknownDates) {}
    public static final List<String> LANGUAGES=List.of("All languages","Java","Python","C");
    public static String language(HistoryStore.Entry e){
        if(e.category().startsWith("Python: ")||e.concept().startsWith("Python: "))return "Python";
        if(e.category().startsWith("C: ")||e.concept().startsWith("C: "))return "C";
        return "Java"; // legacy Java records are unprefixed
    }
    static boolean matches(String selected,String actual){return selected.equals("All languages")||selected.equals(actual);}
    static void validateLanguage(String selected){if(!LANGUAGES.contains(selected))throw new IllegalArgumentException("Unknown language");}
    public static Summary summarize(List<HistoryStore.Entry> history,String profile,int days,Instant now) {
        return summarize(history,profile,days,now,"All languages");
    }
    public static Summary summarize(List<HistoryStore.Entry> history,String profile,int days,Instant now,String selectedLanguage) {
        validateLanguage(selectedLanguage);
        if(days!=0&&days!=7&&days!=30) throw new IllegalArgumentException("Invalid period");
        LocalDate today=now.atZone(ZoneOffset.UTC).toLocalDate();
        LocalDate start=days==0?LocalDate.MIN:today.minusDays(days-1);
        List<HistoryStore.Entry> selected=new ArrayList<>(); Map<String,Long> categories=new HashMap<>(),concepts=new HashMap<>();
        TreeMap<LocalDate,Long> daily=new TreeMap<>(); int unknown=0;
        for(var e:history){
            if(!profile.equals(e.profile())||!matches(selectedLanguage,language(e)))continue;
            LocalDate date=null; try{date=Instant.parse(e.timestamp()).atZone(ZoneOffset.UTC).toLocalDate();}catch(DateTimeException ignored){}
            if(date==null){unknown++;if(days!=0)continue;}
            else if(date.isBefore(start)||date.isAfter(today))continue;
            selected.add(e);categories.merge(e.category(),1L,Long::sum);concepts.merge(e.concept(),1L,Long::sum);
            if(date!=null)daily.merge(date,1L,Long::sum);
        }
        long repeated=categories.values().stream().mapToLong(n->n-1).sum();
        List<Count> trend=new ArrayList<>(); int trendDays=days==7?7:30;
        for(int i=trendDays-1;i>=0;i--){var d=today.minusDays(i);trend.add(new Count(d.toString(),daily.getOrDefault(d,0L)));}
        return new Summary(List.copyOf(selected),rank(categories),rank(concepts),List.copyOf(trend),repeated,daily.size(),unknown);
    }
    public static List<Count> languageCounts(Summary s){return LANGUAGES.subList(1,4).stream().map(lang->new Count(lang,s.entries().stream().filter(e->language(e).equals(lang)).count())).toList();}
    public static List<Challenges.Challenge> missions(String language){validateLanguage(language);return Challenges.ALL.stream().filter(c->matches(language,Challenges.language(c))).toList();}
    public static int completed(ProgressStore.Snapshot p,String language){return (int)missions(language).stream().filter(c->p.completed().contains(c.title())).count();}
    private static List<Count> rank(Map<String,Long> counts){return counts.entrySet().stream().sorted(Map.Entry.<String,Long>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey())).map(e->new Count(e.getKey(),e.getValue())).toList();}
    public static String period(int days){return days==0?"All recorded dates": "Last "+days+" calendar days (UTC)";}
    public static String csv(Summary s){StringBuilder b=new StringBuilder("profile,timestamp_utc,language,category,concept,line\r\n");for(var e:s.entries())b.append(csvCell(e.profile())).append(',').append(csvCell(e.timestamp())).append(',').append(csvCell(language(e))).append(',').append(csvCell(e.category())).append(',').append(csvCell(e.concept())).append(',').append(e.line()>0?Long.toString(e.line()):"").append("\r\n");return b.toString();}
    static String csvCell(String s){String t=s.stripLeading();if(!t.isEmpty()&&"=+-@".indexOf(t.charAt(0))>=0||s.startsWith("\t")||s.startsWith("\r")||s.startsWith("\n"))s="'"+s;return "\""+s.replace("\"","\"\"")+"\"";}
    static String html(String s){return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;");}
    private static String rows(List<Count> counts){return counts.isEmpty()?"<tr><td colspan='2'>No records</td></tr>":counts.stream().map(c->"<tr><td>"+html(c.name())+"</td><td>"+c.count()+"</td></tr>").collect(Collectors.joining());}
    public static String report(Summary s,ProgressStore.Snapshot p,String profile,String backend,int days,Instant now){
        return report(s,p,profile,backend,days,now,"All languages");
    }
    public static String report(Summary s,ProgressStore.Snapshot p,String profile,String backend,int days,Instant now,String language){
        validateLanguage(language);
        String rec=ProgressStore.recommend(p,s.entries(),language).map(r->r.challenge().title()+" — "+r.reason()).orElse("All missions in this selection completed. Replay for practice.");
        String missions=missions(language).stream().map(c->"<tr><td>"+html(Challenges.language(c))+"</td><td>"+html(c.title())+"</td><td>"+(p.completed().contains(c.title())?"Completed":"Not completed")+"</td></tr>").collect(Collectors.joining());
        return "<!doctype html><html lang='en'><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'><title>DebugBuddy learning report</title><style>body{font:15px system-ui,sans-serif;color:#172537;max-width:900px;margin:32px auto;padding:0 24px}h1{font-size:34px;margin-bottom:4px}h2{margin-top:28px;color:#176b60}table{border-collapse:collapse;width:100%;margin:12px 0}td,th{padding:8px;border-bottom:1px solid #d9e2e8;text-align:left}th{background:#edf5f3}.metrics{padding:18px;background:#edf5f3;border-left:5px solid #176b60}small{color:#4e6073}@media print{body{margin:0;max-width:none}h2{break-after:avoid}tr{break-inside:avoid}}</style></head><body><small>DEBUGBUDDY / LEARNING INTELLIGENCE</small><h1>Student learning report</h1><p>Profile: "+html(profile)+"<br>Generated: "+html(now.toString())+"<br>History source: "+html(backend)+"<br>Period: "+html(period(days))+"<br>Language: "+html(language)+"</p><div class='metrics'><b>"+s.entries().size()+"</b> error encounters · <b>"+s.categories().size()+"</b> categories · <b>"+s.repeated()+"</b> repeat encounters after first in each category<br><b>"+(completed(p,language)*ProgressStore.XP_PER_MISSION)+" XP</b> in selection · "+completed(p,language)+"/"+missions(language).size()+" missions (all-time local progress) · Overall level "+p.level()+"</div><h2>Language overview</h2><table><tr><th>Language</th><th>Encounters</th></tr>"+rows(languageCounts(s))+"</table><h2>Concepts to revisit</h2><table><tr><th>Concept</th><th>Encounters</th></tr>"+rows(s.concepts())+"</table><h2>Error categories</h2><table><tr><th>Category</th><th>Encounters</th></tr>"+rows(s.categories())+"</table><h2>Daily encounters (UTC)</h2><table><tr><th>Date</th><th>Encounters</th></tr>"+rows(s.days())+"</table><h2>Learning arena</h2><p>Overall badges: "+html(p.badges().isEmpty()?"None yet":String.join(", ",p.badges()))+"</p><table><tr><th>Language</th><th>Mission</th><th>Status</th></tr>"+missions+"</table><h2>Recommended practice</h2><p>"+html(rec)+"</p><p><small>Counts are recorded diagnostics, not failed runs or a success rate. The daily view covers the latest 7 or 30 days; undated records ("+s.unknownDates()+" in the selection) appear only in all-time totals. XP measures completed exercises, not demonstrated mastery. Local and PostgreSQL histories are separate; progress is stored locally. Unprefixed historical records are classified as Java. This report excludes raw diagnostic messages and source code.</small></p></body></html>";
    }
}
