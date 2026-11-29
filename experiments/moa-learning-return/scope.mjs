// Exact R791 normalize783; source SHA256 458e87b79595a9e4023d064d8b4eef3aeaa92c7cb44d3e8285b2a13e60135a4b
function normalize783(rows){
 if(!Array.isArray(rows))throw Error('등록 달력 목록 확인 실패');
 const found=new Map();
 for(const row of rows){
  if(!row||row.selectionMode==='automatic'||!/^\d{4}-\d{2}-\d{2}$/.test(String(row.day||'')))continue;
  const hidden=new Set((Array.isArray(row.removedMediaIds)?row.removedMediaIds:[]).map(String)),notes=new Map();
  const ids=new Set((Array.isArray(row.photoIds)?row.photoIds:[]).map(String));
  for(const m of Array.isArray(row.moments)?row.moments:[]){
   if(!m||!Array.isArray(m.photoIds))continue;
   const t=new Date(Number(m.at));
   if(!Number.isFinite(t.getTime()))continue;
   const day=t.getFullYear()+'-'+String(t.getMonth()+1).padStart(2,'0')+'-'+String(t.getDate()).padStart(2,'0');
   if(day!==row.day)continue;
   for(const raw of m.photoIds){const id=String(raw);ids.add(id);if(typeof m.note==='string'&&m.note.trim())notes.set(id,(notes.get(id)||'')+'\n'+m.note.trim())}
  }
  for(const id of ids){
   if(!/^v?[0-9]{1,18}$/.test(id)||hidden.has(id))continue;
   const key=row.day+'|'+id,note=[typeof row.body==='string'?row.body:'',notes.get(id)||''].filter(Boolean).join('\n').slice(0,12000);
   found.set(key,{day:row.day,id,note,updated:Number(row.updatedAt)||Date.parse(row.day+'T12:00:00')||0});
  }
 }
 return found;
}

export {normalize783};
