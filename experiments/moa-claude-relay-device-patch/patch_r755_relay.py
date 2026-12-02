#!/usr/bin/env python3
"""Claude 2026-12-02 device-side relay patch for assets/web/moa-r755-inline-ai.js.

Input : the exact R805 file (sha256 ca53c7c6...0e16) extracted from the published
        R805 APK (experiments/moa-r805-release reconstruction).
Output: patched JS. Every edit is an exact, unique string replacement; the script
        refuses to run on any other input. Original R791 validators, Sol engine,
        card DB and journal formats are NOT touched.

Fixes (root causes recorded in MOA_CLAUDE_CHATGPT_HANDOFF.md):
 P1 relayNative8 silently returned (no reply at all) when the in-memory relay
    state was lost (relay8Busy=false after page reload/renderer recreation, or a
    BG785 page). Native then waited its full 12 s and reported
    LOCAL_WEBVIEW_RPC_TIMEOUT. Now an explicit LOCAL_SESSION_LOST is replied.
 P2 relayHost8.call awaited the adapter with no deadline. Any stalled step
    (scope scan, IndexedDB, hashing) produced no reply -> LOCAL_WEBVIEW_RPC_TIMEOUT,
    and the adapter's internal promise chain stayed blocked, so every later call
    timed out too. Now a 9 s JS deadline (< native 12 s) returns
    LOCAL_JS_DEADLINE_SCOPE or LOCAL_JS_DEADLINE_ADAPTER and retires the session
    (next calls get an immediate CONSENT_REQUIRED instead of hanging).
    If native still reports LOCAL_WEBVIEW_RPC_TIMEOUT after this patch, the JS
    timer itself did not fire -> the worker WebView's timers are paused/throttled
    (e.g. a process-global WebView.pauseTimers()), which is then proven on device.
 P3 Non-personal timing ring buffer localStorage['moa.relay.diag.v8'] (last 20:
    method/op, result code, elapsed ms) to make the stall stage observable.
NOTE: a deadline error is not proof that nothing was written; a stalled commit may
finish later. Success is still only the adapter's verified receipt + readback.
"""
import hashlib, pathlib, sys

R805_SHA = 'ca53c7c6d0cc6ecb0a7d7746a0adc0ec4ae3bdad68b0f148eaadae5ab71d0e16'
EDITS = [
 ("const relayHost8=(()=>{",
  "const DEADLINE8=Symbol('relay-js-deadline'),RELAY_JS_DEADLINE_MS8=9000;\n"
  "function relayDiag8(x){try{const k='moa.relay.diag.v8',a=JSON.parse(localStorage.getItem(k)||'[]');a.push({at:Date.now(),...x});localStorage.setItem(k,JSON.stringify(a.slice(-20)))}catch{}}\n"
  "const relayHost8=(()=>{"),
 ("readScope:async()=>{const all=await readScope();",
  "readScope:async()=>{s.stage='SCOPE';const all=await readScope();s.stage='ADAPTER';"),
 ("s.snapshot={originalSha256:snapshot.originalSha256};try{const result=await s.adapter.call(provider,method,args);return enabled(s)?result:fail('CONSENT_REQUIRED')}finally{s.snapshot=null}",
  "s.snapshot={originalSha256:snapshot.originalSha256};s.stage='ADAPTER';const t0=Date.now();let timer=null;"
  "try{const deadline=new Promise(res=>{timer=setTimeout(()=>res(DEADLINE8),RELAY_JS_DEADLINE_MS8)});"
  "const result=await Promise.race([s.adapter.call(provider,method,args),deadline]);"
  "if(result===DEADLINE8){const code='LOCAL_JS_DEADLINE_'+(s.stage==='SCOPE'?'SCOPE':'ADAPTER');relayDiag8({method,code,ms:Date.now()-t0});"
  "if(active===s){active=null;++epoch;try{s.journal?.close()}catch{}}return fail(code)}"
  "relayDiag8({method,code:String(result?.code||result?.status||''),ms:Date.now()-t0});"
  "return enabled(s)?result:fail('CONSENT_REQUIRED')}finally{clearTimeout(timer);s.snapshot=null}"),
 ("if((BG785&&!RELAY805)||(!RELAY805&&!relay8Busy)||typeof rid!=='string'||!/^[0-9a-f-]{36}$/i.test(rid))return;",
  "if(typeof rid!=='string'||!/^[0-9a-f-]{36}$/i.test(rid))return;"
  "if((BG785&&!RELAY805)||(!RELAY805&&!relay8Busy)){const lost={status:'error',code:'LOCAL_SESSION_LOST'};relayDiag8({op,code:lost.code,ms:0});"
  "if(RELAY805){try{window.MoaRelayNative805.reply(rid,JSON.stringify(lost))}catch{}}else if(relayResults803.size<8)relayResults803.set(rid,{at:Date.now(),result:lost});return}"),
 ("LOCAL_WEBVIEW_RPC_TIMEOUT:'모아 내부 학습 응답 시간 초과',",
  "LOCAL_WEBVIEW_RPC_TIMEOUT:'모아 내부 학습 응답 시간 초과',LOCAL_SESSION_LOST:'기기 연결 상태 초기화됨 · 다시 연결 필요',LOCAL_JS_DEADLINE_SCOPE:'등록 사진 목록 확인 지연 · 다시 연결 필요',LOCAL_JS_DEADLINE_ADAPTER:'학습 저장소 처리 지연 · 다시 연결 필요',"),
]

def patch(text):
    for old, new in EDITS:
        n = text.count(old)
        if n != 1: raise SystemExit(f'edit anchor count {n} != 1: {old[:70]!r}')
        text = text.replace(old, new)
    return text

if __name__ == '__main__':
    src, dst = map(pathlib.Path, sys.argv[1:3])
    raw = src.read_bytes()
    if hashlib.sha256(raw).hexdigest() != R805_SHA: raise SystemExit('input is not the exact R805 moa-r755-inline-ai.js')
    out = patch(raw.decode('utf-8')).encode('utf-8')
    dst.write_bytes(out)
    print(hashlib.sha256(out).hexdigest(), len(out))
