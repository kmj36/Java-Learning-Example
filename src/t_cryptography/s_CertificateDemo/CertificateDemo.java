package t_cryptography.s_CertificateDemo;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;

public class CertificateDemo {
    public static void main(String[] args) throws GeneralSecurityException, IOException {
        CertificateFactory cf = CertificateFactory.getInstance("X.509");
        X509Certificate root, issuer, server;

        try (InputStream in = new FileInputStream("src/t_cryptography/s_CertificateDemo/root.pem")) {
            root = (X509Certificate) cf.generateCertificate(in);
        }

        try (InputStream in = new FileInputStream("src/t_cryptography/s_CertificateDemo/ca.pem")) {
            issuer = (X509Certificate) cf.generateCertificate(in);
        }

        try (InputStream in = new FileInputStream("src/t_cryptography/s_CertificateDemo/server.pem")) {
            server = (X509Certificate) cf.generateCertificate(in);
        }

        server.checkValidity();
        issuer.checkValidity();
        root.checkValidity();

        server.verify(issuer.getPublicKey());   // 발급CA가 서명했는지 확인
        issuer.verify(root.getPublicKey());     // 루트CA가 서명했는지 확인

        System.out.println("[root]");
        System.out.println("subject          = " + root.getSubjectX500Principal().getName());
        System.out.println("issuer           = " + root.getIssuerX500Principal().getName());
        System.out.println("sigAlg           = " + root.getSigAlgName());
        System.out.println("SAN              = " + root.getSubjectAlternativeNames());
        System.out.println("basicConstraints = " + root.getBasicConstraints());

        System.out.println("[issuer]");
        System.out.println("subject          = " + issuer.getSubjectX500Principal().getName());
        System.out.println("issuer           = " + issuer.getIssuerX500Principal().getName());
        System.out.println("sigAlg           = " + issuer.getSigAlgName());
        System.out.println("SAN              = " + issuer.getSubjectAlternativeNames());
        System.out.println("basicConstraints = " + issuer.getBasicConstraints());

        System.out.println("[server]");
        System.out.println("subject          = " + server.getSubjectX500Principal().getName());
        System.out.println("issuer           = " + server.getIssuerX500Principal().getName());
        System.out.println("sigAlg           = " + server.getSigAlgName());
        System.out.println("SAN              = " + server.getSubjectAlternativeNames());
        System.out.println("basicConstraints = " + server.getBasicConstraints());
    }
}
