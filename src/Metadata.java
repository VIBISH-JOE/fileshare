import java.io.*;
import java.util.*;
public class Metadata implements Serializable{
    public String name;
    public long size;
    public int pieceSize;
    public String fileId;
    public List<byte[]> pieceHashes;   
}
