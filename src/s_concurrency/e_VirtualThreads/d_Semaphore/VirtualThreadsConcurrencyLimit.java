package s_concurrency.e_VirtualThreads.d_Semaphore;

import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

public class VirtualThreadsConcurrencyLimit {
    private static final Semaphore PERMITS = new Semaphore(3);

    public static void main(String[] args) {
        long start = System.currentTimeMillis();

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 1; i <= 10; i++) {
                int id = i;
                executor.submit(() -> callExternalApi(id));
            }
        }

        System.out.printf("총 소요: %d ms%n", System.currentTimeMillis() - start);
    }

    private static void callExternalApi(int id) {
        try {
            PERMITS.acquire();
            try {
                System.out.printf("[%2d] 시작  %s%n", id, Thread.currentThread());
                Thread.sleep(Duration.ofSeconds(1));
                System.out.printf("[%2d] 종료%n", id);
            } finally {
                PERMITS.release();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}