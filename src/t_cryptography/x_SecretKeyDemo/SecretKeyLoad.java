package t_cryptography.x_SecretKeyDemo;

import javax.crypto.KeyGenerator;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.GeneralSecurityException;
import java.util.HexFormat;

public class SecretKeyLoad {
    static void main(String[] args) throws GeneralSecurityException {
        KeyGenerator aesKeyGen = KeyGenerator.getInstance("AES");
        aesKeyGen.init(128);
        SecretKey aesKey = aesKeyGen.generateKey();
        byte[] aesRaw = aesKey.getEncoded();

        KeyGenerator macKeyGen = KeyGenerator.getInstance("HmacSHA256");
        SecretKey macKey = macKeyGen.generateKey();
        byte[] macRaw = macKey.getEncoded();

        System.out.println("생성된 AES-128 키: " + HexFormat.of().formatHex(aesRaw));
        System.out.println("생성된 HMACwithSHA256 키:" + HexFormat.of().formatHex(macRaw));

        // 복원
        SecretKey recoverAesKey = new SecretKeySpec(aesRaw, "AES");
        SecretKey recoverMacKey = new SecretKeySpec(macRaw, "HmacSHA256");

        System.out.println();
        System.out.println("복원된 AES-128 키: " + HexFormat.of().formatHex(recoverAesKey.getEncoded()));
        System.out.println("복원된 HMACwithSHA256 키:" + HexFormat.of().formatHex(recoverMacKey.getEncoded()));
    }
}
