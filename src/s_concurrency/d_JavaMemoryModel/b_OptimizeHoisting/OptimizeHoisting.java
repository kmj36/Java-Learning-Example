package s_concurrency.d_JavaMemoryModel.b_OptimizeHoisting;

class stopFlag {
    private boolean isStopped = false;
    private int num;

    void run() throws InterruptedException {
        while(!isStopped) {
           num++;
        }
    }

    void Stop() {
        isStopped = true;
    }
}

public class OptimizeHoisting {
    static void main(String[] args) throws InterruptedException {
        stopFlag task = new stopFlag();

        Thread t1 = new Thread(() -> {
            try {
                System.out.printf("[%s]: num 증가.%n", Thread.currentThread().getName());
                task.run();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });

        Thread t2 = new Thread(() -> {
            System.out.printf("[%s]: isStopped = true.%n", Thread.currentThread().getName());
            task.Stop();
        });

        t1.start();
        Thread.sleep(2000);
        t2.start();

        t1.join();
        t2.join();
    }
}
