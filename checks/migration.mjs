import {readFileSync as read,readdirSync} from 'node:fs';
import assert from 'node:assert/strict';
import test from 'node:test';

const folder='src/main/resources/db/migration/';
const names=['V1__schema.sql','V2__seed.sql'];
const sql=name=>read(folder+name,'utf8').replaceAll('\r\n','\n');
const schema=sql(names[0]);
const tables=[...schema.matchAll(/CREATE TABLE (\w+) \(([\s\S]*?)\n\)/g)];
assert.deepEqual(tables.map(m=>m[1]),['user_account','user_address','category','item','item_image','trade_order','payment','refund','audit_log']);
for (const [,name,body] of tables) {
  for(const col of ['is_deleted','create_time','update_time'])
    assert.ok(body.split('\n').some(s=>s.trim().split(/\s+/)[0]===col),name+' missing '+col);
  assert.doesNotMatch(body,/FOREIGN\s+KEY/i);
}
if(process.argv[2]!=='schema'){
  test('approved migration sequence and exact SQL',()=>{
    assert.deepEqual(readdirSync(folder).sort(),names);
    for (const name of names)assert.equal(sql(name),read('sql/'+name,'utf8').replaceAll('\r\n','\n'));
  });
  test('19 distinct category IDs with existing parents',()=>{
    const rows=[...sql(names[1]).matchAll(/^\s*\((\d+),\s*(\d+),/gm)];
    const ids=new Set(rows.map(m=>m[1]));
    assert.equal(ids.size,19);
    assert.equal(rows.length,ids.size);
    for(const [,,p] of rows)assert.ok(p==='0'||ids.has(p));
  });
  test('Spring Flyway profile has only the approved settings',()=>{
    const lines=read('src/main/resources/application-flyway.properties','utf8').split(/\r?\n/).map(s=>s.trim()).filter(s=>s&&!s.startsWith('#'));
    assert.deepEqual(lines.sort(),['spring.flyway.enabled=true','spring.flyway.locations=classpath:db/migration','spring.flyway.validate-on-migrate=true']);
  });
}
