package t_cryptography.¤c_PEMPreviewDemo;

import java.io.*;
import java.security.*;
import java.util.Base64;

public class PEMPreviewDemo {
    static void main(String[] args) throws GeneralSecurityException, IOException {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(1024);
        KeyPair kp = kpg.generateKeyPair();

        String path = "src/t_cryptography/¤c_PEMPreviewDemo";

        // Pem 파일 저장
        try( Writer w = new FileWriter(path + "/cert.pem") ) {
            w.write(PEMEncoder.of().encodeToString(kp.getPublic()));
            System.out.println("공개키 PEM 저장됨: cert.pem");
        }
        try( Writer w = new FileWriter(path + "/key.pem") ) {
            w.write(PEMEncoder.of().encodeToString(kp.getPrivate()));
            System.out.println("비밀키 PEM 저장됨: key.pem");
        }

        // Pem 파일 로드
        try (Reader r = new FileReader(path + "/cert.pem")) {
            PublicKey cert = PEMDecoder.of().decode(r.readAllAsString(), PublicKey.class);
            System.out.println("공개키 PEM 로드 : " + Base64.getEncoder().withoutPadding().encodeToString(cert.getEncoded()));
        }
        try (Reader r = new FileReader(path + "/key.pem")) {
            PrivateKey key = PEMDecoder.of().decode(r.readAllAsString(), PrivateKey.class);
            System.out.println("비밀키 PEM 로드 : " + Base64.getEncoder().withoutPadding().encodeToString(key.getEncoded()));
        }
    }
}
