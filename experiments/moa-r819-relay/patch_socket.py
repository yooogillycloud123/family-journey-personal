from pathlib import Path
import sys,re
p=Path(sys.argv[1]);s=p.read_text()
m=re.search(r'(?ms)^\.method public readText\(\)Ljava/lang/String;.*?^\.end method',s)
assert m
old='    invoke-virtual {p0}, Lcom/juhyeon/familyjournea/ai/MoaRelaySocket;->close()V\n\n    const/4 v0, 0x0\n\n    return-object v0'
new='    invoke-virtual {p0}, Lcom/juhyeon/familyjournea/ai/MoaRelaySocket;->close()V\n\n    invoke-static {v8}, Lcom/juhyeon/familyjournea/ai/MoaRelaySession;->closeFailure819([B)Ljava/io/IOException;\n\n    move-result-object v0\n\n    throw v0'
assert m.group().count(old)==1 and 'move-result-object v8' in m.group()
s=s[:m.start()]+m.group().replace(old,new)+s[m.end():]
assert 'setReadTimeout819' not in s
s+='\n.method public setReadTimeout819(I)V\n    .registers 3\n    iget-object v0, p0, Lcom/juhyeon/familyjournea/ai/MoaRelaySocket;->socket:Ljavax/net/ssl/SSLSocket;\n    invoke-virtual {v0,p1}, Ljavax/net/ssl/SSLSocket;->setSoTimeout(I)V\n    return-void\n.end method\n'
p.write_text(s)
print('EXACT_SOCKET_CLOSE_CODE_PATCH_PASS')
