package t_cryptography.u_CertPathDemo;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.security.cert.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class CertPathDemo {
    public static void main(String[] args) throws GeneralSecurityException, IOException {
        String rootPath = "src/t_cryptography/u_CertPathDemo/root.pem";
        String chainPath = "src/t_cryptography/u_CertPathDemo/fullchain.pem";

        CertificateFactory cf = CertificateFactory.getInstance("X.509");
        X509Certificate root;

        try (InputStream in = new FileInputStream(rootPath)) {
            root = (X509Certificate) cf.generateCertificate(in);
        }

        try (InputStream in2 = new FileInputStream(chainPath)) {
            List<Certificate> certs = new ArrayList<>(cf.generateCertificates(in2));
            certs.remove(root);
            CertPath path = cf.generateCertPath(certs);

            PKIXParameters params = new PKIXParameters(Set.of(new TrustAnchor(root, null)));
            params.setRevocationEnabled(false); // 운영에서는 CRL/OCSP 설정

            PKIXCertPathValidatorResult r = (PKIXCertPathValidatorResult) CertPathValidator.getInstance("PKIX").validate(path, params);
            System.out.println("검증 성공: " + r.getTrustAnchor().getTrustedCert().getSubjectX500Principal());
        }
    }
}
