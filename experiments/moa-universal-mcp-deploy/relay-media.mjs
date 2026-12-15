// Wire encoder only; device must verify actual media bytes/consent/revision. No full-video support claim.
function encodeModelReply(method,result){
  const fail=code=>({isError:true,content:[{type:"text",text:code}],structuredContent:{status:"error",code}});
  if(!result||typeof result!=="object")return fail("INVALID_DEVICE_REPLY");
  if(result.status==="error"){
    if(typeof result.code!=="string"||!/^[A-Z0-9_]{1,64}$/.test(result.code))return fail("INVALID_DEVICE_REPLY");
    return fail(result.code);
  }
  if(method!=="claimLearningJob"||result.status!=="leased"){
    // Only validated receipt fields are emitted; never serialize unexpected device payloads.
    const data=result.status==="empty"?{status:"empty"}:{status:result.status,id:result.id,revision:result.revision,localWriteVerified:result.localWriteVerified,...(result.status==="committed"?{resultHash:result.resultHash}:{})};
    return {content:[{type:"text",text:JSON.stringify(data)}],structuredContent:data};
  }
  const m=result.media;
  if(!m||m.consent!==true||!["photo","video"].includes(m.kind)||typeof m.originalSha256!=="string"||!/^[0-9a-f]{64}$/i.test(m.originalSha256)||!Array.isArray(m.images))return fail("MEDIA_NOT_READY");
  if((m.kind==="photo"&&m.images.length!==1)||(m.kind==="video"&&(m.images.length<2||m.images.length>6)))return fail("MEDIA_NOT_READY");
  let total=0,prev=-1;const images=[],frameTimes=[];
  for(const f of m.images){
    if(!f||!["image/jpeg","image/png"].includes(f.mimeType)||typeof f.data!=="string"||f.data.length<12||f.data.length>2000000||f.data.length%4||!/^[A-Za-z0-9+/]+={0,2}$/.test(f.data))return fail("INVALID_IMAGE_PAYLOAD");
    if(f.mimeType==="image/jpeg"&&!f.data.startsWith("/9j/")||f.mimeType==="image/png"&&!f.data.startsWith("iVBORw0KGgo"))return fail("INVALID_IMAGE_PAYLOAD");
    total+=f.data.length;if(total>5000000)return fail("MEDIA_TOO_LARGE");
    if(m.kind==="video"){if(!Number.isSafeInteger(f.timestampMs)||f.timestampMs<0||f.timestampMs<=prev)return fail("INVALID_FRAME_TIMES");prev=f.timestampMs;frameTimes.push(f.timestampMs)}
    images.push({type:"image",mimeType:f.mimeType,data:f.data});
  }
  const data={status:"leased",id:result.id,revision:result.revision,lease:result.lease,media:{kind:m.kind,originalSha256:m.originalSha256,representation:m.kind==="photo"?"device_supplied_image":"sampled_frames_only",frameTimesMs:frameTimes,imageCount:images.length,originalVideoTransferred:false}};
  // Only bounded reviewed generic sense labels; never include source texts, credentials or private examples.
  if(Array.isArray(result.knowledge991)&&result.knowledge991.length<=16){const rows=result.knowledge991.filter(x=>x&&typeof x.id==="string"&&/^[a-f0-9]{64}$/.test(x.id)&&typeof x.expression==="string"&&x.expression.length>0&&x.expression.length<=120&&typeof x.meaning==="string"&&x.meaning.length>0&&x.meaning.length<=160).map(({id,expression,meaning})=>({id,expression,meaning}));if(rows.length===result.knowledge991.length&&new TextEncoder().encode(JSON.stringify(rows)).length<=4500)data.knowledge991=rows;}
  // Model receives explicit image content blocks. Raw base64 never duplicated in textual JSON.
  return {content:[{type:"text",text:JSON.stringify(data)},...images],structuredContent:data};
}
export {encodeModelReply};
