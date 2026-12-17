package s_concurrency.e_VirtualThreads.h_ScopedValue;

import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

class CountStore {
    private static final ScopedValue<AtomicInteger> COUNTS = ScopedValue.newInstance();
    private static final Random rand = new Random();

    public static ScopedValue<AtomicInteger> getCOUNTS() {
        return COUNTS;
    }

    public static Random getRand() {
        return rand;
    }
}

public class ScopedValueDemo {
    public static void main(String[] args) {
        Runnable task = () -> {
            int max = CountStore.getRand().nextInt(1000);

            for (int i = 0; i < max; i++) {
                CountStore.getCOUNTS().get().incrementAndGet();
            }
            System.out.println(Thread.currentThread() + " 결과: " + CountStore.getCOUNTS().get().get());
        };

        try (ExecutorService ex = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 10; i++) {
                ex.submit(() -> {
                    ScopedValue.where(CountStore.getCOUNTS(), new AtomicInteger(0))
                            .run(task);
                });
            }
        }
    }
}
