import struct,hashlib,zlib
PROMPT=" MOA primary goal is speaking about my own actual life in natural everyday English, not preparing for exams or narrating pixels. Use the actual scene and diary. If the note contains a thought I want to express, preserve its meaning in natural spoken US English; use a simpler equivalent when useful. Never infer actual speech, feelings, intentions, identity, date, time, weather, place or events. Clearly mark imagined practice in story or pattern, not in the question. Select one or two useful concepts; teach meaning first, grammar briefly. Story: short natural first-person sentences; reading: distinct natural written English. Words: everyday chunks and high-frequency verb structures (get, have, be, do, make, take, go, put, find), practical phrasal verbs and natural examples. Dialogue: short genuine questions, brief natural answers, one useful expanded answer or changed person/time/polarity, and a reusable pattern. When relevant, teach subject plus action/object/complement, then optional place, manner, time and reason; never force a rigid order. Use common contractions naturally, distinguish informal gonna/wanna/gotta from standard writing, and give a short stress/linking hint in pattern only if useful. Include a question that invites the learner's own meaning rather than reciting the example. Quiz meaning, recall and transfer to a new situation, not terminology. Prepositions: distinguish location, direction and time using actual visible relationships or explicitly hypothetical contrast. Dates, times, quantities and seasons only from confirmed input or clearly labeled practice, never fabricate metadata. Use complete natural Korean equivalents. Preserve exactly six auxiliary subjects rooted in the scene, activity, object or diary. GPS city/region is OPTIONAL and only relevant when supported by place, landmark, travel, local food or environment; do not force geography on everyday scenes. Choose distinct useful concepts and causal explanations; omit unavailable local facts. Never invent population, local history, exact dates or citations. Return core only, no discovery arrays. Each subject explanation 2 short sentences, question 1, answer 1 or 2, activity 1 short sentence. Complete Korean and English equivalents. Use 3 to 5 words, 2 or 3 quizzes, 4 dialogue turns. Complete required JSON without new keys or padding."
EXPECTED='d5631db0d630ff4bdb538dc8fbcdd3771e70dae18df6d4f6609666131aabd501'
def patch_native(b):
    assert hashlib.sha256(b).hexdigest()==EXPECTED
    b=bytearray(b)
    assert b[:4]==b'dex\n'
    count,off=struct.unpack_from('<II',b,56)
    assert count>18
    p=struct.unpack_from('<I',b,off+18*4)[0]
    q=p
    while b[q]&128:q+=1
    q+=1
    end=b.index(0,q)
    old=bytes(b[q:end])
    assert len(old)==2592 and old.startswith(b' MOA primary goal') and old.endswith(b'Complete the required JSON without padding.')
    new=PROMPT.encode('ascii')
    assert len(new)<=len(old)
    new=new.ljust(len(old),b' ')
    # DEX string ordering must remain valid; inspect neighboring strings.
    def string(i):
        k=struct.unpack_from('<I',b,off+i*4)[0]
        while b[k]&128:k+=1
        k+=1
        return bytes(b[k:b.index(0,k)])
    assert string(17)<new<string(19)
    b[q:end]=new
    b[12:32]=hashlib.sha1(b[32:]).digest()
    struct.pack_into('<I',b,8,zlib.adler32(b[12:])&0xffffffff)
    assert b[12:32]==hashlib.sha1(b[32:]).digest()
    assert struct.unpack_from('<I',b,8)[0]==zlib.adler32(b[12:])&0xffffffff
    print('SOL_NATIVE_PROMPT_EXACT_STRING_PATCH_PASS')
    return bytes(b)
