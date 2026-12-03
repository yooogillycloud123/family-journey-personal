// Explicit user gesture only. One provider-bound launch per accepted semi request.
// This does not grant MCP access or bypass approval.
function createSemiLaunch827({read,send,clock=Date.now}){
 let pending=null;
 const eligible=s=>s.provider==='chatgpt'&&s.mode==='semi'&&s.visible===true;
 const ready=s=>s.fresh===true&&s.active===true&&s.ready===true&&!s.dialog&&!s.busy;
 function cancel(){pending=null}
 function start(){
  cancel();
  const s=read();
  if(!eligible(s)||s.busy)return false;
  if(ready(s))return !!send('openChat');
  // A previous window is not a new approval. Do not attach a launch to it.
  if(s.active)return false;
  const id=send('semi');
  if(!id)return false;
  pending={id,until:clock()+60000,accepted:false};
  return true;
 }
 function update(){
  if(!pending)return false;
  const s=read();
  if(!eligible(s)||clock()>=pending.until){cancel();return false}
  if(s.ack===pending.id)pending.accepted=true;
  if(!pending.accepted&&!s.busy&&!s.dialog){cancel();return false}
  if(pending.accepted&&ready(s)){
   cancel(); // consume intent before calling native bridge
   return !!send('openChat');
  }
  return false;
 }
 return {start,update,cancel};
}
