package t_cryptography.b_Providers;

import java.security.Provider;
import java.security.Security;

public class getProviders {
    static void main(String[] args) {
        // JDK 버전에 따라 Provider 목록이 다름.
        System.out.printf("[JDK %s]%n", System.getProperty("java.version"));
        for (Provider p : Security.getProviders()) {
            System.out.println(p.getName() + " " + p.getVersionStr());
        }
    }
}
