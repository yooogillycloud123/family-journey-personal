package com.juhyeon.familyjournea.myvoice;

import java.io.*;
import java.nio.charset.StandardCharsets;

/** Dependency-free host adapter for existing 16 kHz mono PCM capture.
 * No cloud or API. Explicit trusted multilingual model file required.
 * Runs on a worker thread; max 5 minutes per input. */
public final class MoaWhisperNative {
    private MoaWhisperNative(){}
    private static final int MAX_SAMPLES=16000*300;
    private static boolean loaded;
    private static synchronized void load(){
        if(!loaded){System.loadLibrary("moa_whisper");loaded=true;}
    }
    public static String transcribe(File model, File wav, int threads) throws IOException{
        if(!model.isFile()||model.length()<10000000L)throw new IOException("MODEL_MISSING");
        short[] pcm=readPcm(wav);
        load();
        byte[] data=infer(model.getCanonicalPath(),pcm,Math.max(1,Math.min(threads,4)));
        if(data==null)throw new IOException("WHISPER_FAILED");
        return new String(data,StandardCharsets.UTF_8);
    }
    /** Production path: verified local VAD is mandatory, no silent fallback. */
    public static String transcribeWithVad(File model,File vad,File wav,int threads)throws IOException{
        if(!model.isFile()||model.length()<10000000L)throw new IOException("MODEL_MISSING");
        if(!vad.isFile()||vad.length()!=885098L)throw new IOException("VAD_MODEL_MISSING");
        short[] pcm=readPcm(wav);load();
        byte[] data=inferVad(model.getCanonicalPath(),vad.getCanonicalPath(),pcm,Math.max(1,Math.min(threads,4)));
        if(data==null)throw new IOException("VAD_OR_WHISPER_FAILED");
        return new String(data,StandardCharsets.UTF_8);
    }
    /** Short local command probe. No file or cloud transfer; same existing JNI ABI. */
    public static String commandPcm(File model,File vad,short[] pcm)throws IOException{
        if(!model.isFile()||model.length()<10000000L||!vad.isFile()||vad.length()!=885098L)throw new IOException("COMMAND_MODEL_REQUIRED");
        if(pcm==null||pcm.length<4000||pcm.length>16000*8)throw new IOException("COMMAND_PCM_LENGTH");
        load();byte[] data=inferVad(model.getCanonicalPath(),vad.getCanonicalPath(),pcm,4);
        if(data==null)throw new IOException("COMMAND_INFERENCE_FAILED");
        return new String(data,StandardCharsets.UTF_8);
    }
    private static native byte[] inferVad(String model,String vad,short[] pcm,int threads);
    private static native byte[] infer(String model,short[] pcm,int threads);
    static int u16(RandomAccessFile f)throws IOException{return f.readUnsignedByte()|(f.readUnsignedByte()<<8);}
    static long u32(RandomAccessFile f)throws IOException{return Integer.toUnsignedLong(u16(f)|(u16(f)<<16));}
    static String tag(RandomAccessFile f)throws IOException{byte[] b=new byte[4];f.readFully(b);return new String(b,StandardCharsets.US_ASCII);}
    static short[] readPcm(File path)throws IOException{
        try(RandomAccessFile f=new RandomAccessFile(path,"r")){
            if(!tag(f).equals("RIFF"))throw new IOException("NOT_WAV");
            long length=u32(f)+8;
            if(length>f.length()||!tag(f).equals("WAVE"))throw new IOException("TRUNCATED_WAV");
            boolean fmt=false;long pos=-1,n=0;
            while(f.getFilePointer()+8<=length){
                String type=tag(f);long size=u32(f),start=f.getFilePointer(),end=start+size;
                if(end>length)throw new IOException("TRUNCATED_CHUNK");
                if(type.equals("fmt ")){
                    if(size<16||u16(f)!=1||u16(f)!=1||u32(f)!=16000||u32(f)!=32000||u16(f)!=2||u16(f)!=16)throw new IOException("PCM_16K_MONO_REQUIRED");
                    fmt=true;
                }else if(type.equals("data")){
                    if(pos!=-1)throw new IOException("DUPLICATE_DATA");pos=start;n=size;
                }
                f.seek(end+(size&1));
            }
            if(!fmt||pos<0||n<=0||n%2!=0||n/2>MAX_SAMPLES)throw new IOException("INVALID_PCM_LENGTH");
            short[] pcm=new short[(int)(n/2)];f.seek(pos);
            for(int i=0;i<pcm.length;i++)pcm[i]=(short)u16(f);
            return pcm;
        }
    }
}
