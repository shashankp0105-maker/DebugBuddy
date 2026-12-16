package debugbuddy;
import javax.swing.*;
import com.sun.net.httpserver.HttpServer;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Duration;
import java.util.concurrent.*;
public final class AIStreamGuiTest {
    static Object field(Main m,String n)throws Exception{var f=Main.class.getDeclaredField(n);f.setAccessible(true);return f.get(m);}
    static void on(Runnable r)throws Exception{SwingUtilities.invokeAndWait(r);}
    static void until(java.util.function.BooleanSupplier f)throws Exception{long end=System.currentTimeMillis()+12000;while(System.currentTimeMillis()<end){boolean[] b={false};on(()->b[0]=f.getAsBoolean());if(b[0])return;Thread.sleep(35);}throw new AssertionError("GUI timeout");}
    public static void main(String[] args)throws Exception{
        System.setProperty("user.home",Files.createTempDirectory("db-ai-ui-").toString());
        var server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);var pool=Executors.newCachedThreadPool();server.setExecutor(pool);CountDownLatch release=new CountDownLatch(1);
        server.createContext("/stream",e->{e.sendResponseHeaders(200,0);try(var out=e.getResponseBody()){out.write("{\"response\":\"First chunk\",\"done\":false}\n".getBytes(StandardCharsets.UTF_8));out.flush();try{release.await(8,TimeUnit.SECONDS);}catch(InterruptedException ignored){}out.write("{\"response\":\" final\",\"done\":true,\"done_reason\":\"stop\"}\n".getBytes(StandardCharsets.UTF_8));}catch(Exception ignored){}});server.start();URI endpoint=URI.create("http://127.0.0.1:"+server.getAddress().getPort()+"/stream");
        Main[] frames=new Main[1];on(()->{frames[0]=new Main();frames[0].setVisible(true);});Main m=frames[0];
        try{var run=(JButton)field(m,"run");var stop=(JButton)field(m,"stopAI");var exp=(JTextArea)field(m,"explanation");var status=(JLabel)field(m,"status");var editor=(BuddyVisuals.CodeEditor)field(m,"editor");on(run::doClick);until(run::isEnabled);
            on(()->m.launchAI("mock","prompt",120,true,new AIStream.Session(endpoint,Duration.ofSeconds(10))));until(()->exp.getText().contains("First chunk"));if(!stop.isEnabled())throw new AssertionError("Stop disabled during stream");
            on(stop::doClick);until(()->!stop.isEnabled()&&status.getText().contains("AI STOPPED"));if(exp.getText().contains("First chunk")||!exp.getText().contains("Statement syntax"))throw new AssertionError("Rule fallback not restored");
            on(()->m.launchAI("mock","prompt2",120,true,new AIStream.Session(endpoint,Duration.ofSeconds(10))));until(()->exp.getText().contains("First chunk"));release.countDown();until(()->status.getText().contains("AI COMPLETE"));if(!exp.getText().contains("First chunk final"))throw new AssertionError("Incomplete final output");
            on(()->m.launchAI("mock","prompt2",120,true,new AIStream.Session(endpoint,Duration.ofSeconds(10))));until(()->status.getText().contains("CACHE HIT"));
            System.out.println("PASS  GUI: incremental text, stop/fallback, completion, cached response");
        }finally{on(m::dispose);release.countDown();server.stop(0);pool.shutdownNow();}System.exit(0);
    }
}
