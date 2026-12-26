package t_cryptography.v_SecureRandomDemo;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

public class SecureRandomDemo {
    static void main(String[] args) throws NoSuchAlgorithmException {
        // 랜덤 값
        SecureRandom rand = new SecureRandom();
        byte[] randomBytes = new byte[16];
        rand.nextBytes(randomBytes);
        System.out.println("Byte[16] 랜덤값 : " + HexFormat.of().formatHex(randomBytes));

        // 고정 시드 값
        SecureRandom seedRandom = new SecureRandom();
        seedRandom.setSeed(-6113761326748789280L);
        byte[] seedRandomBytes2 = new byte[16];
        byte[] seedRandomBytes3 = new byte[16];

        seedRandom.nextBytes(seedRandomBytes2);
        seedRandom.nextBytes(seedRandomBytes3);

        System.out.println("generateSeed[16] 고정 시드 랜덤값 : " + HexFormat.of().formatHex(seedRandomBytes2));
        System.out.println("generateSeed[16] 고정 시드 랜덤값 2 : " + HexFormat.of().formatHex(seedRandomBytes3));

        // 강한 SecureRandom 호출
        SecureRandom strongRand = SecureRandom.getInstanceStrong();
        KeyGenerator kg = KeyGenerator.getInstance("AES");
        kg.init(256, strongRand);
        SecretKey key = kg.generateKey();
        System.out.println("Strong Random AES Key : " + HexFormat.of().formatHex(key.getEncoded()));

        String strongAlgos = java.security.Security.getProperty("securerandom.strongAlgorithms");
        System.out.println(strongAlgos);
    }
}
