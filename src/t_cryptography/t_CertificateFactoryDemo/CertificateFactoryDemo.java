package t_cryptography.t_CertificateFactoryDemo;

import java.io.*;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Collection;

public class CertificateFactoryDemo {
    public static void main(String[] args) throws CertificateException, IOException {
        String path = "src/t_cryptography/t_CertificateFactoryDemo/fullchain.pem";
        CertificateFactory cf = CertificateFactory.getInstance("X.509");

        try(InputStream in  = new BufferedInputStream(new FileInputStream(path))) {
            while (in.available() > 0) {
                X509Certificate c = (X509Certificate) cf.generateCertificate(in);
                System.out.println(c.getSubjectX500Principal());
            }
        }

        Collection<? extends Certificate> all = cf.generateCertificates(new FileInputStream(path));
        for (Certificate c : all) {
            System.out.println(c.getType());
        }
    }
}
