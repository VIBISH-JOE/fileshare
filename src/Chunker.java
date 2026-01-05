import java.io.*;
import java.util.*;
public class Chunker {
    public static final int PIECE_SIZE = 1024*1024;
    public static List<byte[]> split(File file) throws IOException{
        List<byte[]> pieces = new ArrayList<>();
        try(FileInputStream fis= new FileInputStream(file)){
            byte[] buffer=new byte[PIECE_SIZE];
            int bytesRead;
            while((bytesRead=fis.read(buffer))!=-1){
                    pieces.add(Arrays.copyOf(buffer, bytesRead));
                
            }
        }
        return pieces;
    }
}
