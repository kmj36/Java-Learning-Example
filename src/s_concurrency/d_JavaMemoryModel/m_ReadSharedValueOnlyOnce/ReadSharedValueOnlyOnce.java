package s_concurrency.d_JavaMemoryModel.m_ReadSharedValueOnlyOnce;

class SharedValueClass {
    public volatile Integer value;
}

public class ReadSharedValueOnlyOnce {
    private static volatile boolean isStop = false;

    static void main(String[] args) throws InterruptedException {
        SharedValueClass c = new SharedValueClass();
        long[] torn = new long[2];

        Thread Setter = new Thread(() -> {
            while(!isStop) {
                c.value = null;
                c.value = 1;
            }
        });
        Thread invalidRead = new Thread(() -> {
            for (int i = 0; i < 100_000; i++) {
                if(c.value != null)
                    torn[0] += (c.value == null) ? 1 : 0;
            }
        });
        Thread validRead = new Thread(() -> {
            for (int i = 0; i < 100_000; i++) {
                Integer ClassValue = c.value;
                if(ClassValue != null)
                    torn[1] += (ClassValue == null) ? 1 : 0;
            }
        });

        Setter.start();
        invalidRead.start();
        validRead.start();

        invalidRead.join();
        validRead.join();
        isStop = true;

        Setter.join();

        System.out.printf("torn [invalidRead]: %d, [validRead]: %d", torn[0], torn[1]);
    }
}
