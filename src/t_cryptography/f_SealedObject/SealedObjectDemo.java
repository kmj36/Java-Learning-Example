package t_cryptography.f_SealedObject;

import javax.crypto.Cipher;
import javax.crypto.SealedObject;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;

class Data implements Serializable {
    int data;
    String name;

    public Data(int data, String name) {
        this.data = data;
        this.name = name;
    }
}

public class SealedObjectDemo {
    public static final int IV_LEN = 12;
    public static final int TAG_BITS = 128;
    public static final SecureRandom RNG = new SecureRandom();

    public static void encryptObjectToFile(SecretKey key, byte[] aad, Serializable obj, String pathName) throws GeneralSecurityException, IOException {
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        byte[] iv = new byte[IV_LEN];
        RNG.nextBytes(iv);

        c.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
        c.updateAAD(aad);

        SealedObject so = new SealedObject(obj, c);

        File file = new File(pathName);
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(iv);
            oos.writeObject(so);
        }
    }

    public static Object decryptObjectToFile(SecretKey key, byte[] aad, String pathName) throws GeneralSecurityException, IOException {
        try(ObjectInputStream ois = new ObjectInputStream(new FileInputStream(pathName))) {
            byte[] iv = (byte[]) ois.readObject();
            SealedObject so = (SealedObject) ois.readObject();

            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
            c.updateAAD(aad);
            return so.getObject(c);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }


    static void main(String[] args) throws GeneralSecurityException, IOException, InterruptedException {
        Data SealData = new Data(4, "test");
        String path = "src/t_cryptography/f_SealedObject/sealed_data.dat";

        byte[] aad = "test".getBytes(StandardCharsets.UTF_8);
        SecretKey key = new SecretKeySpec("aefae792f55c60717b8f7d43c63b3c46".getBytes(), "AES");

        encryptObjectToFile(key, aad, SealData, path);
        Data decryptedData = (Data) decryptObjectToFile(key, aad, path);

        System.out.println(decryptedData.data);
        System.out.println(decryptedData.name);
    }
}
