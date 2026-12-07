import fr.acth2.a2util.A2Utils;
import fr.acth2.a2util.encryptions.Encryption;
import fr.acth2.a2util.encryptions.KeyGenerator;
import fr.acth2.a2util.logging.Logger;

public class EncryptionTest {
    public static void main(String[] args) throws Exception {
        A2Utils.setup("test-encryption", args);
        KeyGenerator keyGenerator = new KeyGenerator();

        String plain_text = "Hello, im plain text!";

        String encrypted_text = Encryption.encrypt(plain_text, keyGenerator.getPublicKey());
        String decrypted_text = Encryption.decrypt(encrypted_text, keyGenerator.getPrivateKey());

        Logger.log("Original text: " + plain_text);
        Logger.log("Encrypted text: " + encrypted_text);
        Logger.log("Decrypted text: " + decrypted_text);
    }
}
