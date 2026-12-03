"""Patch only the audited R825 media reader call sites and diagnostic whitelist.
Reject unexpected bytecode, preserve original photo, hash, consent and 2-frame minimum."""
import pathlib,re,sys,shutil
root=pathlib.Path(sys.argv[1]); out=pathlib.Path(sys.argv[2])
pkg=pathlib.Path("com/juhyeon/familyjournea/ai")
helper="Lcom/juhyeon/familyjournea/ai/MoaVideoFrame825;"
classes=["MoaRelayMedia","MoaRelaySession","MoaRelayHost8"]
def unique(s,a,b):
    n=s.count(a)
    if n!=1: raise AssertionError(f"expected one occurrence, got {n}: {a[:100]}")
    return s.replace(a,b,1)
def method(s,name):
    matches=list(re.finditer(r"(?m)^\.method [^\n]*\b"+re.escape(name)+r"\([^\n]*\n[\s\S]*?^\.end method",s))
    assert len(matches)==1,(name,len(matches))
    return matches[0].group()
def put_method(s,old,new):return unique(s,old,new)
for c in classes:
    p=root/pkg/(c+".smali"); s=p.read_text()
    if c=="MoaRelayMedia":
        old=method(s,"read")
        # Verify actual original consent/hash/decoder/encode structure before touching it.
        assert old.count("->check(Ljava/lang/String;Ljava/lang/String;)V")==4
        assert old.count("->digest(Landroid/net/Uri;)Ljava/lang/String;")==2
        assert old.count("->decodeBitmap(")==1
        assert old.count("->encode(Landroid/graphics/Bitmap;J)Lorg/json/JSONObject;")==2
        assert '"VIDEO_FRAMES_UNAVAILABLE"' in old
        # Audited exact v11..v16 call and following encode/append sequence.
        target="invoke-virtual/range {v11 .. v16}, Landroid/media/MediaMetadataRetriever;->getScaledFrameAtTime(JIII)Landroid/graphics/Bitmap;"
        new=unique(old,target,"invoke-static/range {v11 .. v16}, "+helper+"->frame(Landroid/media/MediaMetadataRetriever;JIII)Landroid/graphics/Bitmap;")
        new=unique(new,"invoke-virtual {v11, v8}, Landroid/media/MediaMetadataRetriever;->setDataSource(Ljava/io/FileDescriptor;)V","invoke-static {v11, v8}, "+helper+"->setSource(Landroid/media/MediaMetadataRetriever;Ljava/io/FileDescriptor;)V")
        for reg,n in (("v8",2),("v14",1)):
            a="invoke-virtual {v11, "+reg+"}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;"
            assert new.count(a)==n,(reg,new.count(a))
            new=new.replace(a,"invoke-static {v11, "+reg+"}, "+helper+"->metadata(Landroid/media/MediaMetadataRetriever;I)Ljava/lang/String;")
        # Skip a failed sample, not the whole video. The existing length >=2
        # check, original sampling timestamps and complete re-hash remain.
        pat=(r"(invoke-static/range \{v11 \.\. v16\}, [^\n]+->frame\([^\n]+\n"
             r"[\s\S]*?move-result-object v10\n)([\s\S]*?invoke-direct \{v0, v10, v1, v2\}, [^\n]+->encode\([^\n]+\n"
             r"[\s\S]*?invoke-virtual \{v7, v10\}, Lorg/json/JSONArray;->put\(Ljava/lang/Object;\)Lorg/json/JSONArray;\n)"
             r"([\s\S]*?)([ \t]+add-int/lit8 v15, v3, 0x1\n)")
        ms=list(re.finditer(pat,new));assert len(ms)==1,"audited frame block missing"
        m=ms[0]; assert len(m.group(0))<2500 and "return-object" not in m.group(0)
        replacement=m.group(1)+"\n    if-eqz v10, :moa_video_sample_next\n"+m.group(2)+m.group(3)+"    :moa_video_sample_next\n"+m.group(4)
        new=new[:m.start()]+replacement+new[m.end():]
        assert new.count("->decodeBitmap(")==1 and new.count("->digest(Landroid/net/Uri;)Ljava/lang/String;")==2
        assert new.count("->check(Ljava/lang/String;Ljava/lang/String;)V")==4
        s=put_method(s,old,new)
    elif c=="MoaRelaySession":
        old=method(s,"adapterFailure")
        add="VIDEO_FRAMES_UNAVAILABLE|VIDEO_DIMENSIONS_INVALID|VIDEO_TOO_SHORT|VIDEO_UNAVAILABLE|VIDEO_SOURCE_FAILED|VIDEO_METADATA_FAILED"
        new=unique(old,"IMAGE_UNAVAILABLE|IMAGE_ENCODE_FAILED","IMAGE_UNAVAILABLE|"+add+"|IMAGE_ENCODE_FAILED")
        s=put_method(s,old,new)
    else:
        old=method(s,"skippable823")
        # Insert one predicate before the exact existing original list.
        assert all(x in old for x in ('"IMAGE_UNAVAILABLE"','"MEDIA_IO_FAILED"'))
        m=re.search(r"(?m)^    \.(?:registers|locals) \d+\n",old);assert m
        insert=("\n    invoke-static {p0}, "+helper+"->isVideoReadError(Ljava/lang/String;)Z\n"
                "    move-result v0\n    if-eqz v0, :moa_original_skip\n    const/4 v0, 0x1\n    return v0\n    :moa_original_skip\n")
        new=old[:m.end()]+insert+old[m.end():]
        s=put_method(s,old,new)
    dst=out/pkg/(c+".smali");dst.parent.mkdir(parents=True,exist_ok=True);dst.write_text(s)
    print("PATCHED_EXACT_CLASS",c)
print("R825_VIDEO_PATCH_GUARDS_PASS")
