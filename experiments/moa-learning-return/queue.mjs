import { DatabaseSync } from 'node:sqlite';
import { randomUUID, createHash } from 'node:crypto';
import { complete779 } from './validator.mjs';
const digest=s=>createHash('sha256').update(s).digest('hex');
export class Queue {
  constructor(path=':memory:',clock=()=>Date.now()) {
    this.db=new DatabaseSync(path);this.clock=clock;
    this.db.exec(`PRAGMA journal_mode=WAL; PRAGMA busy_timeout=5000;
      CREATE TABLE IF NOT EXISTS jobs(id TEXT PRIMARY KEY, media TEXT UNIQUE NOT NULL, scope INTEGER NOT NULL, revision TEXT NOT NULL, payload TEXT NOT NULL, state TEXT NOT NULL, lease TEXT, expires INTEGER, result TEXT, result_hash TEXT);`);
  }
  atomic(fn){this.db.exec('BEGIN IMMEDIATE');try{const r=fn();this.db.exec('COMMIT');return r}catch(e){this.db.exec('ROLLBACK');throw e}}
  // Only a trusted MOA-side adapter can call register or revoke. Never expose these as model tools.
  register({media,revision,payload,curated,consent}) {
    if(curated!==true||consent!==true||!/^[0-9a-f]{64}$/.test(media)||typeof revision!=='string'||!revision)throw Error('scope or consent');
    const body=JSON.stringify(payload);if(!body||Buffer.byteLength(body)>32768)throw Error('payload size');
    return this.atomic(()=>{const old=this.db.prepare('SELECT * FROM jobs WHERE media=?').get(media);if(old){if(old.scope!==1)throw Error('revoked');if(old.revision!==revision)throw Error('revision changed: needs explicit review');return old.id}
      const id=randomUUID();this.db.prepare("INSERT INTO jobs(id,media,scope,revision,payload,state) VALUES(?,?,1,?,?,'queued')").run(id,media,revision,body);return id});
  }
  revoke(id){this.atomic(()=>{this.db.prepare("UPDATE jobs SET scope=0,state='revoked',payload='{}',result=NULL,result_hash=NULL,lease=NULL,expires=NULL WHERE id=?").run(id)})}
  // The eligibility callback is trusted local code only; never expose it as an MCP input.
  claim(eligibility=()=> 'eligible') {return this.atomic(()=>{
    const now=this.clock();
    for (;;) {
      const r=this.db.prepare("SELECT * FROM jobs WHERE scope=1 AND (state='queued' OR (state='leased' AND expires<=?)) ORDER BY rowid LIMIT 1").get(now);
      if(!r)return null;
      const verdict=eligibility({id:r.id,media:r.media,revision:r.revision});
      if(verdict==='revoked'||verdict==='superseded') {
        this.db.prepare("UPDATE jobs SET scope=?,state=?,payload='{}',result=NULL,result_hash=NULL,lease=NULL,expires=NULL WHERE id=?").run(verdict==='revoked'?0:1,verdict,r.id);
        continue;
      }
      if(verdict!=='eligible')throw Error('invalid claim eligibility');
      const lease=randomUUID();this.db.prepare("UPDATE jobs SET state='leased',lease=?,expires=? WHERE id=?").run(lease,now+900000,r.id);
      return {id:r.id,revision:r.revision,lease,payload:JSON.parse(r.payload)};
    }
  })}
  submit({id,revision,lease,card}){
    const data=JSON.stringify(card);if(!data||Buffer.byteLength(data)>262144||!complete779(card))throw Error('R791 complete-card validation failed');const hash=digest(data);
    return this.atomic(()=>{const r=this.db.prepare('SELECT * FROM jobs WHERE id=?').get(id);if(!r||r.scope!==1||r.revision!==revision)throw Error('scope or revision changed');if(r.state==='ready'||r.state==='acked'){if(r.result_hash===hash&&r.lease===lease)return {id,status:r.state};throw Error('different completed result')}
      if(r.state!=='leased'||r.lease!==lease||r.expires<=this.clock())throw Error('invalid or expired lease');this.db.prepare("UPDATE jobs SET state='ready',result=?,result_hash=? WHERE id=?").run(data,hash,id);return {id,status:'ready'};});
  }
  // MOA client must re-check canonical registration, then persist the exact card before ACK.
  pendingResults(){return this.db.prepare("SELECT id,media,revision,result,result_hash FROM jobs WHERE scope=1 AND state='ready'").all().map(x=>({id:x.id,media:x.media,revision:x.revision,card:JSON.parse(x.result),hash:x.result_hash}))}
  // Only the local adapter calls this after observing a different stored card.
  discardSuperseded(id, hash) {
    return this.atomic(() => {
      const row = this.db.prepare('SELECT scope, state, result_hash FROM jobs WHERE id=?').get(id);
      if (!row || row.scope !== 1 || row.result_hash !== hash || !['ready', 'acked', 'superseded'].includes(row.state)) {
        throw Error('invalid superseded result');
      }
      if (row.state !== 'ready') return { id, status: row.state };

      this.db.prepare(`UPDATE jobs SET state='superseded', payload='{}', result=NULL,
        lease=NULL, expires=NULL WHERE id=?`).run(id);
      return { id, status: 'superseded' };
    });
  }
  ack(id,hash){return this.atomic(()=>{const r=this.db.prepare('SELECT * FROM jobs WHERE id=?').get(id);if(!r||r.scope!==1||r.result_hash!==hash||!['ready','acked'].includes(r.state))throw Error('invalid acknowledgment');this.db.prepare("UPDATE jobs SET state='acked',payload='{}',result=NULL WHERE id=?").run(id);return {id,status:'acked'}})}
  close(){this.db.close()}
}
