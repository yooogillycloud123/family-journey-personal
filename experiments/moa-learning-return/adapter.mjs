// Host-only prototype. No native bridge, actual user media, production DB or model connection.
import { createHash } from 'node:crypto';
import { DatabaseSync } from 'node:sqlite';
import { normalize783 } from './scope.mjs';
import { complete779 } from './validator.mjs';
const hash=s=>createHash('sha256').update(s).digest('hex');
export const revisionOf=r=>hash(JSON.stringify([r.day,r.id,r.updated,r.note]));
export class MockCardStore {
 constructor(path=':memory:'){this.db=new DatabaseSync(path);this.db.exec('CREATE TABLE IF NOT EXISTS cards(k TEXT PRIMARY KEY, card TEXT NOT NULL, job TEXT, resultHash TEXT)');}
 read(key){const r=this.db.prepare('SELECT * FROM cards WHERE k=?').get(key);return r?{...r,card:JSON.parse(r.card)}:null;}
 putIfAbsent(key,card,job,resultHash){this.db.prepare('INSERT OR IGNORE INTO cards(k,card,job,resultHash) VALUES(?,?,?,?)').run(key,JSON.stringify(card),job,resultHash);return this.read(key);}
 close(){this.db.close();}
}
export class ScopeAdapter {
 constructor({queue,cards,namespace,readScope,consent}){if(typeof namespace!=='string'||namespace.length<32)throw Error('namespace required');Object.assign(this,{queue,cards,namespace,readScope,consent});}
 opaque(key){return hash(this.namespace+'\0'+key);}
 snapshot(){if(this.consent()!==true)throw Error('consent disabled');return normalize783(this.readScope());}
 // A real native adapter must verify the actual media bytes and registration revision too.
 register(key){const row=this.snapshot().get(key);if(!row)throw Error('not curated');if(this.cards.read(key))throw Error('existing card protected');return this.queue.register({media:this.opaque(key),revision:revisionOf(row),payload:{fixture:true,scene:'synthetic apple only'},curated:true,consent:true});}
 // Model-facing claim must route through this local gate, not Queue.claim directly.
 claim(){
   this.snapshot();
   return this.queue.claim(r=>{
     const entry=[...this.snapshot()].find(([key])=>this.opaque(key)===r.media);
     if(!entry||revisionOf(entry[1])!==r.revision)return 'revoked';
     if(this.cards.read(entry[0]))return 'superseded';
     return 'eligible';
   });
 }
 consume({afterWrite=()=>{}}={}){const result=[];for(const r of this.queue.pendingResults()){
   const rows=this.snapshot();const entry=[...rows].find(([key])=>this.opaque(key)===r.media);
   if(!entry||revisionOf(entry[1])!==r.revision){this.queue.revoke(r.id);result.push('REVOKED_SCOPE');continue;}
   const key=entry[0],previous=this.cards.read(key);
   // Complete/partial/unknown existing card: never overwrite. Exact previously committed receipt may be acknowledged after restart.
   if (previous) {
     if (previous.job === r.id && previous.resultHash === r.hash && hash(JSON.stringify(previous.card)) === r.hash) {
       this.queue.ack(r.id, r.hash);
       result.push('ACK_RECOVERED');
     } else {
       this.queue.discardSuperseded(r.id, r.hash);
       result.push('EXISTING_CARD_PROTECTED');
     }
     continue;
   }
   if(!complete779(r.card))throw Error('invalid full card');
   const check=this.snapshot().get(key);if(!check||revisionOf(check)!==r.revision){this.queue.revoke(r.id);result.push('REVOKED_SCOPE');continue;}
   const saved=this.cards.putIfAbsent(key,r.card,r.id,r.hash);
   if (saved.job !== r.id || saved.resultHash !== r.hash || hash(JSON.stringify(saved.card)) !== r.hash) {
     this.queue.discardSuperseded(r.id, r.hash);
     result.push('EXISTING_CARD_PROTECTED');
     continue;
   }
   afterWrite();this.queue.ack(r.id,r.hash);result.push('STORED_AND_ACKED');
 }return result;}
}
