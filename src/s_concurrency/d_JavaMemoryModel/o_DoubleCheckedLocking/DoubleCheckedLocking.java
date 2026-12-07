package s_concurrency.d_JavaMemoryModel.o_DoubleCheckedLocking;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

class Singleton {
    static final AtomicInteger constructed = new AtomicInteger();
    private static volatile Singleton instance; // volatile 필수

    int value; // final 아님 → final 필드 의미론의 보호를 받지 않음.

    private Singleton() {
        constructed.incrementAndGet();
        value = 42;
    }

    static Singleton getInstance() {
        Singleton local = instance; // fast path: volatile 읽기 1회.
        if (local == null) {
            synchronized (Singleton.class) {
                local = instance; // 락 안에서 재확인.
                if (local == null) instance = local = new Singleton();
            }
        }
        return local; // instance 를 다시 읽지 않음 → volatile 읽기 횟수 최소화.
    }
}

// 비교용: volatile 없는 DCL.
class BrokenSingleton {
    static final AtomicInteger constructed = new AtomicInteger();
    private static BrokenSingleton instance; // volatile 없음

    int value;

    private BrokenSingleton() {
        constructed.incrementAndGet();
        value = 42;
    }

    static BrokenSingleton getInstance() {
        BrokenSingleton local = instance; // 락 없는 plain 읽기 → happens-before 없음.
        if (local == null) {
            synchronized (BrokenSingleton.class) {
                local = instance;
                if (local == null) instance = local = new BrokenSingleton();
            }
        }
        return local; // value == 0 인 객체가 반환될 수 있음. (JMM 상 허용)
    }
}

public class DoubleCheckedLocking {
    public static void main(String[] args) throws InterruptedException {
        int threadCount = 100;

        test("volatile DCL   ", threadCount,
                Singleton::getInstance, s -> s.value, Singleton.constructed);
        test("non-volatile DCL", threadCount,
                BrokenSingleton::getInstance, s -> s.value, BrokenSingleton.constructed);
    }

    static <T> void test(String name, int threadCount, Supplier<T> getter,
                         java.util.function.ToIntFunction<T> valueOf,
                         AtomicInteger constructed) throws InterruptedException {
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        Set<Object> instances = ConcurrentHashMap.newKeySet();
        AtomicInteger partiallyConstructed = new AtomicInteger();

        try (ExecutorService executor = Executors.newFixedThreadPool(threadCount)) {
            for (int i = 0; i < threadCount; i++) {
                executor.execute(() -> {
                    readyLatch.countDown();
                    try {
                        startLatch.await();
                        T s = getter.get();
                        instances.add(s);
                        if (valueOf.applyAsInt(s) != 42) {
                            partiallyConstructed.incrementAndGet();
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            }
            readyLatch.await();
            startLatch.countDown();
        }

        System.out.printf("%s - 인스턴스 수: %d, 생성자 호출: %d, 미완성 객체 관측: %d%n",
                name, instances.size(), constructed.get(), partiallyConstructed.get());
    }
}