package s_concurrency.c_Synchronized.t_Livelock;

class LivelockDemo {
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

    private void eat(Diner me, Diner partner) {
        while (me.hungry) {
            if (spoonOwner != me) {
                pause(1);
                continue;
            }
            if (partner.hungry) {
                System.out.println(me.name + " -> " + partner.name + " 양보");
                spoonOwner = partner;
                pause(100);
                continue;
            }
        }
        me.hungry = false;
        System.out.println(me.name + " 완료 ");
        spoonOwner = partner;
    }

    public void run() {
        Diner A = new Diner("A");
        Diner B = new Diner("B");
        spoonOwner = A;

        new Thread(() -> eat(A, B), "A Thread").start();
        new Thread(() -> eat(B, A), "B Thread").start();
    }
}

public class LiveLock {
    static void main(String[] args) {
        LivelockDemo livelock = new LivelockDemo();
        livelock.run();
    }
}
