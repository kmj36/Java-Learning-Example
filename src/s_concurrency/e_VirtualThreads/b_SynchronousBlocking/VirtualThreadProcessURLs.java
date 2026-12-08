package s_concurrency.e_VirtualThreads.b_SynchronousBlocking;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class VirtualThreadProcessURLs {
    static final List<String> urls = List.of("google.com", "naver.com", "daum.net", "nate.com", "youtube.com", "facebook.com");

    public static void main(String[] args) {
        // 워밍업: 클래스 로딩, JIT, TLS 초기화, DNS 캐시를 미리 처리해 두 측정을 같은 조건으로 맞춘다
        try (var warm = newClient()) { urls.forEach(url -> fetch(warm, url)); }

        measure("순차", c -> urls.forEach(url -> System.out.println(fetch(c, url))));
        measure("병렬", c -> {
            try (var ex = Executors.newVirtualThreadPerTaskExecutor()) {
                urls.forEach(url -> ex.execute(() -> System.out.println(fetch(c, url))));
            }
        });
    }

    // 측정마다 새 클라이언트를 써서 앞 측정의 커넥션 재사용 효과를 배제한다
    static void measure(String name, Consumer<HttpClient> body) {
        try (var c = newClient()) {
            long t = System.nanoTime();
            body.accept(c);
            System.out.printf("%s: %,d ms%n%n", name, (System.nanoTime() - t) / 1_000_000);
        }
    }

    static HttpClient newClient() {
        return HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).connectTimeout(Duration.ofSeconds(5)).build();
    }

    static String fetch(HttpClient c, String url) {
        try {
            var req = HttpRequest.newBuilder(URI.create("https://www." + url)).timeout(Duration.ofSeconds(10)).build();
            var res = c.send(req, BodyHandlers.ofString());
            return "%-13s %d %,d bytes".formatted(url, res.statusCode(), res.body().length());
        } catch (Exception e) {
            return "%-13s FAILED %s".formatted(url, e.getMessage());
        }
    }
}