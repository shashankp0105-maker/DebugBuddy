package debugbuddy;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.*;

/** Local single-file Python and C runners. Time limits are not a sandbox. */
final class MultiCompiler {
    enum Language { PYTHON("Python", "main.py"), C("C", "main.c");
        final String label, file; Language(String label,String file){this.label=label;this.file=file;}
        public String toString(){return label;}
    }
    record Result(boolean success, boolean runtime, String output, String diagnostic, int line) {}
    record ProcessResult(int exit, boolean timeout, String text) {}
    private static final boolean WINDOWS=System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win");
    static String executable(Language lang){
        String override=System.getenv(lang==Language.PYTHON?"DEBUGBUDDY_PYTHON":"DEBUGBUDDY_GCC");
        return override!=null&&!override.isBlank()?override:lang==Language.PYTHON?(WINDOWS?"python":"python3"):"gcc";
    }
    static String probe(Language lang){
        try {var r=process(List.of(executable(lang),"--version"),null,"",5); return r.exit==0&&!r.timeout?r.text.strip():"Unavailable: "+r.text.strip();}
        catch(Exception e){return "Unavailable: "+e.getMessage();}
    }
    Result compile(Language lang,String source,String stdin,boolean run){
        if(source.isBlank())return new Result(false,false,"","Enter source code first.",-1);
        if(source.length()>1_000_000)return new Result(false,false,"","Source exceeds 1 MB limit.",-1);
        Path dir=null;
        try {
            dir=Files.createTempDirectory("debugbuddy-multi-");
            Files.writeString(dir.resolve(lang.file),source,StandardCharsets.UTF_8);
            String bin=WINDOWS?"main.exe":"main";
            List<String> cmd=lang==Language.PYTHON?List.of(executable(lang),"-I","-m","py_compile",lang.file):List.of(executable(lang),"-std=c17","-Wall","-Wextra","-Werror=implicit-function-declaration",lang.file,"-o",bin);
            var checked=process(cmd,dir,"",25);
            if(checked.timeout)return new Result(false,false,checked.text,"Compilation/check exceeded 25 seconds.",-1);
            if(checked.exit!=0)return new Result(false,false,checked.text,checked.text.isBlank()?"Check failed with exit code "+checked.exit:checked.text,line(lang,checked.text));
            if(!run)return new Result(true,false,checked.text+"\nSyntax/build check passed. Program not executed.","",-1);
            List<String> execution=lang==Language.PYTHON?List.of(executable(lang),"-I",lang.file):List.of(dir.resolve(bin).toString());
            var out=process(execution,dir,stdin,5);
            if(out.timeout)return new Result(false,true,checked.text+out.text,"Program exceeded the 5-second execution limit.",-1);
            return new Result(out.exit==0,true,checked.text+out.text,out.exit==0?"":"Program exited with status "+out.exit+".\n"+out.text,line(lang,out.text));
        } catch(Exception e){return new Result(false,false,"","Tool unavailable or failed: "+e.getMessage(),-1);}
        finally {if(dir!=null)try(var paths=Files.walk(dir)){paths.sorted(Comparator.reverseOrder()).forEach(p->{try{Files.deleteIfExists(p);}catch(IOException ignored){}});}catch(IOException ignored){}}
    }
    static int line(Language lang,String output){
        Pattern pattern=lang==Language.PYTHON?Pattern.compile("(?:File \".*?main\\.py\"|\\(main\\.py), line (\\d+)"):Pattern.compile("(?m)^.*?main\\.c:(\\d+):(?:\\d+:)?\\s*(?:fatal )?error:");
        Matcher m=pattern.matcher(output);int n=-1;while(m.find()){n=Integer.parseInt(m.group(1));if(lang==Language.C)break;}return n;
    }
    private static ProcessResult process(List<String> cmd,Path dir,String stdin,int timeout)throws Exception{
        ProcessBuilder pb=new ProcessBuilder(cmd).redirectErrorStream(true);if(dir!=null)pb.directory(dir.toFile());
        pb.environment().keySet().removeIf(k->k.toUpperCase(Locale.ROOT).startsWith("DEBUGBUDDY_"));
        pb.environment().put("LC_ALL","C");pb.environment().put("PYTHONIOENCODING","UTF-8");
        Process p=pb.start();ExecutorService io=Executors.newFixedThreadPool(2,r->{Thread t=new Thread(r,"buddy-multi-io");t.setDaemon(true);return t;});
        Future<String> output=io.submit(()->{try(var in=p.getInputStream();var out=new ByteArrayOutputStream()){byte[] b=new byte[4096];int n;boolean clipped=false;while((n=in.read(b))!=-1){int keep=Math.min(n,Math.max(0,65536-out.size()));out.write(b,0,keep);clipped|=keep<n;}return out.toString(StandardCharsets.UTF_8)+(clipped?"\n[Output truncated]":"");}});
        io.submit(()->{try(var out=p.getOutputStream()){out.write(stdin.getBytes(StandardCharsets.UTF_8));}catch(IOException ignored){}});
        try {boolean done=p.waitFor(timeout,TimeUnit.SECONDS);if(!done)stop(p);String text;try{text=output.get(2,TimeUnit.SECONDS);}catch(Exception e){text="[Output unavailable]";}return new ProcessResult(done?p.exitValue():-1,!done,text);}
        finally{if(p.isAlive())stop(p);io.shutdownNow();}
    }
    private static void stop(Process p){p.descendants().forEach(h->{try{h.destroyForcibly();}catch(Exception ignored){}});p.destroyForcibly();}
}
