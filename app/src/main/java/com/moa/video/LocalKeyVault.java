package com.moa.video;
import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.AtomicFile;
import org.json.JSONObject;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

public final class LocalKeyVault{
 private static final String ALIAS="moa.video.vault.v1";
 private static final String STORE="AndroidKeyStore";
 private static AtomicFile file(Context c){return new AtomicFile(new File(c.getFilesDir(),"moa-key-vault-v1.bin"));}
 private static SecretKey key(boolean create)throws Exception{
  KeyStore ks=KeyStore.getInstance(STORE);ks.load(null);
  if(ks.containsAlias(ALIAS))return (SecretKey)ks.getKey(ALIAS,null);
  if(!create)throw new IOException("missing key");
  KeyGenerator generator=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,STORE);
  generator.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setRandomizedEncryptionRequired(true).setKeySize(256).build());
  return generator.generateKey();
 }
 private static JSONObject validate(String raw)throws Exception{
  JSONObject o=new JSONObject(raw);String yt=o.getString("youtube").trim(),gm=o.getString("gemini").trim(),model=o.getString("model").trim();
  if(!yt.matches("[A-Za-z0-9_-]{20,512}")||!gm.matches("[A-Za-z0-9_.-]{20,512}")||!model.matches("gemini-[A-Za-z0-9.-]+"))throw new IOException("invalid credentials");
  return new JSONObject().put("youtube",yt).put("gemini",gm).put("model",model).put("free",o.optBoolean("free"));
 }
 public static synchronized String read(Context c){
  try{
   if(!file(c).getBaseFile().exists())return "{}";
   byte[] data=file(c).readFully();if(data.length<29||data.length>8192)throw new IOException("invalid vault");
   Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.DECRYPT_MODE,key(false),new GCMParameterSpec(128,Arrays.copyOf(data,12)));
   return validate(new String(cipher.doFinal(Arrays.copyOfRange(data,12,data.length)),StandardCharsets.UTF_8)).toString();
  }catch(Exception e){return "{\"error\":\"vault read failed\"}";}
 }
 public static synchronized boolean save(Context c,String raw){
  try{
   JSONObject v=validate(raw);Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.ENCRYPT_MODE,key(true));byte[] iv=cipher.getIV();if(iv.length!=12)throw new IOException("iv");
   byte[] ct=cipher.doFinal(v.toString().getBytes(StandardCharsets.UTF_8));AtomicFile f=file(c);FileOutputStream o=f.startWrite();
   try{o.write(iv);o.write(ct);f.finishWrite(o);}catch(Exception e){f.failWrite(o);throw e;}
   return v.toString().equals(read(c));
  }catch(Exception e){return false;}
 }
 public static synchronized boolean delete(Context c){
  try{file(c).delete();KeyStore ks=KeyStore.getInstance(STORE);ks.load(null);ks.deleteEntry(ALIAS);return !file(c).getBaseFile().exists();}catch(Exception e){return false;}
 }
}