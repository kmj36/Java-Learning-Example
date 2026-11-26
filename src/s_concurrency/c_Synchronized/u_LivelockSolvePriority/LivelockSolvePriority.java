package s_concurrency.c_Synchronized.u_LivelockSolvePriority;

class LivelockSolveDemo {
    private static class Processor {
        private final String name;
        private int priority = 0; // 우선순위 추가

        private volatile boolean token = true;

        Processor(String name, int priority) {
            this.name = name;
            this.priority = priority;
        }
    }

    private volatile Processor tokenOwner;

    private void pause(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { }
    }

    private void process(Processor me, Processor partner) {
        while (me.token) {
            if (tokenOwner != me) {
                pause(1);
                continue;
            }
            if (partner.token && me.priority < partner.priority) { // 우선순위에 따라 처리 순서가 정렬됨.
                System.out.println(me.name + " -> " + partner.name + " 토큰 양보");
                tokenOwner = partner;
                pause(100);
                continue;
            }
            me.token = false;
            System.out.println(me.name + " 완료");
            tokenOwner = partner;
        }
    }

    public void run() {
        Processor A = new Processor("A", 0); // 우선순위가 0, 0 으로 같아도 서로 토큰을 양보하지 않으므로 해결됨.
        Processor B = new Processor("B", 100);
        tokenOwner = A;

        new Thread(() -> process(A, B), "A Thread").start();
        new Thread(() -> process(B, A), "B Thread").start();
    }
}

public class LivelockSolvePriority {
    static void main(String[] args) {
        LivelockSolveDemo livestock = new LivelockSolveDemo();
        livestock.run();
    }
}
