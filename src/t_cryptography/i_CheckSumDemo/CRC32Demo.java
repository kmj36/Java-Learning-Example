package t_cryptography.i_CheckSumDemo;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.CRC32;
import java.util.zip.CheckedInputStream;
import java.util.zip.Checksum;

public class CRC32Demo {
    public static String crc32(String path) throws IOException {
        Checksum crc = new CRC32();
        byte[] buf = new byte[8192];
        try (InputStream in = Files.newInputStream(Path.of(path))) {
            int n;
            while((n = in.read(buf)) != -1) {
                crc.update(buf, 0, n);
            }
        }
        return String.format("%08x", crc.getValue());
    }

    public static String crc32_2(String path) throws IOException {
        Checksum crc = new CRC32();

        try(CheckedInputStream in = new CheckedInputStream(Files.newInputStream(Path.of(path)), new CRC32())) {
            in.transferTo(OutputStream.nullOutputStream());
            long value = in.getChecksum().getValue();
            return String.format("%08x", value);
        }
    }

    static void main(String[] args) throws IOException {
        String crc32 = "600b3796";
        String hash = crc32("photo.jpg");
        System.out.println(hash);
        System.out.printf("photo.jpg CRC32 Equal? : %s%n", crc32.equals(hash));

        String hash2 = crc32_2("README.md");
        System.out.println("README.md : " + hash2);
    }
}
