import sys,zipfile,re
with zipfile.ZipFile(sys.argv[1]) as z:
 s=z.read('assets/web/moa-r755-inline-ai.js').decode()
 m=re.search(r'function render\(\)\{[\s\S]*?\nfunction parse777',s);assert m
 assert 'life831(v,' not in m.group()
 assert "function realLink(text){return button('원어민 영상'" in s
 assert 'function galleryCard(day,id)' in s
 d=z.read('classes27.dex')
 for k in (b'MoaGalleryLife835',b'addCaptureContext',b'Original media metadata',b'Every scene has a single meaningful learning thread',b'openFocus',b'cleanDialogue',b'moa835-context-video',b'Self-interpret my Korean thought'):
  assert k in d,k
 print('R835_NO_STACKED_DIARY_PANEL_AND_NATIVE_ENTRY_STATIC_PASS')
 print('NOTE: native physical UI, actual capture permission, actual Sol generation quality and YouGlish overlay are NOT verified by this test')
