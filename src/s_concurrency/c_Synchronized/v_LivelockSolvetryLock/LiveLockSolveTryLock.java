package s_concurrency.c_Synchronized.v_LivelockSolvetryLock;

import java.util.concurrent.ThreadLocalRandom;

class LivelockSolveTryLockDemo {
    private class Diner {
        private final String name;
        private volatile boolean hungry = true;
        Diner(String name) {
            this.name = name;
        }
    }

    private volatile Diner spoonOwner;

    private void pause(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { }
    }

    private void eat(Diner me, Diner partner) throws InterruptedException {
        while (me.hungry) {
            if (spoonOwner != me) {
                pause(1);
                continue;
            }
            if (partner.hungry) {
                System.out.println(me.name + " -> " + partner.name + " 양보");
                spoonOwner = partner;
                pause(100);
                Thread.sleep(ThreadLocalRandom.current().nextInt(1, 20));
            }
            me.hungry = false;
            System.out.println(me.name + " 완료 ");
            spoonOwner = partner;
        }
    }

    public void run() {
        Diner A = new Diner("A");
        Diner B = new Diner("B");
        spoonOwner = A;

        new Thread(() -> {
            try {
                eat(A, B);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }, "A Thread").start();
        new Thread(() -> {
            try {
                eat(B, A);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }, "B Thread").start();
    }
}

public class LiveLockSolveTryLock {
    static void main(String[] args) {
        LivelockSolveTryLockDemo livelock = new LivelockSolveTryLockDemo();
        livelock.run();
    }
}
