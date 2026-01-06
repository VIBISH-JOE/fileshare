import java.io.*;
import java.security.MessageDigest;
import java.util.*;

public class Metadata implements Serializable {
    public String fileId;
    public String name;
    public long size;
    public int pieceSize;
    public List<byte[]> pieceHashes;

    public static Metadata fromFile(File file) throws Exception {
        Metadata m = new Metadata();
        m.name = file.getName();
        m.size = file.length();
        m.pieceSize = Chunker.PIECE_SIZE;
        m.pieceHashes = new ArrayList<>();

        MessageDigest fileHash = MessageDigest.getInstance("SHA-256");

        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buffer = new byte[Chunker.PIECE_SIZE];
            int read;
            while ((read = fis.read(buffer)) != -1) {
                byte[] piece = Arrays.copyOf(buffer, read);
                fileHash.update(piece);
                m.pieceHashes.add(Hasher.sha256(piece));
            }
        }
        m.fileId = bytesToHex(fileHash.digest());
        return m;
    }

    private static String bytesToHex(byte[] b) {
        StringBuilder sb = new StringBuilder();
        for (byte x : b) sb.append(String.format("%02x", x));
        return sb.toString();
    }
}
