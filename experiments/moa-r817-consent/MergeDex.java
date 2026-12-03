import java.io.*;
import java.util.*;
import org.jf.dexlib2.*;
import org.jf.dexlib2.dexbacked.*;
import org.jf.dexlib2.iface.*;
import org.jf.dexlib2.writer.pool.*;
public class MergeDex {
 public static void main(String[] args)throws Exception{
  DexBackedDexFile base=DexFileFactory.loadDexFile(new File(args[0]),Opcodes.forApi(29));
  DexBackedDexFile changed=DexFileFactory.loadDexFile(new File(args[1]),Opcodes.forApi(29));
  Map<String,ClassDef> m=new TreeMap<>();
  for(ClassDef c:base.getClasses())m.put(c.getType(),c);
  for(ClassDef c:changed.getClasses())m.put(c.getType(),c);
  DexPool pool=new DexPool(base.getOpcodes());for(ClassDef c:m.values())pool.internClass(c);
  pool.writeTo(new org.jf.dexlib2.writer.io.FileDataStore(new File(args[2])));
  System.out.println("DEX_CLASSES "+base.getClasses().size()+" -> "+m.size());
 }
}
