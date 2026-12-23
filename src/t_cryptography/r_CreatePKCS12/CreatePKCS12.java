package t_cryptography.r_CreatePKCS12;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.util.HexFormat;

public class CreatePKCS12 {
    static void main(String[] args) throws GeneralSecurityException, IOException {
        SecretKey key = KeyGenerator.getInstance("AES").generateKey();
        char[] pw = "12345678".toCharArray();

        System.out.println("생성한 비밀키: " + HexFormat.of().formatHex(key.getEncoded()));

        KeyStore p12 = KeyStore.getInstance("PKCS12");
        p12.load(null, null);
        p12.setEntry("key", new KeyStore.SecretKeyEntry(key), new KeyStore.PasswordProtection(pw));

        try(OutputStream os = new FileOutputStream("src/t_cryptography/r_CreatePKCS12/secrets.pfx")) {
            p12.store(os, pw);
        }

        SecretKey loaded = (SecretKey) KeyStore.getInstance(new File("src/t_cryptography/r_CreatePKCS12/secrets.pfx"), pw).getKey("key", pw);
        System.out.println("가져온 비밀키: " + HexFormat.of().formatHex(loaded.getEncoded()));
    }
}
