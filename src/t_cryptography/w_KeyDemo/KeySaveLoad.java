package t_cryptography.w_KeyDemo;

import javax.security.auth.DestroyFailedException;
import java.io.*;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class KeySaveLoad {
    public static void main(String[] args) throws GeneralSecurityException, IOException, DestroyFailedException {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(4096);

        KeyPair rsaKey = keyGen.generateKeyPair();

        // 저장
        String savePath = "src/t_cryptography/w_KeyDemo";
        try (Writer w = new FileWriter(savePath + "/cert.pem")) {
            w.write("-----BEGIN PUBLIC KEY-----\n"
                    + Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(rsaKey.getPublic().getEncoded())
                    + "\n-----END PUBLIC KEY-----\n");
            System.out.println("공개키 저장 완료: cert.epm");
        }
        try (Writer w = new FileWriter(savePath + "/key.pem")) {
            w.write("-----BEGIN PRIVATE KEY-----\n"
                    + Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(rsaKey.getPrivate().getEncoded())
                    + "\n-----END PRIVATE KEY-----\n");
            System.out.println("비밀키 저장 완료: key.epm");
        }

        // 복원
        KeyFactory kf = KeyFactory.getInstance("RSA");
        try (Reader r = new FileReader(savePath + "/cert.pem")) {
            String b64 = r.readAllAsString()
                    .replaceAll("-----(BEGIN|END) [A-Z ]+-----", "")
                    .replaceAll("\\s", "");
            byte[] key = Base64.getDecoder().decode(b64);

            PublicKey pub = kf.generatePublic(new X509EncodedKeySpec(key));
            System.out.println("복원된 공개키 : " + Base64.getEncoder().encodeToString(pub.getEncoded()));
        }
        try (Reader r = new FileReader(savePath + "/key.pem")) {
            String b64 = r.readAllAsString()
                    .replaceAll("-----(BEGIN|END) [A-Z ]+-----", "")
                    .replaceAll("\\s", "");
            byte[] key = Base64.getDecoder().decode(b64);

            PrivateKey priv = kf.generatePrivate(new PKCS8EncodedKeySpec(key));
            System.out.println("복원된 비밀키 : " + Base64.getEncoder().encodeToString(priv.getEncoded()));
        }
    }
}
