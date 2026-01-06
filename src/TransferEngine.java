import java.io.*;
import java.net.*;
import java.util.*;

public class TransferEngine {

    static volatile int progress = 0;
    static volatile String state = "idle";

    // ---------- SENDER ----------
    public static void send(File file, String host) throws Exception {
        state = "sending";
        Metadata meta = Metadata.fromFile(file);
        List<byte[]> pieces = Chunker.split(file);

        Socket socket = new Socket(host, 9000);
        DataOutputStream out = new DataOutputStream(socket.getOutputStream());
        DataInputStream in = new DataInputStream(socket.getInputStream());

        ObjectOutputStream oos = new ObjectOutputStream(out);
        oos.writeObject(meta);
        oos.flush();

        ObjectInputStream ois = new ObjectInputStream(in);
        BitSet received = (BitSet) ois.readObject();

        int total = pieces.size();
        int done = received.cardinality();

        for (int i = 0; i < total; i++) {
            if (received.get(i)) continue;

            byte[] data = pieces.get(i);

            out.writeInt(i);
            out.writeInt(data.length);
            out.write(data);
            out.flush();

            boolean ok = in.readBoolean();
            if (ok) {
                done++;
                progress = (done * 100) / total;
            }
        }

        socket.close();
        state = "done";
    }

    // ---------- RECEIVER ----------
    public static void receive() throws Exception {
        ServerSocket server = new ServerSocket(9000);
        state = "waiting";

        while (true) {
            Socket socket = server.accept();
            state = "receiving";

            DataInputStream in = new DataInputStream(socket.getInputStream());
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());

            ObjectInputStream ois = new ObjectInputStream(in);
            Metadata meta = (Metadata) ois.readObject();

            BitSet received = StateStore.load(meta.fileId);
            if (received == null)
                received = new BitSet(meta.pieceHashes.size());

            ObjectOutputStream oos = new ObjectOutputStream(out);
            oos.writeObject(received);
            oos.flush();

            RandomAccessFile raf =
                    new RandomAccessFile("received/" + meta.name, "rw");

            while (true) {
                int index;
                try {
                    index = in.readInt();
                } catch (EOFException e) {
                    break;
                }

                int len = in.readInt();
                byte[] data = in.readNBytes(len);

                byte[] hash = Hasher.sha256(data);
                if (Arrays.equals(hash, meta.pieceHashes.get(index))) {
                    raf.seek((long) index * meta.pieceSize);
                    raf.write(data);
                    received.set(index);
                    StateStore.save(meta.fileId, received);
                    out.writeBoolean(true);
                } else {
                    out.writeBoolean(false);
                }
                out.flush();
            }

            raf.close();
            socket.close();
            state = "waiting";
        }
    }

    public static String statusJson() {
        return "{ \"state\": \"" + state + "\", \"progress\": " + progress + " }";
    }
}
