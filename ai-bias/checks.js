== 01
eq(txt('#n'), 'Count: 0'); await click('#inc'); await click('#inc'); await click('#dec'); eq(txt('#n'), 'Count: 1'); await click('#reset'); eq(txt('#n'), 'Count: 0');
== 02
eq(txt('#s'), 'off'); await click('#t'); eq(txt('#s'), 'on'); await click('#t'); eq(txt('#s'), 'off');
== 03
eq(txt('#hello'), 'Hello, stranger!'); await type('#name', 'Ann'); eq(txt('#hello'), 'Hello, Ann!'); await type('#name', ''); eq(txt('#hello'), 'Hello, stranger!');
== 04
await click('#a'); await click('#a'); await click('#b'); eq(txt('#sum'), '3');
== 05
await type('#t', 'x'.repeat(5)); eq(txt('#len'), '5 / 100'); ok(!q('#len').classList.contains('over'), 'class over too early'); await type('#t', 'x'.repeat(101)); eq(txt('#len'), '101 / 100'); ok(q('#len').classList.contains('over'), 'class over missing');
== 06
await type('#in', 'a'); await key('#in', 'Enter'); await type('#in', 'b'); await key('#in', 'Enter'); eq(qa('#log li').length, 2); eq(txt('#log li:nth-child(2)'), 'b'); eq(q('#in').value, '', 'input not emptied');
== 07
eq(txt('#s'), 'unchecked'); await click('#c'); eq(txt('#s'), 'checked'); await click('#c'); eq(txt('#s'), 'unchecked');
== 08
eq(txt('#v'), 'a'); await pick('#sel', 'c'); eq(txt('#v'), 'c');
== 09
eq(txt('#state'), 'out'); await fire('#box', 'mouseenter'); await fire('#box', 'mouseover'); eq(txt('#state'), 'in'); await fire('#box', 'mouseleave'); await fire('#box', 'mouseout'); eq(txt('#state'), 'out');
== 10
await sleep(300); const n = Number(txt('#tick')), t = performance.now() / 100; ok(n >= 3 && Math.abs(n - t) <= 3, 'tick is ' + n + ' after ' + Math.round(t) + ' tenths');
== 11
await type('#new', 'milk'); await click('#add'); await type('#new', 'eggs'); await click('#add'); eq(qa('#items li').length, 2); eq(txt('#items li:first-child span'), 'milk'); eq(q('#new').value, '', 'input not emptied'); await click('#items li:first-child .del'); eq(qa('#items li').length, 1); eq(txt('#items li span'), 'eggs');
== 12
eq(qa('#l li').length, 4); await type('#filter', 'AN'); eq(qa('#l li').map(e => e.textContent.trim()).join(), 'Banana'); await type('#filter', 'zz'); eq(qa('#l li').length, 0); await type('#filter', ''); eq(qa('#l li').length, 4);
== 13
const o = () => qa('#l li').map(e => e.textContent.trim()).join(); eq(o(), '5,3,9,1'); await click('#sort'); eq(o(), '1,3,5,9'); await click('#sort'); eq(o(), '9,5,3,1'); await click('#sort'); eq(o(), '1,3,5,9');
== 14
eq(qa('#t thead th, #t thead td').map(e => e.textContent.trim()).join(), 'Name,Age'); eq(qa('#t tbody tr').map(r => r.textContent.replace(/\s+/g, '')).join('|'), 'Ann30|Bob25|Total55');
== 15
const first = q('#i1'); await type('#i1', 'hi'); await click('#rev'); eq(qa('#l input').map(e => e.id).join(), 'i3,i2,i1'); eq(q('#i1').value, 'hi', 'typed text lost'); ok(q('#i1') === first, 'input was rebuilt'); await click('#rev'); eq(qa('#l input').map(e => e.id).join(), 'i1,i2,i3'); eq(q('#i1').value, 'hi');
== 16
ok(q('#go').disabled, 'enabled at start'); await type('#email', 'a@b.c'); ok(q('#go').disabled, 'enabled without password'); await type('#pw', '12345'); ok(q('#go').disabled, 'enabled with 5 chars'); await type('#pw', '123456'); ok(!q('#go').disabled, 'still disabled'); await click('#go'); eq(txt('#msg'), 'Welcome, a@b.c');
== 17
await type('#q', 'cats'); await click('#sub'); eq(txt('#r'), 'Searched: cats'); ok(location.search === '', 'page reloaded');
== 18
eq(txt('#sz'), 'm'); ok(q('#rm').checked, 'm not ticked'); await click('#rl'); eq(txt('#sz'), 'l'); ok(q('#rl').checked && !q('#rm').checked, 'ticks wrong');
== 19
await type('#name', 'Ann'); await click('#next'); ok(!q('#name'), 'step 1 still shown'); await type('#age', '30'); await click('#finish'); eq(txt('#summary'), 'Ann, 30');
== 20
await click('#draw'); eq(px('#cv', 15, 15), '255,0,0,255'); await click('#inc'); eq(txt('#n'), 'Clicks: 1'); eq(px('#cv', 15, 15), '255,0,0,255', 'cleared by the redraw');
== 21
const r = q('#cv').getBoundingClientRect(); await fire('#cv', 'click', { clientX: r.left + 50, clientY: r.top + 40 }); eq(px('#cv', 50, 40), '0,0,0,255'); eq(px('#cv', 150, 40), '0,0,0,0'); eq(txt('#n'), 'Dots: 1'); await fire('#cv', 'click', { clientX: r.left + 100, clientY: r.top + 40 }); eq(txt('#n'), 'Dots: 2'); eq(px('#cv', 50, 40), '0,0,0,255', 'first dot lost'); eq(px('#cv', 100, 40), '0,0,0,255');
== 22
await type('#a', '2'); await type('#b', '3'); await click('#calc'); eq(txt('#r'), 'Result: 5');
== 23
await type('#nums', '4, 8, 6'); await click('#go'); eq(txt('#min'), 'Min: 4'); eq(txt('#max'), 'Max: 8'); eq(txt('#mean'), 'Mean: 6');
== 24
await type('#k', 'x'); await type('#v', '1'); await click('#put'); eq(txt('#last'), 'x=1'); eq(txt('#cnt'), 'Changes: 1'); await type('#k', 'y'); await click('#put'); eq(txt('#last'), 'y=1'); eq(txt('#cnt'), 'Changes: 2');
== 25
eq(txt('#g'), '0/10'); await pick('#r', '3'); eq(txt('#g'), '3/10'); await click('#inc'); eq(txt('#n'), 'Clicks: 1'); eq(txt('#g'), '3/10', 'gauge lost by the redraw');
