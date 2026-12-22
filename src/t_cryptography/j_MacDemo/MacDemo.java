package t_cryptography.j_MacDemo;

import javax.crypto.KeyGenerator;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.HexFormat;

public class MacDemo {
    static void main(String[] args) throws GeneralSecurityException {
        String test = "Hello, World!";

        KeyGenerator kg = KeyGenerator.getInstance("HMACSHA256");
        SecretKey key = kg.generateKey();
        //SecretKey key = new SecretKeySpec("test".getBytes(), "HMACSHA256");

        Mac mac = Mac.getInstance("HMACSHA256");
        mac.init(key);

        byte[] tag = mac.doFinal(test.getBytes(StandardCharsets.UTF_8));
        byte[] expected = mac.doFinal(test.getBytes(StandardCharsets.UTF_8));
        boolean ok = MessageDigest.isEqual(tag, expected);

        System.out.println("Key (base64) : " + Base64.getEncoder().encodeToString(key.getEncoded()));
        System.out.println("tag == expected");
        System.out.printf("%s == %s : %s", HexFormat.of().formatHex(tag), HexFormat.of().formatHex(expected), ok);
    }
}
