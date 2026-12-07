package com.juhyeon.familyjourney;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.provider.MediaStore;
import android.media.MediaMetadataRetriever;
import java.io.*;
import java.security.MessageDigest;

/** Isolated import candidate. Call only from a user-approved picker/share action on a worker thread.
 * Never scans other apps' private directories, never uploads, never modifies source. */
public final class MoaVoiceImport {
    private MoaVoiceImport() {}
    public static Intent picker() {
        return new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
            .setType("audio/*").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
    }
    public static final class Result {
        public final String hash; public final File file; public final long durationMs; public final boolean duplicate;
        Result(String hash, File file, long durationMs, boolean duplicate) {
            this.hash=hash; this.file=file; this.durationMs=durationMs; this.duplicate=duplicate;
        }
    }
    public static synchronized Result importAudio(Context context, Uri uri, boolean consent, long maxBytes) throws Exception {
        if (!consent || uri==null || !"content".equals(uri.getScheme()) || maxBytes<=0)
            throw new IllegalArgumentException("CONSENT_OR_URI_REQUIRED");
        File dir=new File(context.getNoBackupFilesDir(),"moa_my_voice_v1");
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("PRIVATE_DIR_FAILED");
        File temp=File.createTempFile("incoming_",".partial",dir);
        try {
            MessageDigest digest=MessageDigest.getInstance("SHA-256");
            long total=0;
            try(InputStream in=context.getContentResolver().openInputStream(uri);
                FileOutputStream out=new FileOutputStream(temp)) {
                if(in==null)throw new IOException("SOURCE_UNAVAILABLE");
                byte[] buffer=new byte[65536];
                for(int n;(n=in.read(buffer))!=-1;) {
                    if(n==0)continue;
                    if(n>maxBytes-total)throw new IOException("FILE_LIMIT");
                    total+=n;digest.update(buffer,0,n);out.write(buffer,0,n);
                }
                out.getFD().sync();
            }
            if(total==0)throw new IOException("EMPTY_AUDIO");
            long duration;
            MediaMetadataRetriever mmr=new MediaMetadataRetriever();
            try {
                mmr.setDataSource(temp.getAbsolutePath());
                if(!"yes".equalsIgnoreCase(mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO)))
                    throw new IOException("NO_AUDIO_TRACK");
                if("yes".equalsIgnoreCase(mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO)))
                    throw new IOException("VIDEO_NOT_SUPPORTED");
                duration=Long.parseLong(mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));
                if(duration<=0)throw new IOException("INVALID_DURATION");
            } finally {mmr.release();}
            StringBuilder hex=new StringBuilder();
            for(byte b:digest.digest())hex.append(String.format(java.util.Locale.ROOT,"%02x",b&255));
            String hash=hex.toString();
            String mime=context.getContentResolver().getType(uri);
            String ext="audio/mp4".equals(mime)||"audio/x-m4a".equals(mime)?".m4a":"audio/mpeg".equals(mime)?".mp3":"audio/wav".equals(mime)||"audio/x-wav".equals(mime)?".wav":"audio/flac".equals(mime)?".flac":"audio/ogg".equals(mime)?".ogg":".audio";
            File[] existing=dir.listFiles((d,n)->n.startsWith(hash+"."));
            if(existing!=null&&existing.length>0&&existing[0].isFile())return new Result(hash,existing[0],duration,true);
            File dest=new File(dir,hash+ext);
            if(dest.isFile())return new Result(hash,dest,duration,true);
            if(!temp.renameTo(dest))throw new IOException("COMMIT_FAILED");
            return new Result(hash,dest,duration,false);
        } finally {if(temp.exists())temp.delete();}
    }
}
