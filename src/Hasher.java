import java.security.MessageDigest;
public class Hasher {
    public static byte[] sha256(byte[] data) throws Exception{
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        return digest.digest(data);
    }
}
