import java.io.*;
import java.util.BitSet;

public class StateStore {

    public static void save(String fileId, BitSet bits) throws IOException {
        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream("storage/" + fileId + ".state"))) {
            oos.writeObject(bits);
        }
    }

    public static BitSet load(String fileId) throws Exception {
        File f = new File("storage/" + fileId + ".state");
        if (!f.exists()) return null;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            return (BitSet) ois.readObject();
        }
    }
}
