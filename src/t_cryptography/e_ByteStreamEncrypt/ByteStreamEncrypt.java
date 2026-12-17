package t_cryptography.e_ByteStreamEncrypt;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

class AesGcmStreamDemo {
    private static final String ALGORITHM = "AES/GCM/NoPadding";
    static final int IV_LEN = 12;
    private static final int TAG_BITS = 128;
    private static final int BUF_SIZE = 8192;
    private static final SecureRandom RNG = new SecureRandom();

    public static void encryptStream(SecretKey key, InputStream in, OutputStream out, byte[] aad) throws GeneralSecurityException, IOException {
        byte[] iv = new byte[IV_LEN];
        RNG.nextBytes(iv);

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
        if (aad != null) cipher.updateAAD(aad);

        out.write(iv);
        process(cipher, in, out);
    }

    public static void decryptStream(SecretKey key, InputStream in, OutputStream out, byte[] aad) throws GeneralSecurityException, IOException {
        byte[] iv = in.readNBytes(IV_LEN);
        if (iv.length != IV_LEN) throw new IOException("Invaild IV value.");

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
        if (aad != null) cipher.updateAAD(aad);

        process(cipher, in, out);
    }

    private static void process(Cipher cipher, InputStream in, OutputStream out) throws GeneralSecurityException, IOException {
        byte[] buf = new byte[BUF_SIZE];
        int n;
        while ((n = in.read(buf)) != -1) {
            byte[] chunk = cipher.update(buf, 0, n);
            if (chunk != null) out.write(chunk);  // update()는 null을 반환할 수 있음
        }
        out.write(cipher.doFinal());
    }
}

public class ByteStreamEncrypt {
    static void main(String[] args) throws GeneralSecurityException, IOException {
        byte[] aad = "Secured_File".getBytes(StandardCharsets.UTF_8);
        SecretKey key = new SecretKeySpec(HexFormat.of().parseHex("aefae792f55c60717b8f7d43c63b3c46"), "AES");

        Path src = Path.of("photo.jpg");
        Path enc = Path.of("photo.jpg.enc");
        Path dec = Path.of("photo_dec.jpg");

        try (InputStream in = new BufferedInputStream(Files.newInputStream(src));
             OutputStream out = new BufferedOutputStream(Files.newOutputStream(enc))) {
            AesGcmStreamDemo.encryptStream(key, in, out, aad);
        }

        try (InputStream in = new BufferedInputStream(Files.newInputStream(enc));
             OutputStream out = new BufferedOutputStream(Files.newOutputStream(dec))) {
            AesGcmStreamDemo.decryptStream(key, in, out, aad);
        }

        System.out.printf("원본 크기: %d, 암호문 크기: %d (+12 IV, +16 태그)%n",
                Files.size(src), Files.size(enc));
        System.out.println("일치 여부: " + (Files.mismatch(src, dec) == -1));
    }
}
