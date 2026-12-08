package s_concurrency.e_VirtualThreads.c_FanOut;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** 요청 하나를 받아 외부 API 두 곳을 동시에 호출하고 결과를 합쳐 응답하는 서버 (Java 21+) */
public class FanOut {
    static final HttpClient client = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public static void main(String[] args) throws IOException {
        var server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 8080), 0);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor()); // 들어오는 요청마다 가상 스레드
        server.createContext("/combine", FanOut::handle);
        server.start();
        System.out.println("http://localhost:8080/combine");
    }

    static void handle(HttpExchange exchange) throws IOException {
        long t = System.nanoTime();
        try (var ex = Executors.newVirtualThreadPerTaskExecutor()) {
            Future<String> a = ex.submit(() -> fetch("https://www.naver.com"));
            Future<String> b = ex.submit(() -> fetch("https://www.daum.net"));
            // 핸들러도 가상 스레드라서, get()에서 대기하는 동안 캐리어 스레드를 반납한다
            String body = a.get() + "\n" + b.get();
            send(exchange, 200, body + "\n" + elapsed(t));
        } catch (ExecutionException e) {
            send(exchange, 502, "upstream failed: " + e.getCause() + "\n" + elapsed(t));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // 인터럽트 상태 복원
            send(exchange, 503, "interrupted");
        }
    }

    static String fetch(String url) throws IOException, InterruptedException {
        var req = HttpRequest.newBuilder(URI.create(url)).build();
        var res = client.send(req, BodyHandlers.ofString());
        return "%s %d %,d bytes".formatted(url, res.statusCode(), res.body().length());
    }

    static void send(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (var os = exchange.getResponseBody()) { os.write(bytes); }
    }

    static String elapsed(long start) {
        return (System.nanoTime() - start) / 1_000_000 + " ms";
    }
}