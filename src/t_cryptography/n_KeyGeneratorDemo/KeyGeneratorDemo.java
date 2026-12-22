package t_cryptography.n_KeyGeneratorDemo;

import javax.crypto.KeyGenerator;
import java.security.GeneralSecurityException;
import java.util.Base64;
import javax.crypto.SecretKey;

public class KeyGeneratorDemo {
    public static void main(String[] args) throws GeneralSecurityException {
        KeyGenerator kg = KeyGenerator.getInstance("AES");
        kg.init(256);
        SecretKey key = kg.generateKey();

        System.out.println("AES-256 대칭키 : " + Base64.getEncoder().encodeToString(key.getEncoded()));
        System.out.println("알고리즘 : " + key.getAlgorithm());
        System.out.println("키 포맷 : " + key.getFormat());

        KeyGenerator kg2 = KeyGenerator.getInstance("ChaCha20");
        SecretKey key2 = kg2.generateKey();

        System.out.println("ChaCha20 대칭키 : " + Base64.getEncoder().encodeToString(key2.getEncoded()));
        System.out.println("알고리즘 : " + key2.getAlgorithm());
        System.out.println("키 포맷 : " + key2.getFormat());
    }
}
