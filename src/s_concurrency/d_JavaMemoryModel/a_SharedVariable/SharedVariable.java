package s_concurrency.d_JavaMemoryModel.a_SharedVariable;

class Counter {
    static int total; // 공유 변수 (static field)
    int count; // 공유 변수 (instance field)
    int[] buf = new int[8]; // 공유 변수 buf[i]

    void add(int n) {
        int local = n * 2;
        count += local; // 공유 변수 접근은 JMM 대상
    }
}

public class SharedVariable {
    static void main(String[] args) throws InterruptedException {
        Counter counter = new Counter();

        Runnable task = () -> {
            for(int i = 0; i < 100_000; i++)
                counter.add(1);
        };

        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);
        Thread t3 = new Thread(task);

        t1.start(); t2.start(); t3.start();
        t1.join(); t2.join(); t3.join();

        System.out.println("기대값: 600000, 실제값: " + counter.count);
    }
}
