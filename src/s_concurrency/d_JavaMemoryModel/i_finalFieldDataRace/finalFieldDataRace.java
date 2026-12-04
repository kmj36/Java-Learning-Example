package s_concurrency.d_JavaMemoryModel.i_finalFieldDataRace;

import java.util.Timer;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

class Task {
    public String taskName;
    public Timeout owner;
}

class Timeout {
    private final int timeout;
    private static final BlockingQueue<Task> queue = new LinkedBlockingQueue<>();

    static final AtomicInteger sawZero = new AtomicInteger();
    static final AtomicInteger sawThirty = new AtomicInteger();

    Timeout(Task newTask) {
        newTask.taskName = "new Task";
        newTask.owner = this;
        queue.add(newTask);
        spin();                      //     탈출 ~ final 쓰기 사이 간격을 벌려 관찰 확률을 높임
        timeout = 30;
    }

    private static void spin() {
        long end = System.nanoTime() + 50_000;
        while (System.nanoTime() < end) Thread.onSpinWait();
    }

    public static void checkQueue() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Task task = queue.take();
                int t = task.owner.timeout;
                if (t == 0) sawZero.incrementAndGet();
                else        sawThirty.incrementAndGet();
            } catch (InterruptedException e) {
                return;
            }
        }
    }
}
public class finalFieldDataRace {
    static void main(String[] args) throws InterruptedException {
        Thread consumer = new Thread(Timeout::checkQueue, "consumer");
        consumer.start();

        for (int i = 0; i < 10_000; i++) {
            new Timeout(new Task());
        }

        Thread.sleep(500);
        consumer.interrupt();
        consumer.join();

        System.out.println("timeout == 0  - count: " + Timeout.sawZero.get());
        System.out.println("timeout == 30 - count: " + Timeout.sawThirty.get());
    }
}
