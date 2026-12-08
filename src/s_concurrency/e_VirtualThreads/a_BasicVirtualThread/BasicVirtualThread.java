package s_concurrency.e_VirtualThreads.a_BasicVirtualThread;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class BasicVirtualThread {
    static void main(String[] args) throws InterruptedException {
        AtomicInteger num = new AtomicInteger(0);

        Runnable task = () -> {
            for (int i = 0; i < 100; i++) {
                num.incrementAndGet();
            }
        };

        // 1. 가상 스레드 즉시 시작 'Thread.ofVirtual().start(Runnable)' 과 같음.
        Thread t1 = Thread.startVirtualThread(task);
        t1.join();
        System.out.println("[startVirtualThread(Runnable)] num : " + num.toString());

        // 2. Builder: 이름, 시작 여부 지정
        Thread t2 = Thread.ofVirtual().name("worker-", 0).start(task);
        t2.join();
        System.out.println("[Thread.ofVirtual().name(\"worker-\", 0).start(Runnable)] num : " + num.toString());

        Thread t3 = Thread.ofVirtual().name("duke").unstarted(task);
        t3.start();
        t3.join();
        System.out.println("[Thread.ofVirtual().name(\"duke\", 0).unstart(Runnable).start()] num : " + num.toString());

        // 3. ThreadFactory: 같은 속성의 스레드를 여러개 만들 때
        ThreadFactory factory = Thread.ofVirtual().name("req-", 1).factory();
        int threadCount = 5;
        Thread[] threads = new Thread[threadCount];

        for (int i = 0; i < threadCount; i++) {
            threads[i] = factory.newThread(task);
            threads[i].start();
        }

        for (int i = 0; i < threadCount; i++)
            threads[i].join();

        System.out.println("[Thread.ofVirtual().name(\"req-\", 1).factory().for i 5] num : " + num.toString());

        // 4. ExecutorService: Thread 사용 실무 표준
        try (ExecutorService ex = Executors.newVirtualThreadPerTaskExecutor()) {
            ex.execute(task);
        }
        System.out.println("[ExecutorService ex = Executors.newVirtualThreadPerTaskExecutor()] num : " + num.toString());

        // 5. 이름 있는 Virtual thread 로 executor 구성
        try(ExecutorService named = Executors.newThreadPerTaskExecutor(factory)) {
            named.execute(task);
        }
        System.out.println("[ExecutorService named = Executors.newThreadPerTaskExecutor(Thread.ofVirtual())] num : " + num.toString());
    }
}
