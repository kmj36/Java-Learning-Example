package t_cryptography.c_CipherDemo;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

class AesGcmDemo {
    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int IV_LEN = 12;

    private static final int TAG_BITS = 128;
    private static final SecureRandom RNG = new SecureRandom();

    public static byte[] encrypt(SecretKey key, byte[] plain, byte[] aad) throws GeneralSecurityException {
        byte[] iv = new byte[IV_LEN];
        RNG.nextBytes(iv);

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));

        if (aad != null)
            cipher.updateAAD(aad);

        byte[] ct = cipher.doFinal(plain);
        return ByteBuffer.allocate(IV_LEN + ct.length).put(iv).put(ct).array();
    }

    public static byte[] decrypt(SecretKey key, byte[] ivCt, byte[] aad) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, ivCt, 0, IV_LEN));

        if (aad != null)
            cipher.updateAAD(aad);

        return cipher.doFinal(ivCt, IV_LEN, ivCt.length - IV_LEN);
    }
}

public class CipherDemo {
    static void main(String[] args) throws GeneralSecurityException {
        String plain = "안녕하세요, Hello";
        String aad = "test";
        SecretKey key = new SecretKeySpec("aefae792f55c60717b8f7d43c63b3c46".getBytes(), "AES");

        byte[] encrypted = AesGcmDemo.encrypt(key, plain.getBytes(), aad.getBytes());
        byte[] decrypted = AesGcmDemo.decrypt(key, encrypted, aad.getBytes());

        System.out.printf("원문: %s%n", plain);
        System.out.printf("암호화: %s%n", Base64.getEncoder().encodeToString(encrypted));
        System.out.printf("복호화: %s", new String(decrypted));
    }
}
