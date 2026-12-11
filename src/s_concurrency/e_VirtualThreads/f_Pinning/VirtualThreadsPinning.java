package s_concurrency.e_VirtualThreads.f_Pinning;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.IntStream;

public class VirtualThreadsPinning {
    public static void main(String[] args) {
        PinningDemo.run("synchronized", () -> {
            Object lock = new Object();
            synchronized (lock) {
                PinningDemo.sleep(); // carrier에 pinned된 채 블로킹
            }
        });

        PinningDemo.run("ReentrantLock", () -> {
            ReentrantLock lock = new ReentrantLock();
            lock.lock();
            try {
                PinningDemo.sleep(); // unmount 가능 → carrier 반납
            } finally {
                lock.unlock();
            }
        });
    }
}

class PinningDemo {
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
