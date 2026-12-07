package s_concurrency.d_JavaMemoryModel.n_holderIdiom;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

class Counter {
    static final AtomicInteger constructed = new AtomicInteger();

    private Counter() {
        constructed.incrementAndGet();
        sleepQuietly(10); // 경쟁 구간을 넓혀 동시 진입 유도.
    }

    private static class Holder {
        static final Counter INSTANCE = new Counter();
    }

    public static Counter instance() {
        return Holder.INSTANCE;
    }

    // Counter 클래스는 초기화되지만 Holder 는 초기화되지 않음.
    static void hello() {
        System.out.println("Counter.hello() 호출");
    }

    static void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

// 비교용: 동기화 없는 지연 초기화.
class UnsafeCounter {
    static final AtomicInteger constructed = new AtomicInteger();
    private static UnsafeCounter instance;

    private UnsafeCounter() {
        constructed.incrementAndGet();
        Counter.sleepQuietly(10);
    }

    static UnsafeCounter instance() {
        if (instance == null) {          // check-then-act 경쟁.
            instance = new UnsafeCounter();
        }
        return instance;
    }
}

public class InitializationOnDemandHolderIdiom {
    public static void main(String[] args) throws InterruptedException {
        int threadCount = 100;

        // 1. 지연 확인.
        Counter.hello();
        System.out.println("instance() 호출 전 생성 횟수: " + Counter.constructed.get()); // 0

        // 2. 동시 접근 시 인스턴스 유일성 확인.
        int safe = distinctInstances(threadCount, Counter::instance);
        System.out.printf("Holder idiom  - 인스턴스 수: %d, 생성자 호출: %d%n",
                safe, Counter.constructed.get());

        int unsafe = distinctInstances(threadCount, UnsafeCounter::instance);
        System.out.printf("UnsafeCounter - 인스턴스 수: %d, 생성자 호출: %d%n",
                unsafe, UnsafeCounter.constructed.get());
    }

    static int distinctInstances(int threadCount, Supplier<?> getter) throws InterruptedException {
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        // equals 미재정의 → 객체 동일성(identity)으로 구분됨.
        Set<Object> instances = ConcurrentHashMap.newKeySet();

        // close() = shutdown() + 모든 작업 종료 대기. (Java 19+)
        try (ExecutorService executor = Executors.newFixedThreadPool(threadCount)) {
            for (int i = 0; i < threadCount; i++) {
                executor.execute(() -> {
                    readyLatch.countDown();
                    try {
                        startLatch.await();
                        instances.add(getter.get());
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            }
            readyLatch.await();
            startLatch.countDown();
        }
        // executor 종료 대기가 happens-before 를 만들어 instances 를 안전하게 읽음.
        return instances.size();
    }
}