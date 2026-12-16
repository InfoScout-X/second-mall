import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
import test from 'node:test';

const read = file => readFileSync(file,'utf8').replaceAll('\r\n','\n');
const classes = {
  user_account:'user.User', user_address:'user.UserAddress', category:'item.Category',
  item:'item.Item', item_image:'item.ItemImage', trade_order:'trade.Order',
  payment:'trade.Payment', refund:'trade.Refund', audit_log:'admin.AuditLog'
};
const types = {bigint:'Long',varchar:'String',int:'Integer',tinyint:'Integer',
  decimal:'BigDecimal',datetime:'LocalDateTime'};
const schema = read('sql/V1__schema.sql');
const tables = [...schema.matchAll(/CREATE TABLE (\w+) \(([\s\S]*?)\n\)/g)];
assert.deepEqual(tables.map(t=>t[1]),Object.keys(classes));
for(const [,name,body] of tables){
  const [area, entity] = classes[name].split('.');
  const pkg = 'com.yufan.secondmall.'+area;
  const doName = entity+'DO';
  const fields = [...body.matchAll(/^  ([a-z_0-9]+)\s+([a-z]+)/gm)].map(([,column,type])=>{
    assert.ok(types[type], 'unsupported SQL type '+type);
    const prop = column==='is_default' ? 'defaultAddress' :
      column.replace(/^is_/,'').replace(/_([a-z])/g,(_,l)=>l.toUpperCase());
    return {column,prop,java:column.startsWith('is_')?'Boolean':types[type]};
  });
  assert.ok(fields.length>=4 && fields[0].column==='id');
  if(process.argv[2]==='schema') continue;
  const dir = 'src/main/java/'+pkg.replaceAll('.','/')+'/domain/';
  const src = read(dir+doName+'.java').replace(/\/\*[\s\S]*?\*\/|\/\/[^\n]*/g,'');
  assert.ok(src.includes('package '+pkg+'.domain;') && src.includes('class '+doName));
  for(const tag of ['@Getter','@Setter']) assert.ok(src.includes(tag),doName+' missing '+tag);
  const actual = [...src.matchAll(/\bprivate\s+(\w+)\s+(\w+)\s*;/g)].map(([,t,p])=>p+':'+t);
  assert.deepEqual(actual.sort(),fields.map(f=>f.prop+':'+f.java).sort(),doName);
  if(process.argv[2]==='types') continue;
  test(name+' maps every column exactly once',()=>{
    const xml=read('src/main/resources/mapper/'+area+'/'+entity+'Mapper.xml').replace(/<!--[\s\S]*?-->/g,'');
    const attr=(tag,key)=>tag.match(new RegExp('\\b'+key+'\\s*=\\s*["\\x27]([^"\\x27]+)["\\x27]'))?.[1];
    assert.equal(attr(xml.match(/<mapper\b[^>]*>/)?.[0]||'','namespace'),pkg+'.dao.'+entity+'Mapper');
    const maps=[...xml.matchAll(/<resultMap\b([^>]*)>([\s\S]*?)<\/resultMap>/g)];
    assert.equal(maps.length,1);
    assert.equal(attr(maps[0][1],'type'),pkg+'.domain.'+doName);
    const mapped=[...maps[0][2].matchAll(/<(id|result)\b([^>]*)>/g)]
      .map(([,tag,attrs])=>[tag,attr(attrs,'column'),attr(attrs,'property')].join(':'));
    assert.deepEqual(mapped.sort(),fields.map(f=>[f.column==='id'?'id':'result',f.column,f.prop].join(':')).sort());
  });
}
