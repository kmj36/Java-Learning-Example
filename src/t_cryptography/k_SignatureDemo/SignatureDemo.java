package t_cryptography.k_SignatureDemo;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.util.Base64;

public class SignatureDemo {
    static void main(String[] args) throws GeneralSecurityException {
        KeyPair kp = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
        byte[] data = "Hello, World!".getBytes(StandardCharsets.UTF_8);

        Signature signer = Signature.getInstance("Ed25519");

        signer.initSign(kp.getPrivate());
        signer.update(data);
        byte[] sig = signer.sign(); // 64 바이트 서명

        Signature verifier = Signature.getInstance("Ed25519");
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
