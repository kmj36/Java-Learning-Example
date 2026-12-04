package s_concurrency.d_JavaMemoryModel.f_volatile;

class FlagLoop {
    private volatile boolean isStop = false;
    int i = 0;

    void loop() throws InterruptedException {
        while(!isStop) {
            i++;
        }
    }

    void stop() {
        isStop = true;
    }
}

public class hoistingVolatile {
    static void main(String[] args) throws InterruptedException {
        FlagLoop f = new FlagLoop();

        Thread loopThread = new Thread(() -> {
            try {
                System.out.printf("[%s]: Thread loop.%n", Thread.currentThread().getName());
                f.loop();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });

        Thread stopper = new Thread(() -> {
            System.out.printf("[%s]: f = true.%n", Thread.currentThread().getName());
            f.stop();
        });

        loopThread.start();
        Thread.sleep(2000);
        stopper.start();

        loopThread.join();
        stopper.join();

        System.out.println("[Main]: Exit.");
    }
}
