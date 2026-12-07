package fr.acth2.a2util.encryptions;

import fr.acth2.a2util.A2Utils;
import fr.acth2.a2util.logging.Logger;

import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public class KeyGenerator {
    private PublicKey publicKey;
    private PrivateKey privateKey;

    public KeyGenerator(int size) {
        String publicKey = A2Utils.getMemoryManager().getStr("publicKey");
        String privateKey = A2Utils.getMemoryManager().getStr("privateKey");

        if (publicKey.isEmpty() || privateKey.isEmpty()) {
            generate(size);
        } else {
            load(publicKey, privateKey);
        }
    }

    public KeyGenerator() {
        this(2048);
    }

    private void generate(int size) {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(size);
            KeyPair pair = generator.generateKeyPair();
            Logger.debugLog("Generated new private and public 2048 bits sized RSA keys");

            populate(pair.getPublic(), pair.getPrivate());
            save();
        } catch (NoSuchAlgorithmException ignored) {}
    }

    private void populate(PublicKey publicKey, PrivateKey privateKey) {
        this.publicKey = publicKey;
        this.privateKey = privateKey;
    }

    private void save() {
        String publicKeyStr = Base64.getEncoder()
                .encodeToString(publicKey.getEncoded());

        String privateKeyStr = Base64.getEncoder()
                .encodeToString(privateKey.getEncoded());

        A2Utils.getMemoryManager().setStr("publicKey", publicKeyStr, true);
        A2Utils.getMemoryManager().setStr("privateKey", privateKeyStr, true);
    }

    private void load(String publicKeyStr, String privateKeyStr) {
        try {
            KeyFactory factory = KeyFactory.getInstance("RSA");

            byte[] publicBytes = Base64.getDecoder().decode(publicKeyStr);
            byte[] privateBytes = Base64.getDecoder().decode(privateKeyStr);

            PublicKey publicKey = factory.generatePublic(
                    new X509EncodedKeySpec(publicBytes)
            );

            PrivateKey privateKey = factory.generatePrivate(
                    new PKCS8EncodedKeySpec(privateBytes)
            );

            populate(publicKey, privateKey);

            Logger.debugLog("Loaded existing RSA keys");
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            Logger.debugLog("Failed to load RSA keys: " + e.getMessage());
        }
    }

    public PublicKey getPublicKey() {
        return publicKey;
    }

    public PrivateKey getPrivateKey() {
        return privateKey;
    }

    public String toString() {
        return "KeyGenerator[b64publicKey=" + Base64.getEncoder().encodeToString(publicKey.getEncoded()) + ", b64privateKey" + Base64.getEncoder().encodeToString(privateKey.getEncoded()) + "]";
    }
}
