import java.io.*;
import java.util.*;
import java.util.zip.*;
import org.jf.dexlib2.*;
import org.jf.dexlib2.dexbacked.*;
import org.jf.dexlib2.iface.*;
import org.jf.dexlib2.iface.instruction.*;
import org.jf.dexlib2.iface.reference.*;
public class FindPoll {
 public static void main(String[] args)throws Exception{
  try(ZipFile z=new ZipFile(args[0])){
   for(ZipEntry e:Collections.list(z.entries())){
    if(!e.getName().matches("classes[0-9]*\\.dex"))continue;
    byte[] b=z.getInputStream(e).readAllBytes();
    if(!new String(b,java.nio.charset.StandardCharsets.ISO_8859_1).contains("MoaPeerControl"))continue;
    DexBackedDexFile d=new DexBackedDexFile(Opcodes.forApi(29),b);
    for(ClassDef c:d.getClasses())for(Method m:c.getMethods()){
     if(m.getImplementation()==null)continue;
     boolean take=false,eval=false;
     for(Instruction i:m.getImplementation().getInstructions())if(i instanceof ReferenceInstruction){
      Reference r=((ReferenceInstruction)i).getReference();
      if(r instanceof StringReference){String s=((StringReference)r).getString();if(s.contains("MoaPeerControl")&&s.contains(".take("))take=true;}
      if(r instanceof MethodReference){MethodReference q=(MethodReference)r;if(q.getDefiningClass().equals("Landroid/webkit/WebView;")&&q.getName().equals("evaluateJavascript"))eval=true;}
     }
     if(take&&eval)System.out.println(e.getName()+"\t"+c.getType()+"\t"+m.getName());
    }
   }
  }
 }
}
