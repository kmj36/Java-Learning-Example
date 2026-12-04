package s_concurrency.d_JavaMemoryModel.h_synchronizedMonitor;

class synchronizedMonitorDemo {
    private final static Object lock = new Object();
    private int value;

    void increment() {
        for (int i = 0; i < 100_000; i++) {
            synchronized (lock) {
                value++;
            }
        }
    }

    public int getValue() {
        synchronized (lock) {
            return value;
        }
    }
}

public class SynchronizedMonitor {
    static void main(String[] args) throws InterruptedException {
        synchronizedMonitorDemo c = new synchronizedMonitorDemo();
        Thread inc1 = new Thread(c::increment);
        Thread inc2 = new Thread(c::increment);
        Thread inc3 = new Thread(c::increment);

        inc1.start(); inc2.start(); inc3.start();
        inc1.join(); inc2.join(); inc3.join();

        System.out.println("result: " + c.getValue());
    }
}
