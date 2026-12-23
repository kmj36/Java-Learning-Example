package t_cryptography.q_KeyStoreDemo;

import java.io.File;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.util.Base64;
import java.util.Collections;
import java.util.function.Consumer;
import java.util.function.Function;

public class KeyStoreDemo {
    public static void main(String[] args) throws GeneralSecurityException, IOException {
        char[] pw = "12345678".toCharArray();
        KeyStore ks = KeyStore.getInstance(new File("src/t_cryptography/q_KeyStoreDemo/cert.pfx"), pw);
        Function<byte[], String> encoder = Base64.getEncoder()::encodeToString;
        Consumer<String> println = System.out::println;

        // 별칭 확인
        for (String alias : Collections.list(ks.aliases())) {
            System.out.printf("[alias=%s  key=%b  cert=%b]%n",
                    alias, ks.isKeyEntry(alias), ks.isCertificateEntry(alias));
        }

        KeyStore.PrivateKeyEntry entry = (KeyStore.PrivateKeyEntry) ks.getEntry("cert", new KeyStore.PasswordProtection(pw));
        PrivateKey key = entry.getPrivateKey();
        Certificate[] chain = entry.getCertificateChain();

        println.accept("[가져온 인증서 비밀키]: " + encoder.apply(key.getEncoded()));
        println.accept("[인증서 체인 개수]: " + chain.length);
        println.accept("");
        for(int i = 0; i < chain.length; i++) {
            println.accept("[" + (i+1) + "번 인증서]");
            println.accept("[인증서 타입] : " + chain[i].getType());
            println.accept("[인증서 서명 값] : " + encoder.apply(chain[i].getEncoded()));
            println.accept("[인증서 공개 키] : " + encoder.apply(chain[i].getPublicKey().getEncoded()));
            println.accept("");
        }
    }
}
