package s_concurrency.c_Synchronized.w_LivelockSolveFixedOrder;

import java.util.concurrent.locks.ReentrantLock;

class LivelockSolveFixedOrderDemo {
    private static class Utensil {
        private final String name;
        private final int order;                          // 전역 락 순서
        private final ReentrantLock lock = new ReentrantLock();

        Utensil(String name, int order) {
            this.name = name;
            this.order = order;
        }
    }

    private final Utensil spoon = new Utensil("숟가락", 0);
    private final Utensil chopsticks = new Utensil("젓가락", 1);

    private void pause(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { }
    }

    private void eat(String name, Utensil x, Utensil y) {
        Utensil first  = x.order < y.order ? x : y;
        Utensil second = (first == x) ? y : x;

        first.lock.lock();
        try {
            pause(50);                                    // 같은 지연을 줘도 문제 없음
            second.lock.lock();                           // tryLock 아님: 양보 없이 대기
            try {
                System.out.println(name + " 완료");
            } finally { second.lock.unlock(); }
        } finally { first.lock.unlock(); }
    }

    public void run() {
        new Thread(() -> eat("A", spoon, chopsticks), "A Thread").start();
        new Thread(() -> eat("B", chopsticks, spoon), "B Thread").start();
    }
}

public class LivelockSolveFixedOrder {
    static void main(String[] args) {
        LivelockSolveFixedOrderDemo livelock = new LivelockSolveFixedOrderDemo();
        livelock.run();
    }
}
