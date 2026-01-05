import java.io.*;
import java.util.*;
public class StateStore {
    public static void save(String fileId,BitSet state) throws IOException{
        try(ObjectOutputStream oos=new ObjectOutputStream(new FileOutputStream("storage/"+fileId+".state"))){
            oos.writeObject(state);
        }
    }
    public static BitSet load(String fileid) throws Exception{
        File f=new File("storage/"+fileid+".state");
        if(!f.exists()){
            return null;
        }
        try(ObjectInputStream ois=new ObjectInputStream(new FileInputStream(f))){
            return (BitSet)ois.readObject();
        }
    }
}
