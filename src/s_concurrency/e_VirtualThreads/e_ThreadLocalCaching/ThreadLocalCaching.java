package s_concurrency.e_VirtualThreads.e_ThreadLocalCaching;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

class ObjectCachingTest {
    final AtomicInteger created = new AtomicInteger();
    final ThreadLocal<SimpleDateFormat> FMT = ThreadLocal.withInitial(() -> {
        created.incrementAndGet();                        // 생성 횟수 기록
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    });

    void run(String name, ExecutorService ex) {
        created.set(0);
        try (ex) {
            for (int i = 0; i < 10_000; i++)
                ex.submit(() -> FMT.get().format(new Date()));
        }
        System.out.println(name + ": 작업 10000개, 생성 " + created.get() + "개");
    }
}

public class ThreadLocalCaching {
    static void main(String[] args) {
        ObjectCachingTest c = new ObjectCachingTest();

        c.run("고정 풀(스레드 8개)", Executors.newFixedThreadPool(8));
        c.run("virtual thread", Executors.newVirtualThreadPerTaskExecutor());
    }
}
