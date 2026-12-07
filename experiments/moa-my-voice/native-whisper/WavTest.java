package com.juhyeon.familyjournea.myvoice;
import java.io.*;
public class WavTest{
    static void le(DataOutputStream d,int x,int count)throws IOException{for(int i=0;i<count;i++)d.writeByte(x>>>(i*8));}
    public static void main(String[] a)throws Exception{
        File f=File.createTempFile("myvoice-test",".wav");
        try{
            try(DataOutputStream d=new DataOutputStream(new FileOutputStream(f))){
                d.writeBytes("RIFF");le(d,40,4);d.writeBytes("WAVEfmt ");le(d,16,4);le(d,1,2);le(d,1,2);le(d,16000,4);le(d,32000,4);le(d,2,2);le(d,16,2);d.writeBytes("data");le(d,4,4);le(d,-123,2);le(d,456,2);
            }
            short[] b=MoaWhisperNative.readPcm(f);if(b.length!=2||b[0]!=-123||b[1]!=456)throw new AssertionError("PCM");
            try(RandomAccessFile w=new RandomAccessFile(f,"rw")){w.setLength(f.length()-1);}
            boolean rejected=false;try{MoaWhisperNative.readPcm(f);}catch(IOException e){rejected=true;}if(!rejected)throw new AssertionError("truncated");
            System.out.println("PASS PCM parser and truncated input rejection");
        }finally{f.delete();}
    }
}
