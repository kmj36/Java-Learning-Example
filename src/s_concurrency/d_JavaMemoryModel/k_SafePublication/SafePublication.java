package s_concurrency.d_JavaMemoryModel.k_SafePublication;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

class SafePublicationClass {
    public static class Holder {
        Integer value;

        public Holder(Integer newValue) {
            value = newValue;
        }
    }

    void setHolder(Integer newValue) {
        holder = new Holder(newValue);
    }

    Holder getHolder() {
        return holder;
    }

    private static Holder holder;
    // private static final Holder holder = new Holder(42); // 1. [static 초기화 사용]
    // private volatile Holder holder;                      // 2. [volatile 필드 사용]

    // 3. [올바르게 생성된 객체의 final 필드에 저장]
    //public static class Container {
    //    final Holder holder;
    //
    //    Container(Integer newValue) {
    //        holder = new Holder(newValue);
    //        // this 를 생성자 밖으로 누출하지 않음. = "올바르게 생성됨"
    //    }
    //}
    //static Container container;
    //void setHolder(Integer newValue) {
    //    container = new Container(newValue);
    //}
    //Container getContainer() {
    //    return container;
    //}

    // 4. [락으로 보호되는 필드에 저장. (읽기 포함)]
    //private static final Object lock = new Object();
    //private static Holder holder;
    //void setHolder(Integer newValue) {
    //    synchronized (lock) {
    //        holder = new Holder(newValue);
    //    }
    //}
    //Holder getHolder() {
    //    synchronized (lock) { // 읽기 또한 같은 lock 으로 잠구어야 올바르게 상호배제됨.
    //        return holder;
    //    }
    //}

    // 5. [동시성 컬렉션이나, BlockingQueue 활용]
    //private final BlockingQueue<Holder> queue = new ArrayBlockingQueue<>(1);

    //void setHolder(Integer value) throws InterruptedException {
    //    queue.put(new Holder(value));
    //}

    //Holder getHolder(long timeout, TimeUnit unit) throws InterruptedException {
    //    return queue.poll(timeout, unit);
    //}
}

public class SafePublication {
    public static void main(String[] args) throws InterruptedException {
        SafePublicationClass c = new SafePublicationClass();

        Thread setHolderThread = new Thread(() -> {
            c.setHolder(42);

            // 5. [동시성 컬렉션이나, BlockingQueue 활용]
            //try {
            //    c.setHolder(42);
            //} catch (InterruptedException e) {
            //    throw new RuntimeException(e);
            //}
        }, "SetHolderThread");

        Thread getHolderThread = new Thread(() -> {
            // [원본]
            SafePublicationClass.Holder holder = c.getHolder();
            System.out.println(holder.value);

            // 2. [volatile 읽기.]
            // SafePublicationClass.Holder holder;
            // while((holder = c.getHolder()) == null)
            //     Thread.onSpinWait(); // volatile 읽기이므로 스핀 대기가 언젠가 반드시 끝남.
            //System.out.println(holder.value);

            // 3. [올바르게 생성된 객체의 final 필드에 저장]
            //SafePublicationClass.Container container = c.getContainer();
            //if (container == null) {
            //    System.out.println("발행되지 않음.");
            //    return;
            //}
            //System.out.println(container.holder.value);

            // 4. [락으로 보호되는 필드에 저장. (읽기 포함)]
            //SafePublicationClass.Holder holder;
            //while ((holder = c.getHolder()) == null) {
            //    Thread.onSpinWait();
            //}
            //System.out.println(holder.value);

            // 5. [동시성 컬렉션이나, BlockingQueue 활용]
            //try {
            //    SafePublicationClass.Holder holder = c.getHolder(1, TimeUnit.SECONDS);
            //    if (holder == null) {
            //        System.out.println("타임아웃: 발행되지 않음");
            //        return;
            //    }
            //    System.out.println(holder.value);
            //} catch (InterruptedException e) {
            //    throw new RuntimeException(e);
            //}
        }, "GetHolderThread");

        setHolderThread.start();
        getHolderThread.start();

        setHolderThread.join();
        getHolderThread.join();
    }
}
