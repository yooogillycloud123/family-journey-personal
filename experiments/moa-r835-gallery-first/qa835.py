import sys,zipfile,re
with zipfile.ZipFile(sys.argv[1]) as z:
 s=z.read('assets/web/moa-r755-inline-ai.js').decode()
 m=re.search(r'function render\(\)\{[\s\S]*?\nfunction parse777',s);assert m
 assert 'life831(v,' not in m.group()
 assert "function realLink(text){return button('원어민 영상'" in s
 assert 'function galleryCard(day,id)' in s
 d=z.read('classes27.dex')
 for k in (b'MoaGalleryLife835',b'addCaptureContext',b'Original media metadata',b'one practical intent, one short core sentence, 2-3 reusable chunks',b'openFocus',b'cleanDialogue',b'moa835-context-video',b'No repetitive I can see',b'MoaChunks839',b'retainEntry',b'attachOriginal837',b'one practical date/time question',b'recall, self-translation or transfer'):
  assert k in d,k
 print('R839_SHORT_CHUNKS_PROMPT_AND_NATIVE_ENTRY_STATIC_PASS')
 print('NOTE: native physical UI, actual capture permission, actual Sol generation quality and YouGlish overlay are NOT verified by this test')
