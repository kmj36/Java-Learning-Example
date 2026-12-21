package t_cryptography.h_FileHashing;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class SHA256FileHashingDemo {
    public static byte[] fileToSHA256(String path) throws NoSuchAlgorithmException, IOException {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] buf = new byte[8192];
        try (FileInputStream fis = new FileInputStream(path)) {
            int n;
            while ((n = fis.read(buf)) != -1) md.update(buf, 0, n);
        }

        return md.digest();
    }

    public static byte[] fileToSHA256_2(String path) throws NoSuchAlgorithmException, IOException {
        MessageDigest md = MessageDigest.getInstance("SHA-256");

        try (InputStream in = new DigestInputStream(Files.newInputStream(Path.of(path)), md)) {
            in.transferTo(OutputStream.nullOutputStream());
        }

        return md.digest();
    }

    static void main(String[] args) throws NoSuchAlgorithmException, IOException {
        byte[] hashing = fileToSHA256("photo.jpg");

        System.out.println("photo.jpg : " + HexFormat.of().formatHex(hashing));
        byte[] original = HexFormat.of().parseHex("14ac02cace3a66a32767dd221599ba059b59e9e813f26494b1e33ca3df15e1ea");

        System.out.printf("photo.jpg Checksum : %s%n", MessageDigest.isEqual(hashing, original));

        byte[] hashing2 = fileToSHA256_2("README.md");
        System.out.println("README.md : " + HexFormat.of().formatHex(hashing2));
    }
}
