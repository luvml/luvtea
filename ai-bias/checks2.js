== 26
eq(txt('#t'), '0'); eq(txt('#sw'), 'Start'); await click('#sw'); eq(txt('#sw'), 'Stop'); await sleep(450); await click('#sw'); const a = Number(txt('#t')); ok(a >= 3 && a <= 6, 'count ' + a); await sleep(300); eq(Number(txt('#t')), a, 'did not stop'); eq(txt('#sw'), 'Start');
== 27
eq(qa('[id^=b]').length, 0); await click('#h1'); ok(q('#b1') && !q('#b2'), 'open 1'); await click('#h2'); ok(!q('#b1') && q('#b2'), 'open 2'); await click('#h2'); ok(!q('#b2'), 'close 2');
== 28
eq(txt('#panel'), 'Tab A'); ok(q('#ta').classList.contains('active') && !q('#tb').classList.contains('active')); await click('#tb'); eq(txt('#panel'), 'Tab B'); ok(q('#tb').classList.contains('active') && !q('#ta').classList.contains('active'));
== 29
eq(txt('#v'), '5'); for (let i = 0; i < 6; i++) await click('#plus'); eq(txt('#v'), '10'); ok(q('#plus').disabled, 'plus not disabled'); ok(!q('#minus').disabled); for (let i = 0; i < 11; i++) await click('#minus'); eq(txt('#v'), '0'); ok(q('#minus').disabled, 'minus not disabled');
== 30
eq(txt('#pick'), 'Paris, Fr'); eq(qa('#ci option').map(o => o.textContent).join(), 'Paris,Lyon'); await pick('#ci', 'Lyon'); eq(txt('#pick'), 'Lyon, Fr'); await pick('#co', 'De'); eq(qa('#ci option').map(o => o.textContent).join(), 'Berlin,Bonn'); eq(txt('#pick'), 'Berlin, De');
== 31
await type('#w', '40'); await click('#paint'); eq(px('#cv', 30, 5), '0,0,255,255'); eq(px('#cv', 60, 5), '0,0,0,0'); await type('#note', 'hi'); eq(txt('#echo'), 'hi'); eq(px('#cv', 30, 5), '0,0,255,255', 'drawing erased');
== 32
await type('#k', 'lang'); await click('#load'); eq(txt('#val'), 'Value: java'); await type('#k', 'zz'); await click('#load'); eq(txt('#val'), 'Value: none');
== 33
eq(window.__meterDestroyed, 0); await click('#show'); ok(q('#mbox .meter'), 'no meter'); eq(q('#mbox .meter').style.width, '50%'); await click('#show'); eq(window.__meterDestroyed, 1, 'destroy calls'); ok(!q('.meter'), 'meter left');
== 34
eq(qa('#l li').length, 5); await pick('#cat', 'veg'); eq(qa('#l li').map(e => e.textContent.trim()).join(), 'leek,kale'); eq(txt('#count'), '2 items'); await pick('#cat', 'fruit'); eq(txt('#count'), '3 items');
== 35
eq(txt('#c'), '3'); await click('#go'); await sleep(550); eq(txt('#c'), 'Done'); await click('#go'); await sleep(40); eq(txt('#c'), '3');
