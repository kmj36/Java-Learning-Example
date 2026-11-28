package s_concurrency.d_JavaMemoryModel.d_Volatile;

class VolatileDemo {
    private int shared;
    private volatile boolean ready = false; // 가시성 보장

    void setShared() {
        shared = 42;
        ready = true;
    }

    void getShared() {
        if(ready) {
            System.out.println("shared = " + shared);
        }
    }
}

public class VolatileVariable {
    static void main(String[] args) throws InterruptedException {
        VolatileDemo demo = new VolatileDemo();

        Thread setter = new Thread(demo::setShared);
        Thread getter = new Thread(demo::getShared);

        setter.start();
        Thread.sleep(50);

        getter.start();
    }
}
