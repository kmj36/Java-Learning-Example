package s_concurrency.e_VirtualThreads.g_PinningSolve;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.IntStream;

public class VirtualThreadsPinningSolve {
    public static void main(String[] args) {
        PinningSolveDemo.run("ReentrantLock", () -> {
            ReentrantLock lock = new ReentrantLock();
            lock.lock();
            try {
                PinningSolveDemo.sleep(); // synchronized 와 다르게, 모니터 소유권을 Virtual Thread 로 인식.
            } finally {
                lock.unlock();
            }
        });
    }
}

class PinningSolveDemo {
    private static final int TASKS = 10;

    public static void run(String label, Runnable task) {
        Instant start = Instant.now();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, TASKS).forEach(i -> executor.submit(task));
        }
        System.out.printf("%-14s %d ms%n", label,
                Duration.between(start, Instant.now()).toMillis());
    }

    public static void sleep() {
        try {
            Thread.sleep(Duration.ofMillis(100));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
