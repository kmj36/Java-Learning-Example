package s_concurrency.c_Synchronized.x_CriticalSectionContention;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

class LockScope {
    private final HttpClient client = HttpClient.newHttpClient();
    private final HttpRequest request = HttpRequest
            .newBuilder(URI.create("https://www.google.com"))
            .GET()
            .build();

    private final Object lock = new Object();
    private int successCount = 0;

    public void fetch() throws Exception {
        synchronized (lock) {
            HttpResponse<String> res = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() == 200) {
                successCount++;
            }
        }
    }

    public void fetchNarrow() throws Exception {
        HttpResponse<String> res = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() == 200) {
            synchronized (lock) {
                successCount++;
            }
        }
    }
}

public class CriticalSectionContention {
    static void main(String[] args) {
        LockScope task = new LockScope();

        long WideStart = System.nanoTime();
        try (ExecutorService pool = Executors.newFixedThreadPool(10)) {
            for (int i = 0; i < 10; i++) {
                pool.submit(() -> {
                    try {
                        task.fetch();
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });
            }
        }

        long NarrowStart = System.nanoTime();
        try (ExecutorService pool = Executors.newFixedThreadPool(10)) {
            for (int i = 0; i < 10; i++) {
                pool.submit(() -> {
                    try {
                        task.fetchNarrow();
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });
            }
        }

        long WideTime = (System.nanoTime() - WideStart) / 1_000_000;
        long NarrowTime = (System.nanoTime() - NarrowStart) / 1_000_000;

        System.out.printf("Wide 실행 시간 : %d ms%n", WideTime);
        System.out.printf("Narrow 실행 시간 : %d ms%n", NarrowTime);
    }
}
