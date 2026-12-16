package debugbuddy;

import java.io.*;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import java.util.regex.*;
import java.security.MessageDigest;

/** Local-only Ollama streaming transport. No persistent cache or network fallback. */
final class AIStream {
    private static final URI BASE=URI.create("http://127.0.0.1:11434");
    private static final HttpClient HTTP=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private static final ScheduledExecutorService CLOCK=Executors.newSingleThreadScheduledExecutor(r->{Thread t=new Thread(r,"buddy-ai-deadline");t.setDaemon(true);return t;});
    private static final ExecutorService CLOSE=Executors.newCachedThreadPool(r->{Thread t=new Thread(r,"buddy-ai-close");t.setDaemon(true);return t;});
    private static final Pattern RESPONSE=Pattern.compile("\"response\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
    private static final Pattern ERROR=Pattern.compile("\"error\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
    private static final Pattern DONE=Pattern.compile("\"done\"\\s*:\\s*true\\b");
    private static final Pattern LENGTH=Pattern.compile("\"done_reason\"\\s*:\\s*\"length\"");
    record Answer(String text, boolean truncated) {}
    static final class Cache {
        private final Map<String,Answer> entries=new LinkedHashMap<>(32,.75f,true){protected boolean removeEldestEntry(Map.Entry<String,Answer> e){return size()>32;}};
        synchronized Answer get(String key){return entries.get(key);}
        synchronized void put(String key,Answer answer){if(!answer.truncated()&&!answer.text().isBlank())entries.put(key,answer);}
        synchronized void clear(){entries.clear();}
    }
    static String key(String model,String prompt,int limit){
        try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest((model+"\n"+limit+"\n"+prompt).getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}
    }
    static boolean available(){try{var r=HTTP.send(HttpRequest.newBuilder(BASE.resolve("/api/tags")).timeout(Duration.ofSeconds(5)).GET().build(),HttpResponse.BodyHandlers.discarding());return r.statusCode()==200;}catch(Exception e){return false;}}
    static final class Session {
        private final URI endpoint; private final Duration timeout;
        private volatile boolean cancelled,timedOut;
        private volatile Thread reader; private volatile InputStream input;
        Session(){this(BASE.resolve("/api/generate"),Duration.ofSeconds(180));}
        // Package-private for mock loopback test; UI always uses the fixed local endpoint.
        Session(URI endpoint,Duration timeout){this.endpoint=endpoint;this.timeout=timeout;}
        void cancel(){cancelled=true;stop();}
        private void stop(){Thread t=reader;if(t!=null)t.interrupt();InputStream s=input;if(s!=null)CLOSE.execute(()->{try{s.close();}catch(IOException ignored){}});}
        private void check()throws IOException{if(timedOut)throw new IOException("AI request timed out. Try Short or use the rule-based explanation.");if(cancelled||Thread.currentThread().isInterrupted())throw new InterruptedIOException("AI request cancelled.");}
        Answer generate(String model,String prompt,int limit,Consumer<String> chunk)throws Exception{
            if(model==null||model.isBlank())throw new IllegalArgumentException("Enter an installed model.");
            reader=Thread.currentThread();ScheduledFuture<?> deadline=CLOCK.schedule(()->{timedOut=true;stop();},timeout.toMillis(),TimeUnit.MILLISECONDS);
            try{
                check();String body="{\"model\":"+Extras.quote(model)+",\"prompt\":"+Extras.quote(prompt)+",\"stream\":true,\"options\":{\"num_predict\":"+limit+",\"temperature\":0.3}}";
                var req=HttpRequest.newBuilder(endpoint).timeout(timeout).header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(body,StandardCharsets.UTF_8)).build();
                var r=HTTP.send(req,HttpResponse.BodyHandlers.ofInputStream());input=r.body();check();
                try(InputStream in=input;BufferedReader lines=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8))){
                    if(r.statusCode()!=200)throw new IOException("Ollama returned HTTP "+r.statusCode()+". Check the selected model.");
                    StringBuilder all=new StringBuilder();String line;boolean done=false,truncated=false;
                    while((line=lines.readLine())!=null){check();if(line.isBlank())continue;
                        Matcher err=ERROR.matcher(line);if(err.find())throw new IOException(Extras.unescape(err.group(1)));
                        Matcher part=RESPONSE.matcher(line);boolean end=DONE.matcher(line).find();
                        if(!part.find()&&!end)throw new IOException("Unexpected Ollama stream record.");
                        if(part.find(0)){String text=Extras.unescape(part.group(1));if(all.length()+text.length()>16000)throw new IOException("AI response exceeded display limit.");all.append(text);if(!text.isEmpty())chunk.accept(text);}
                        if(end){done=true;truncated=LENGTH.matcher(line).find();break;}
                    }
                    check();if(!done)throw new IOException("AI stream ended before completion.");if(all.toString().isBlank())throw new IOException("Ollama returned an empty explanation.");return new Answer(all.toString(),truncated);
                }
            }catch(Exception e){if(timedOut)throw new IOException("AI request timed out. Try Short or use the rule-based explanation.",e);if(cancelled)throw new InterruptedIOException("AI request cancelled.");throw e;}
            finally{deadline.cancel(false);InputStream s=input;input=null;if(s!=null)try{s.close();}catch(IOException ignored){}reader=null;Thread.interrupted();}
        }
    }
}
