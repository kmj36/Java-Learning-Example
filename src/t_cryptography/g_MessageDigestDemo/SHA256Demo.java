package t_cryptography.g_MessageDigestDemo;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class SHA256Demo {
    static void main(String[] args) throws NoSuchAlgorithmException {
        String input = "Hello, World!";
        MessageDigest md = MessageDigest.getInstance("SHA-256");

        md.update(input.getBytes(StandardCharsets.UTF_8));
        byte[] hash = md.digest();
        String hex = HexFormat.of().formatHex(hash);

        System.out.println("\"Hello, World!\" : " + hex);

        md.reset();
        String input2 = "asdf";

        md.update(input2.getBytes(StandardCharsets.UTF_8));
        byte[] hash2 = md.digest();
        String hex2 = HexFormat.of().formatHex(md.digest());

        System.out.println("\"asdf\" : " + hex2);

        System.out.printf("SHA-256 length: %d%n", md.getDigestLength());

        System.out.printf("is two Hash Equal? : %s", MessageDigest.isEqual(hash, hash2));
    }
}
