package s_concurrency.d_JavaMemoryModel.j_Concurrent;

import java.util.concurrent.*;

public class Concurrent {
    public static void main(String[] args) throws InterruptedException {
        // 원자적 갱신
        ConcurrentHashMap<String, Integer> counts = new ConcurrentHashMap<>();
        CountDownLatch Latch = new CountDownLatch(1000);
        String key = "A";

        ExecutorService executor = Executors.newFixedThreadPool(1000);
        for(int i = 0; i < 1000; i++) {
            executor.submit(() -> {
                Latch.countDown();
                counts.merge(key, 1, Integer::sum);
            });
        }
        Latch.await();
        executor.shutdown();
        System.out.printf("counts : %d", counts.get(key));
    }
}
