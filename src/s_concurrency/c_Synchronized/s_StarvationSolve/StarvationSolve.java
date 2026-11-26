package s_concurrency.c_Synchronized.s_StarvationSolve;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.locks.ReentrantLock;

class StarvationTask {
    private static final ReentrantLock lock = new ReentrantLock(true);

    public void run() throws InterruptedException {
        Thread greedy = new Thread(() -> {
            String ThreadName = Thread.currentThread().getName();

            while(true) {
                try {
                    lock.lock();
                    System.out.printf("[%s]: lock 획득.%n", ThreadName);
                    busy(2000);
                } finally {
                    lock.unlock();
                    System.out.printf("[%s]: lock 해제.%n", ThreadName);
                }
            }
        }, "Greedy");

        Thread victim = new Thread(() -> {
            String ThreadName = Thread.currentThread().getName();
            while(true) {
                try {
                    System.out.printf("[%s]: lock 대기 시작.%n", ThreadName);

                    Instant start = Instant.now();
                    lock.lock();
                    Instant end = Instant.now();

                    System.out.printf("[%s]: lock 획득 대기시간: %d.%n", ThreadName, Duration.between(start, end).getSeconds());
                } finally {
                    lock.unlock();
                }
            }
        }, "Victim");

        greedy.start();

        Thread.sleep(300);

        victim.start();
    }

    private void busy(long ms) {
        long end = System.nanoTime() + ms * 1_000_000;
        while (System.nanoTime() < end) { }
    }
}


public class StarvationSolve {
    static void main(String[] args) throws InterruptedException {
        StarvationTask task = new StarvationTask();
        task.run();
    }
}
