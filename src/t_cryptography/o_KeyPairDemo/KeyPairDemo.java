package t_cryptography.o_KeyPairDemo;

import javax.security.auth.DestroyFailedException;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PublicKey;
import java.util.Base64;

public class KeyPairDemo {
    static void main(String[] args) throws GeneralSecurityException, DestroyFailedException {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(1024);
        KeyPair kp = kpg.generateKeyPair();

        System.out.println("알고리즘 : " + kp.getPublic().getAlgorithm());
        System.out.println("키 포맷 : " + kp.getPublic().getFormat());
        System.out.println("비밀키 : " + Base64.getEncoder().encodeToString(kp.getPrivate().getEncoded()));
        System.out.println("공개키 : " + Base64.getEncoder().encodeToString(kp.getPublic().getEncoded()));
    }
}
