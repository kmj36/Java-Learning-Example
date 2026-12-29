package t_cryptography.¤a_KEMDemo;

import javax.crypto.KEM;
import javax.crypto.SecretKey;
import java.security.*;
import java.util.HexFormat;

public class KEMDemo {
    public static void main(String[] args) throws GeneralSecurityException {
        // 수신자 키 쌍
        KeyPair kp = KeyPairGenerator.getInstance("ML-KEM-768").generateKeyPair();

        // 송신자가 수신자 공개키로 캡슐화 (수신자가 우선 송신자에게 공개키 전달)
        KEM kem = KEM.getInstance("ML-KEM");
        KEM.Encapsulated enc = kem.newEncapsulator(kp.getPublic()).encapsulate();

        // 송신자 키
        SecretKey senderKey = enc.key();
        byte[] message = enc.encapsulation();

        // 수신자가 개인키로 복원
        SecretKey receiverKey = kem.newDecapsulator(kp.getPrivate()).decapsulate(message);

        System.out.println("송신자 키: " + HexFormat.of().formatHex(senderKey.getEncoded()));
        System.out.println("수신자 키: " + HexFormat.of().formatHex(receiverKey.getEncoded()));
        System.out.println("키 동일 여부: " + MessageDigest.isEqual(senderKey.getEncoded(), receiverKey.getEncoded()));
    }
}
