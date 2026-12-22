package t_cryptography.i_CheckSumDemo;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.CRC32;
import java.util.zip.CRC32C;
import java.util.zip.CheckedInputStream;
import java.util.zip.Checksum;

class CRC32Demo {
    private static final int BufferLength = 8192;

    public static String crc32(String path) throws IOException {
        Checksum crc = new CRC32();
        byte[] buf = new byte[BufferLength];
        try (InputStream in = Files.newInputStream(Path.of(path))) {
            int n;
            while((n = in.read(buf)) != -1) {
                crc.update(buf, 0, n);
            }
        }
        return String.format("%08x", crc.getValue());
    }

    public static String crc32Stream(String path) throws IOException {
        Checksum crc = new CRC32();

        try(CheckedInputStream in = new CheckedInputStream(Files.newInputStream(Path.of(path)), new CRC32())) {
            in.transferTo(OutputStream.nullOutputStream());
            long value = in.getChecksum().getValue();
            return String.format("%08x", value);
        }
    }
}

class CRC32cDemo {
    private static final int BufferLength = 8192;

    public static String crc32c(String path) throws IOException {
        Checksum crc32c = new CRC32C();

        byte[] buf = new byte[BufferLength];
        try (InputStream in = Files.newInputStream(Path.of(path))) {
            int n;
            while( (n = in.read(buf) ) != -1) {
                crc32c.update(buf, 0, n);
            }
        }
        return String.format("%08x", crc32c.getValue());
    }
}

public class CheckSumDemo {
    static void main(String[] args) throws IOException {
        String crc32 = "600b3796";
        String hash = CRC32Demo.crc32("photo.jpg");
        System.out.println("photo.jpg CRC32 : " + hash);
        System.out.printf("photo.jpg CRC32 Equal? : %s%n", crc32.equals(hash));

        String hash2 = CRC32Demo.crc32Stream("README.md");
        System.out.println("README.md : " + hash2);

        String hash3 = CRC32cDemo.crc32c("photo.jpg");
        System.out.println("photo.jpg CRC32C : " + hash3);
    }
}
