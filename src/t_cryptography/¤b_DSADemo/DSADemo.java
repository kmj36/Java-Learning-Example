package t_cryptography.¤b_DSADemo;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.util.HexFormat;

public class DSADemo {
    public static void main(String[] args) throws GeneralSecurityException {
        KeyPair kp = KeyPairGenerator.getInstance("ML-DSA").generateKeyPair();
        byte[] data = "Test Message".getBytes(StandardCharsets.UTF_8);

        // 메시지 서명
        Signature s = Signature.getInstance("ML-DSA");
        s.initSign(kp.getPrivate());
        s.update(data);
        byte[] sig = s.sign();

        // 메시지 검증
        s.initVerify(kp.getPublic());
        s.update(data);
        boolean ok = s.verify(sig);

        System.out.println("메시지 원본 : " + new String(data, StandardCharsets.UTF_8));
        System.out.printf("메시지 서명 : %.30s...%n", HexFormat.of().formatHex(sig));
        System.out.println("메시지 검증 결과 : " + ok);
    }
}
