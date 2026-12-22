package t_cryptography.m_RSASSAPSSDemo;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PSSParameterSpec;
import java.util.Base64;

public class RSASSAPSSDemo {
    static void main(String[] args) throws GeneralSecurityException {
        byte[] data = "Hello, World!".getBytes(StandardCharsets.UTF_8);

        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(2048);
        KeyPair kp = kpg.generateKeyPair();

        Signature pss = Signature.getInstance("RSASSA-PSS");
        PSSParameterSpec pssSpec = new PSSParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA256, 32, 1);

        pss.setParameter(pssSpec);
        pss.initSign(kp.getPrivate());
        pss.update(data);
        byte[] sig = pss.sign();

        Signature verifier = Signature.getInstance("RSASSA-PSS");
        verifier.setParameter(pssSpec);
        verifier.initVerify(kp.getPublic());
        verifier.update(data);
        boolean ok = verifier.verify(sig);

        System.out.println("알고리즘 : " + pss.getAlgorithm());

        System.out.println("원문 : " + new String(data, StandardCharsets.UTF_8));

        System.out.println("비밀키: " + Base64.getEncoder().encodeToString(kp.getPrivate().getEncoded()));
        System.out.println("공개키: " + Base64.getEncoder().encodeToString(kp.getPublic().getEncoded()));
        System.out.println("인증서 서명값: " + Base64.getEncoder().encodeToString(sig));

        System.out.println("검증 결과 : " + ok);
    }
}
