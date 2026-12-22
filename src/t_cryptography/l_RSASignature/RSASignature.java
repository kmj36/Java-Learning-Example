package t_cryptography.l_RSASignature;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Base64;

public class RSASignature {
    public static void main(String[] args) throws GeneralSecurityException {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(2048, new SecureRandom());
        KeyPair kp = kpg.generateKeyPair();

        byte[] data = "Hello, World!".getBytes(StandardCharsets.UTF_8);
        Signature signer = Signature.getInstance("SHA256withRSA");

        signer.initSign(kp.getPrivate(), new SecureRandom());
        signer.update(data);
        byte[] sig = signer.sign();

        Signature verifier = Signature.getInstance("SHA256withRSA");
        verifier.initVerify(kp.getPublic());
        verifier.update(data);
        boolean ok = verifier.verify(sig);

        System.out.println("알고리즘 : " + signer.getAlgorithm());

        System.out.println("원문 : " + new String(data, StandardCharsets.UTF_8));

        System.out.println("비밀키: " + Base64.getEncoder().encodeToString(kp.getPrivate().getEncoded()));
        System.out.println("공개키: " + Base64.getEncoder().encodeToString(kp.getPublic().getEncoded()));
        System.out.println("인증서 서명값: " + Base64.getEncoder().encodeToString(sig));

        System.out.println("검증 결과 : " + ok);
    }
}
