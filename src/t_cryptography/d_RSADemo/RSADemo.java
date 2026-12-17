package t_cryptography.d_RSADemo;

import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.MGF1ParameterSpec;
import java.util.Base64;

public class RSADemo {
    private static final OAEPParameterSpec oaep = new OAEPParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT);
    private static final String algorithm = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";

    static byte[] RSAOAEPEncrypt(String plainText, PublicKey publicKey) throws GeneralSecurityException {
        Cipher rsa = Cipher.getInstance(algorithm);

        rsa.init(Cipher.ENCRYPT_MODE, publicKey, oaep);
        rsa.update(plainText.getBytes(StandardCharsets.UTF_8));

        return rsa.doFinal();
    }

    static byte[] RSAOAEPDecrypt(String base64EncryptedText, PrivateKey privateKey) throws GeneralSecurityException {
        Cipher rsa = Cipher.getInstance(algorithm);

        byte[] encrypted = Base64.getDecoder().decode(base64EncryptedText);

        rsa.init(Cipher.DECRYPT_MODE, privateKey, oaep);
        rsa.update(encrypted);

        return rsa.doFinal();
    }

    static void main(String[] args) throws GeneralSecurityException {
        String text = "안녕하세요, 반갑습니다.";
        int keySize = 2048;

        Base64.Encoder base64Encoder = Base64.getEncoder();
        Base64.Decoder base64Decoder = Base64.getDecoder();

        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(keySize);
        KeyPair kp = kpg.generateKeyPair();

        PublicKey publicKey = kp.getPublic();
        PrivateKey privateKey = kp.getPrivate();

        byte[] encrypted = RSAOAEPEncrypt(text, publicKey);
        byte[] decrypted = RSAOAEPDecrypt(base64Encoder.encodeToString(encrypted), privateKey);

        System.out.println("원문: " + text);
        System.out.println("암호화: " + base64Encoder.encodeToString(encrypted));
        System.out.println("복호화: " + new String(decrypted, StandardCharsets.UTF_8));

        //System.out.printf("%n[암호화 정보]%n공개키:%s%n비밀키:%s%n키 사이즈:%d%nOAEP:%s%n", base64Encoder.encodeToString(publicKey.getEncoded()), base64Encoder.encodeToString(privateKey.getEncoded()), keySize, oaep.getMGFParameters());
    }
}
