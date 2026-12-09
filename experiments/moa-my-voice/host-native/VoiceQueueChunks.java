package com.juhyeon.familyjournea.myvoice;
import java.util.*;
/** Split reviewed text without omitting a nonempty line. Avoid large one-shot model output. */
final class VoiceQueueChunks{
 static List<String> split(String text){
  ArrayList<String> out=new ArrayList<>();StringBuilder b=new StringBuilder();int lines=0;
  for(String original:text.split("\\r?\\n")){String line=original.trim();if(line.isEmpty())continue;
   while(line.length()>2500){int cut=line.lastIndexOf(' ',2500);if(cut<1000)cut=2500;if(Character.isHighSurrogate(line.charAt(cut-1)))cut--;String piece=line.substring(0,cut).trim();if(b.length()>0){out.add(b.toString());b.setLength(0);lines=0;}out.add(piece);line=line.substring(cut).trim();}
   if(line.isEmpty())continue;if(lines>=12||b.length()+1+line.length()>3000){if(b.length()>0)out.add(b.toString());b.setLength(0);lines=0;}
   if(b.length()>0)b.append('\n');b.append(line);lines++;
  }if(b.length()>0)out.add(b.toString());return out;
 }
}
