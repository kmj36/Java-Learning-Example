package s_concurrency.d_JavaMemoryModel.e_DRF_SC;

import java.util.concurrent.atomic.AtomicInteger;

class Counter {
    private int count = 0;
    private AtomicInteger countSafe = new AtomicInteger(0);

    void increment() {
        count++;
    }

    public int getCount() {
        return count;
    }

    void incrementSafe() {
        countSafe.incrementAndGet();
    }

    public int getCountSafe() {
        return countSafe.get();
    }
}

public class Datarace {
    static void main(String[] args) throws InterruptedException {
        Counter c = new Counter();

        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 100_000; i++) {
                c.increment();
                c.incrementSafe();
            }
        });
        Thread t2 = new Thread(() -> {
            for (int i = 0; i < 100_000; i++) {
                c.increment();
                c.incrementSafe();
            }
        });

        t1.start(); t2.start();
        t1.join(); t2.join();

        System.out.printf("result(int) : %d%n", c.getCount());
        System.out.printf("result(AtomicInteger) : %d%n", c.getCountSafe());
    }
}
