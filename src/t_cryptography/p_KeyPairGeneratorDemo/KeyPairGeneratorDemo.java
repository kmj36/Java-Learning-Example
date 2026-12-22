package t_cryptography.p_KeyPairGeneratorDemo;

import com.sun.nio.sctp.AbstractNotificationHandler;

import javax.crypto.interfaces.DHKey;
import java.security.*;
import java.security.interfaces.DSAKey;
import java.security.interfaces.ECKey;
import java.security.interfaces.RSAKey;
import java.security.spec.NamedParameterSpec;
import java.util.Base64;
import java.util.function.Function;

public class KeyPairGeneratorDemo {
    public static void main(String[] args) throws GeneralSecurityException {
        KeyPairGenerator rsa = KeyPairGenerator.getInstance("RSA");
        KeyPairGenerator rsaSsaPss = KeyPairGenerator.getInstance("RSASSA-PSS");
        KeyPairGenerator ec = KeyPairGenerator.getInstance("EC");
        KeyPairGenerator edDSA = KeyPairGenerator.getInstance("EdDSA");
        KeyPairGenerator xdh = KeyPairGenerator.getInstance("XDH");
        KeyPairGenerator dsa = KeyPairGenerator.getInstance("DSA");
        KeyPairGenerator DH = KeyPairGenerator.getInstance("DiffieHellman");
        KeyPairGenerator mlKEM = KeyPairGenerator.getInstance("ML-KEM");
        KeyPairGenerator mlDSA = KeyPairGenerator.getInstance("ML-DSA");

        KeyPair rsaPair = rsa.generateKeyPair();
        KeyPair rsaSsaPssPair = rsaSsaPss.generateKeyPair();
        KeyPair ecPair = ec.generateKeyPair();
        KeyPair edDSAPair = edDSA.generateKeyPair();
        KeyPair xdhPair = xdh.generateKeyPair();
        KeyPair dsaPair = dsa.generateKeyPair();
        KeyPair DHPair = DH.generateKeyPair();
        KeyPair mlKEMPair = mlKEM.generateKeyPair();
        KeyPair mlDSAPair = mlDSA.generateKeyPair();

        printKeyPair("RSA", rsaPair);
        printKeyPair("RSASSA-PSS", rsaSsaPssPair);
        printKeyPair("EC", ecPair);
        printKeyPair("EdDSA", edDSAPair);
        printKeyPair("XDH", xdhPair);
        printKeyPair("DSA", dsaPair);
        printKeyPair("DiffieHellman", DHPair);
        printKeyPair("ML-KEM", mlKEMPair);
        printKeyPair("ML-DSA", mlDSAPair);

        //KeyPairGenerator mlDSA87 = KeyPairGenerator.getInstance("ML-DSA-87");
        //KeyPair mlDSA87Pair = mlDSA87.generateKeyPair();

        //Function<byte[], String> encodeToString = Base64.getEncoder()::encodeToString;
        //System.out.println("ML-DSA-87 Public Key : " + encodeToString.apply(mlDSA87Pair.getPublic().getEncoded()));
        //System.out.println("ML-DSA-87 Private Key : " + encodeToString.apply(mlDSA87Pair.getPrivate().getEncoded()));
    }

    private static void printKeyPair(String name, KeyPair pair) {
        PublicKey pub = pair.getPublic();
        PrivateKey priv = pair.getPrivate();

        System.out.printf("[%s] algorithm=%s, params=%s%n",
                name, pub.getAlgorithm(), describeParams(pub));
        System.out.printf("  public : %s, %d bytes%n",
                pub.getFormat(), pub.getEncoded().length);
        System.out.printf("  private: %s, %d bytes%n",
                priv.getFormat(), priv.getEncoded().length);
    }

    private static String describeParams(PublicKey key) {
        return switch (key) {
            case RSAKey k -> k.getModulus().bitLength() + " bits";
            case ECKey k  -> k.getParams().getCurve().getField().getFieldSize() + " bits";
            case DSAKey k -> k.getParams().getP().bitLength() + " bits";
            case DHKey k  -> k.getParams().getP().bitLength() + " bits";
            default -> key.getParams() instanceof NamedParameterSpec spec
                    ? spec.getName()
                    : "unknown";
        };
    }
}
