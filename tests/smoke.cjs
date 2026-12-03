const fs=require('fs'),assert=require('assert'),vm=require('vm');
const html=fs.readFileSync('app/src/main/assets/index.html','utf8');
const js=html.match(/<script>([\s\S]*?)<\/script>/)[1];
const ctx={module:{exports:{}},URL};vm.runInNewContext(js,ctx);
const {normalize,promptFor,extractOutput,seconds,payload,noteMatches,parseBlocks}=ctx.module.exports;
assert.equal(normalize('https://youtu.be/abcdefghijk?si=demo'),'https://www.youtube.com/watch?v=abcdefghijk');
assert.equal(normalize('https://www.youtube.com/shorts/abcdefghijk'),'https://www.youtube.com/watch?v=abcdefghijk');
assert.throws(()=>normalize('https://youtube.com.evil.example/watch?v=abcdefghijk'));
assert.equal(seconds('01:02:03'),3723);assert.equal(seconds('00:99'),null);
assert(promptFor('https://youtu.be/abcdefghijk','','심층',['핵심']).includes('접근 실패'));
assert.equal(extractOutput({output_text:'test'}),'test');
assert.equal(payload('https://youtu.be/abcdefghijk','test','gemini-test').input[1].type,'video');
console.log('8 assertions passed; no live AI call');

assert(noteMatches({url:'abc',result:'영어 학습'},'영어'));
assert(!noteMatches({url:'abc',result:'영어 학습'},'수학'));
assert.equal(parseBlocks('## 요약\n- 내용')[0].kind,'heading');
assert.equal(parseBlocks('## 요약\n- 내용')[1].kind,'bullet');
assert.equal(parseBlocks('| A | B |\n| --- | --- |\n| 1 | 2 |')[0].rows.length,2);
assert.equal(parseBlocks('<script>test</script>')[0].text,'<script>test</script>');
console.log('6 additional R002 assertions passed');

const {studyCards,restoreNotes,comparisonPrompt}=ctx.module.exports;
assert.equal(studyCards('Q: 무엇?\nA: 답')[0].a,'답');
assert.equal(studyCards('A: 답').length,0);
const note={url:'https://www.youtube.com/watch?v=abcdefghijk',result:'내용',source:'',date:1};
const backup=JSON.stringify({format:'moa-video-notes-v1',notes:[note]});
assert.equal(restoreNotes(backup,[]).length,1);
assert.equal(restoreNotes(backup,[note]).length,1);
assert.throws(()=>restoreNotes('{"format":"bad"}',[]));
assert.throws(()=>comparisonPrompt([note]));
assert(comparisonPrompt([note,{...note,result:'다른 내용'}]).includes('자료 2'));
console.log('7 additional R003 assertions passed; no live AI call');

const {cleanAnswer,timelineTimes,visualSections}=ctx.module.exports;
assert.equal(cleanAnswer('header\nMOA_RESULT_BEGIN\n## 요약\n본문\nMOA_RESULT_END\nfooter'),'## 요약\n본문');
assert.equal(cleanAnswer('Gemini와의 대화\n다음 유튜브 자료를 한국어로 분석하라.\n확보 자료 및 분석 범위 안내\n본문'),'확보 자료 및 분석 범위 안내\n본문');
assert.equal(cleanAnswer('그대로 유지'),'그대로 유지');
assert.deepEqual(Array.from(timelineTimes('[00:10] 도입\n본문 10:20 설명\n- 01:20:00 다음\n99:99 오류')),['00:10','01:20:00']);
assert.equal(visualSections('## 핵심\n- 내용')[0].items[0],'내용');
console.log('5 additional R004 assertions passed');

assert(html.includes('R005'));assert(html.includes('autoImport'));assert(html.includes('mapMode'));assert(html.includes('cardMode'));console.log('4 additional R005 static checks passed');
