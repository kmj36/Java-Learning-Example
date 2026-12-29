package t_cryptography.z_KeyAgreement;

import javax.crypto.Cipher;
import javax.crypto.KDF;
import javax.crypto.KeyAgreement;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.HKDFParameterSpec;
import java.awt.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Arrays;
import java.util.HexFormat;

public class KeyAgreementDemo {
    static void main(String[] args) throws GeneralSecurityException {
        KeyPairGenerator g = KeyPairGenerator.getInstance("X25519");
        KeyAgreement ka = KeyAgreement.getInstance("X25519");

        KeyPair alice = g.generateKeyPair();
        KeyPair bob = g.generateKeyPair();

        // 서로 같은 공유값 생성
        byte[] aliceShared = agree(alice.getPrivate(), bob.getPublic());
        byte[] bobShared = agree(bob.getPrivate(), alice.getPublic());

        // 서로 공유값을 전달하지 않고도 같은 AES-256 키 생성
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        byte[] info = "AliceBobKey".getBytes(StandardCharsets.UTF_8);
        SecretKey aliceKey = deriveAesKey(aliceShared, salt, info);
        SecretKey bobKey = deriveAesKey(bobShared, salt, info);

        // 암호화, 복호화 통신
        byte[] iv = new byte[12];
        SecureRandom.getInstanceStrong().nextBytes(iv);

        Cipher enc = Cipher.getInstance("AES/GCM/NoPadding");
        enc.init(Cipher.ENCRYPT_MODE, aliceKey, new GCMParameterSpec(128, iv));
        byte[] ct = enc.doFinal("hello bob".getBytes(StandardCharsets.UTF_8));

        Cipher dec = Cipher.getInstance("AES/GCM/NoPadding");
        dec.init(Cipher.DECRYPT_MODE, bobKey, new GCMParameterSpec(128, iv));
        String pt = new String(dec.doFinal(ct), StandardCharsets.UTF_8);

        System.out.println("Alice Shared : " + HexFormat.of().formatHex(aliceShared));
        System.out.println("Bob Shared : " + HexFormat.of().formatHex(bobShared));
        System.out.println("Alice AES-256 Key : " + HexFormat.of().formatHex(aliceKey.getEncoded()));
        System.out.println("Bob AES-256 Key : " + HexFormat.of().formatHex(bobKey.getEncoded()));
        System.out.println("same secret? " + Arrays.equals(aliceShared, bobShared));

        System.out.println();
        System.out.println("ciphertext : " + HexFormat.of().formatHex(ct));
        System.out.println("decrypted  : " + pt);
    }

    // 공유값 생성
    static byte[] agree(PrivateKey mine, PublicKey theirs) throws GeneralSecurityException {
        KeyAgreement ka = KeyAgreement.getInstance("X25519");
        ka.init(mine);
        ka.doPhase(theirs, true);
        return ka.generateSecret();
    }

    // HKDF 유도
    static SecretKey deriveAesKey(byte[] ikm, byte[] salt, byte[] info) throws GeneralSecurityException {
        KDF hkdf = KDF.getInstance("HKDF-SHA256");
        var spec = HKDFParameterSpec.ofExtract()
                .addIKM(ikm)
                .addSalt(salt)
                .thenExpand(info, 32);   // 32바이트 = AES-256
        return hkdf.deriveKey("AES", spec);
    }
}
