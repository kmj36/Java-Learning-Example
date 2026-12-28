package t_cryptography.y_PBKDF2Demo;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

public class PBKDF2Demo {
    static void main(String[] args) throws GeneralSecurityException {
        final int ITERATIONS = 600_000;

        char[] password = "ABC12345678!".toCharArray();

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, 256);
        byte[] PBEHash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();

        // 해싱 후 민감 메모리 정리
        spec.clearPassword();
        Arrays.fill(password, '\0');

        // 저장
        String PBESave = String.format("pbkdf2_sha256$%d$%s$%s", ITERATIONS,
                Base64.getEncoder().withoutPadding().encodeToString(salt),
                Base64.getEncoder().withoutPadding().encodeToString(PBEHash));

        System.out.println(PBESave);

        // 검증
        String[] parts = PBESave.split("\\$");

        char[] password2 = "ABC12345678!".toCharArray();

        int iterations = Integer.parseInt(parts[1]);
        byte[] getSalt = Base64.getDecoder().decode(parts[2]);
        byte[] expectedHash = Base64.getDecoder().decode(parts[3]);

        PBEKeySpec spec2 = new PBEKeySpec(password2, getSalt, iterations, 256);
        byte[] actualHash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec2).getEncoded();
        if(MessageDigest.isEqual(expectedHash, actualHash))
            System.out.println("비밀번호 일치.");
    }
}
