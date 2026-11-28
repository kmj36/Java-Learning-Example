package s_concurrency.d_JavaMemoryModel.c_ReleaseAcquire;

class HappensBeforeDemo {
    private static final Object lock = new Object();
    private int shared;
    private boolean ready;

    void setShared() {
        synchronized (lock) {
            shared = 42;
            ready = true;
        }
    }

    void getShared() {
        while (true) {
            synchronized (lock) {
                if(ready) {
                    System.out.println("shared = " + shared);
                    return;
                }
            }
            Thread.onSpinWait();
        }
    }
}

public class ReleaseAcquire {
    static void main(String[] args) {
        HappensBeforeDemo demo = new HappensBeforeDemo();

        Thread setter = new Thread(demo::setShared);
        Thread getter = new Thread(demo::getShared);

        setter.start();
        getter.start();
    }
}
