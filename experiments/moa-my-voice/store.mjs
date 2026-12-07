import { initial } from "./queue.mjs";

// Dedicated sidecar, not existing gallery/diary IndexedDB. One atomic read-modify-write.
// No tokens, raw audio or unapproved transcripts may be placed in this store.
export async function openVoiceStore(factory=globalThis.indexedDB) {
  if(!factory)throw Error("INDEXEDDB_UNAVAILABLE");
  const db=await new Promise((resolve,reject)=>{
    const req=factory.open("moa_my_voice_sidecar_v1",1);
    req.onupgradeneeded=()=>req.result.createObjectStore("state");
    req.onsuccess=()=>resolve(req.result);
    req.onerror=()=>reject(req.error);
    req.onblocked=()=>reject(Error("DATABASE_BLOCKED"));
  });
  db.onversionchange=()=>db.close();
  return {
    mutate(transform){
      return new Promise((resolve,reject)=>{
        let value;
        const tx=db.transaction("state","readwrite"), store=tx.objectStore("state"), read=store.get("snapshot");
        read.onsuccess=()=>{
          try{
            const prev=read.result??initial();
            value=transform(prev);
            if(!value||value.schema!==1||typeof value.then==="function")throw Error("SYNCHRONOUS_STATE_TRANSFORM_REQUIRED");
            store.put(value,"snapshot");
          }catch(e){reject(e);tx.abort();}
        };
        tx.oncomplete=()=>resolve(value);
        tx.onabort=()=>reject(tx.error??Error("TRANSACTION_ABORTED"));
        tx.onerror=()=>reject(tx.error??Error("TRANSACTION_FAILED"));
      });
    },
    read(){
      return new Promise((resolve,reject)=>{
        const tx=db.transaction("state","readonly"), req=tx.objectStore("state").get("snapshot");
        let value;
        req.onsuccess=()=>{value=req.result??initial();};
        tx.oncomplete=()=>resolve(value);
        tx.onabort=()=>reject(tx.error??Error("READ_ABORTED"));
        tx.onerror=()=>reject(tx.error??Error("READ_FAILED"));
      });
    },
    close(){db.close();}
  };
}
