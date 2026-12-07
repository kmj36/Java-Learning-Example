package s_concurrency.d_JavaMemoryModel.l_ImmutableSnapshotReplacement;

import java.util.Set;

class Server {
    record Configuration(String host, int port, boolean tls){}

    // 필드를 각각 volatile 로 두면 항상 메모리에 접근하면서 NEW host : OLD port 같은 현상이 발생함.
    // 설정 변경 시 객체 전체를 교체하는 것이 좋음.
    private volatile Configuration conf;

    public Server(Configuration config) {
        conf = config;
    }

    void reload(Configuration next) {
        conf = next;
    }

    Configuration snapshot() {
        return conf;
    }

    void run() {
        System.out.println("Server Started.");
        long handled = 0;
        long inconsistent = 0;

        while (!Thread.currentThread().isInterrupted()) {
            Configuration c = snapshot(); // 요청 하나 처리하는 동안 같은 스냅샷 사용.
            if (c.tls() != (c.port() == 8443)) {
                inconsistent++;
            }
            handled++;
        }

        System.out.println("Server Stopped. handled=" + handled + ", inconsistent=" + inconsistent);
    }
}

public class ImmutableSnapshotReplacement {
    public static void main(String[] args) throws InterruptedException {
        Server.Configuration local = new Server.Configuration("localhost", 8080, false);
        Server.Configuration prod = new Server.Configuration("api.example.com", 8443, true);
        Set<Server.Configuration> valid = Set.of(local, prod);

        Server serverLosAngeles = new Server(local);

        Thread serverThread = new Thread(serverLosAngeles::run, "ServerThread");

        // 설정을 계속 번갈아 교체.
        Thread reloadThread = new Thread(() -> {
            boolean toProd = true;
            while (!Thread.currentThread().isInterrupted()) {
                serverLosAngeles.reload(toProd ? prod : local);
                toProd = !toProd;
            }
        }, "ReloadThread");

        // 올바른 사용 vs 잘못된 사용 비교.
        long[] torn = new long[2]; // [0] 스냅샷 1회 읽기, [1] 필드마다 snapshot() 재호출
        Thread checkerThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                // 올바름: 참조를 한 번만 읽고 로컬 변수로 사용.
                Server.Configuration s = serverLosAngeles.snapshot();
                if (!valid.contains(s)) torn[0]++;

                // 잘못됨: 매번 snapshot() 을 다시 호출 → 서로 다른 스냅샷의 필드가 섞일 수 있음.
                Server.Configuration mixed = new Server.Configuration(
                        serverLosAngeles.snapshot().host(),
                        serverLosAngeles.snapshot().port(),
                        serverLosAngeles.snapshot().tls());
                if (!valid.contains(mixed)) torn[1]++;
            }
        }, "CheckerThread");

        serverThread.start();
        reloadThread.start();
        checkerThread.start();

        Thread.sleep(1000);

        reloadThread.interrupt();
        checkerThread.interrupt();
        serverThread.interrupt();

        reloadThread.join();
        checkerThread.join();
        serverThread.join();

        // join() 이 happens-before 를 만들어 주므로 torn 을 안전하게 읽을 수 있음.
        System.out.println("스냅샷 1회 읽기 불일치: " + torn[0]);
        System.out.println("필드마다 재호출 불일치: " + torn[1]);
    }
}