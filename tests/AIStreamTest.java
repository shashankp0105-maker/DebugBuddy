package debugbuddy;
import com.sun.net.httpserver.HttpServer;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

public final class AIStreamTest {
    static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);System.out.println("PASS  "+msg);}
    public static void main(String[] args)throws Exception{
        HttpServer server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        var pool=Executors.newCachedThreadPool();server.setExecutor(pool);
        AtomicReference<String> body=new AtomicReference<>();CountDownLatch slowStarted=new CountDownLatch(1);
        server.createContext("/ok",e->{body.set(new String(e.getRequestBody().readAllBytes(),StandardCharsets.UTF_8));e.sendResponseHeaders(200,0);try(var out=e.getResponseBody()){out.write("{\"response\":\"Hello \",\"done\":false}\n".getBytes(StandardCharsets.UTF_8));out.flush();out.write("{\"response\":\"Buddy\\n\\u263a\",\"done\":false}\n{\"response\":\"\",\"done\":true,\"done_reason\":\"stop\"}\n".getBytes(StandardCharsets.UTF_8));}});
        server.createContext("/partial",e->{e.sendResponseHeaders(200,0);try(var out=e.getResponseBody()){out.write("{\"response\":\"Incomplete\",\"done\":false}\n".getBytes(StandardCharsets.UTF_8));}});
        server.createContext("/limit",e->{e.sendResponseHeaders(200,0);try(var out=e.getResponseBody()){out.write("{\"response\":\"Short\",\"done\":true,\"done_reason\":\"length\"}\n".getBytes(StandardCharsets.UTF_8));}});
        server.createContext("/slow",e->{e.sendResponseHeaders(200,0);try(var out=e.getResponseBody()){out.write("{\"response\":\"First\",\"done\":false}\n".getBytes(StandardCharsets.UTF_8));out.flush();slowStarted.countDown();try{Thread.sleep(10000);}catch(InterruptedException ignored){}}catch(IOException ignored){}});
        server.start();URI base=URI.create("http://127.0.0.1:"+server.getAddress().getPort());
        try{
            var chunks=new CopyOnWriteArrayList<String>();var answer=new AIStream.Session(base.resolve("/ok"),Duration.ofSeconds(5)).generate("model","code \"a\"",120,chunks::add);
            require(answer.text().equals("Hello Buddy\n☺")&&chunks.size()==2,"stream chunks and escaped Unicode decoded");
            require(body.get().contains("\"stream\":true")&&body.get().contains("\"num_predict\":120"),"stream and token budget sent");
            var cache=new AIStream.Cache();String key=AIStream.key("model","prompt",120);cache.put(key,answer);require(cache.get(key).equals(answer),"completed answer cached");
            require(!key.equals(AIStream.key("model","prompt",240))&&!key.equals(AIStream.key("other","prompt",120))&&!key.equals(AIStream.key("model","different",120)),"cache distinguishes model, context and length");
            var limited=new AIStream.Session(base.resolve("/limit"),Duration.ofSeconds(5)).generate("model","p",120,x->{});cache.put("limited",limited);require(limited.truncated()&&cache.get("limited")==null,"truncated responses not cached");
            try{new AIStream.Session(base.resolve("/partial"),Duration.ofSeconds(5)).generate("model","p",120,x->{});throw new AssertionError("partial accepted");}catch(IOException expected){require(expected.getMessage().contains("before completion"),"incomplete stream rejected");}
            var session=new AIStream.Session(base.resolve("/slow"),Duration.ofSeconds(20));var future=pool.submit(()->session.generate("model","p",120,x->{}));require(slowStarted.await(3,TimeUnit.SECONDS),"slow stream connected");session.cancel();try{future.get(4,TimeUnit.SECONDS);throw new AssertionError("cancel accepted");}catch(ExecutionException expected){require(expected.getCause() instanceof InterruptedIOException,"active stream cancellation");}
            long start=System.nanoTime();try{new AIStream.Session(base.resolve("/slow"),Duration.ofMillis(350)).generate("model","p",120,x->{});throw new AssertionError("timeout accepted");}catch(IOException expected){require(expected.getMessage().contains("timed out")&&(System.nanoTime()-start)<4_000_000_000L,"whole-stream deadline enforced");}
            cache.clear();require(cache.get(key)==null,"cache cleared");
            for(int n=0;n<40;n++)cache.put("key"+n,answer);require(cache.get("key0")==null&&cache.get("key39")!=null,"bounded cache evicts oldest entry");
        }finally{server.stop(0);pool.shutdownNow();}
    }
}
