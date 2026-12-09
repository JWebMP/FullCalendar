import test from 'node:test';
import assert from 'node:assert/strict';
import { openCalendar, events, interactions } from './fc-support.mjs';

const { assertCleanLoad, closeBrowser } = await import(process.env.JWEBMP_BROWSER_HARNESS);

test.after(closeBrowser);

// the browser runs in a fixed zone so that "local" can be told from UTC and from the named zones: +05:30, no daylight saving
const KOLKATA = 'Asia/Kolkata';

const deliver = async (page, name, data) => {
  await page.evaluate(([n, d]) => window.fc.deliver(n, d), [name, data]);
  await page.waitForTimeout(60);
};
const box = async (page, selector) => {
  const b = await page.locator(selector).first().boundingBox();
  assert.ok(b, 'not visible: ' + selector);
  return b;
};
const drag = async (page, from, to, steps = 6) => {
  await page.mouse.move(from.x, from.y);
  await page.mouse.down();
  await page.mouse.move(to.x, to.y, { steps });
  await page.mouse.up();
  await page.waitForTimeout(120);
};
const sent = (page) => interactions(page);
const headerDates = (page) => page.evaluate(() => [...document.querySelectorAll('.fc-col-header-cell')].map((e) => e.dataset.date));
const eventTitles = async (page) => (await events(page)).map((e) => e.id).sort();

// ------------------------------------------------------------------------------------------------ the generated component

test('the generated component mounts, asks the server for its options and events and renders the configured week', async () => {
  const f = await openCalendar('fullcalendar-basic', { timezoneId: KOLKATA });
  try {
    assertCleanLoad(f);
    const view = await f.page.evaluate(() => ({ type: window.fc.cal.view.type, title: window.fc.cal.view.title, first: window.fc.cmp.calendarOptionsOriginal.firstDay }));
    assert.equal(view.type, 'timeGridWeek');
    assert.equal(view.title, 'Jan 8 – 14, 2024');
    // firstDay 1: the week starts on Monday
    assert.deepEqual(await headerDates(f.page), ['2024-01-08', '2024-01-09', '2024-01-10', '2024-01-11', '2024-01-12', '2024-01-13', '2024-01-14']);
    // the start-up requests go to the listeners the component names, with the class that the server resolves
    const requests = await f.page.evaluate(() => window.fc.sent.map((s) => ({ action: s.action, className: s.payload.data.className, listenerName: s.payload.data.listenerName })));
    assert.deepEqual(requests.map((r) => r.action), ['basicCalOptions', 'basicCal']);
    for (const r of requests) assert.equal(r.className, 'com.jwebmp.plugins.fullcalendar.FullCalendarBrowserFixtureTest.BasicCalendar');
    assert.deepEqual(requests.map((r) => r.listenerName), ['basicCalOptions', 'basicCal']);
    // every server handler that was set is named by the component, and the others are not
    const handlers = await f.page.evaluate(() => ({ select: window.fc.cmp.selectEvent, dateClick: window.fc.cmp.dateClickEvent, eventClick: window.fc.cmp.eventClickEvent, drop: window.fc.cmp.eventDropEvent, resize: window.fc.cmp.eventResizeEvent, receive: window.fc.cmp.receiveEvent }));
    assert.match(handlers.select, /_Select$/);
    assert.match(handlers.dateClick, /_DateClick$/);
    assert.match(handlers.eventClick, /_EventClick$/);
    assert.match(handlers.drop, /_EventDrop$/);
    assert.match(handlers.resize, /_EventResize$/);
    assert.equal(handlers.receive, undefined);
    // the server answered with six events and all six are on the calendar
    assert.deepEqual(await eventTitles(f.page), ['locked', 'offsite', 'plan', 'sprint', 'standup', 'urgent']);
    assert.equal(await f.page.locator('.fc-event').count(), 6);
  } finally { await f.close(); }
});

test('every kind of event renders as configured: timed, all day, multi day, open ended, coloured and locked', async () => {
  const f = await openCalendar('fullcalendar-basic', { timezoneId: KOLKATA });
  try {
    const byId = Object.fromEntries((await events(f.page)).map((e) => [e.id, e]));
    // the server sends the local time without an offset; the calendar shows and keeps exactly that time
    assert.equal(byId.plan.startStr, '2024-01-10T09:00:00+05:30');
    assert.equal(byId.plan.allDay, false);
    assert.equal(new Date(byId.plan.end) - new Date(byId.plan.start), 90 * 60000);
    assert.equal(byId.offsite.allDay, true);
    assert.equal(byId.offsite.startStr, '2024-01-11');
    // the end of an all day range is exclusive: Jan 12, 13 and 14
    assert.equal(byId.sprint.allDay, true);
    assert.equal((new Date(byId.sprint.end) - new Date(byId.sprint.start)) / 86400000, 3);
    // an open ended event takes the default duration of one hour on the grid
    assert.equal(byId.standup.end, null);
    const label = (title) => f.page.locator(`.fc-event:has-text("${title}") .fc-event-time`).first().textContent();
    assert.equal(await label('Planning'), '9:00 - 10:30');
    const standup = await box(f.page, '.fc-event:has-text("Standup")');
    const slot = await box(f.page, '.fc-timegrid-slot-lane[data-time="14:00:00"]');
    assert.ok(Math.abs(standup.height - slot.height * 2) < 4, `standup is ${standup.height}px high, a slot is ${slot.height}px`);
    // colours and class names
    const urgent = await f.page.locator('.fc-event:has-text("Urgent")').first().evaluate((el) => ({ bg: getComputedStyle(el).backgroundColor, fg: getComputedStyle(el.querySelector('.fc-event-title')).color, cls: el.className }));
    assert.equal(urgent.bg, 'rgb(200, 0, 0)');
    assert.equal(urgent.fg, 'rgb(255, 255, 255)');
    assert.match(urgent.cls, /fixture-urgent/);
    // editable: the calendar is, and the locked event opts out (its own flags are only set when the server sent them)
    const editable = await f.page.evaluate(() => ({ calendar: window.fc.cal.getOption('editable'), plan: window.fc.cal.getEventById('plan').startEditable, locked: [window.fc.cal.getEventById('locked').startEditable, window.fc.cal.getEventById('locked').durationEditable] }));
    assert.deepEqual(editable, { calendar: true, plan: undefined, locked: [false, false] });
  } finally { await f.close(); }
});

// ------------------------------------------------------------------------------------------------ event interaction

test('clicking an event sends it to the server with the time that the calendar shows', async () => {
  const f = await openCalendar('fullcalendar-basic', { timezoneId: KOLKATA });
  try {
    await f.page.click('.fc-event:has-text("Planning")');
    const [click] = await sent(f.page);
    assert.equal(click.eventType, 'onClick');
    assert.equal(click.payload.data.eventClass, await f.page.evaluate(() => window.fc.cmp.eventClickEvent));
    const info = click.payload.data.infoObj;
    assert.equal(info.event.id, 'plan');
    assert.equal(info.event.title, 'Planning');
    // the server reads the text, a UTC instant would be three and a half hours off the grid
    assert.equal(info.event.startStr, '2024-01-10T09:00:00+05:30');
    assert.equal(info.event.endStr, '2024-01-10T10:30:00+05:30');
    assert.equal(info.event.allDay, false);
    // the whole payload crossed the same serialisation as the real event bus
    assert.ok(click.payload.event, 'the browser event travels along');
  } finally { await f.close(); }
});

test('selecting a range sends it to the server handler, and a click on a free slot is a date click', async () => {
  const f = await openCalendar('fullcalendar-basic', { timezoneId: KOLKATA });
  try {
    const col = await box(f.page, '.fc-timegrid-col[data-date="2024-01-11"]');
    const s13 = await box(f.page, '.fc-timegrid-slot-lane[data-time="13:00:00"]');
    const s15 = await box(f.page, '.fc-timegrid-slot-lane[data-time="15:00:00"]');
    const x = col.x + col.width / 2;
    await drag(f.page, { x, y: s13.y + 2 }, { x, y: s15.y + 2 });
    let calls = await sent(f.page);
    assert.equal(calls.length, 1);
    assert.equal(calls[0].payload.data.eventClass, await f.page.evaluate(() => window.fc.cmp.selectEvent));
    let info = calls[0].payload.data.infoObj;
    assert.equal(info.startStr, '2024-01-11T13:00:00+05:30');
    assert.equal(info.endStr, '2024-01-11T15:30:00+05:30');
    assert.equal(info.allDay, false);
    // the handler clears the selection after sending it
    assert.equal(await f.page.locator('.fc-highlight').count(), 0);

    // a single click selects nothing more than the slot, and arrives as a date click
    await f.page.mouse.click(x, s13.y + 3);
    await f.page.waitForTimeout(120);
    calls = await sent(f.page);
    const dateClick = calls.find((c) => c.payload.data.eventClass === 'com_jwebmp_plugins_fullcalendar_FullCalendarBrowserFixtureTest_DateClick');
    assert.ok(dateClick, 'no date click was sent: ' + JSON.stringify(calls.map((c) => c.payload.data.eventClass)));
    assert.equal(dateClick.payload.data.infoObj.dateStr, '2024-01-11T13:00:00+05:30');
    assert.equal(dateClick.payload.data.infoObj.allDay, false);
  } finally { await f.close(); }
});

test('dragging an event reports its old and new time, resizing reports the new end, and a locked event does not move', async () => {
  const f = await openCalendar('fullcalendar-basic', { timezoneId: KOLKATA });
  try {
    // drop Planning on Friday at the same time
    const plan = await box(f.page, '.fc-event:has-text("Planning")');
    const friday = await box(f.page, '.fc-timegrid-col[data-date="2024-01-12"]');
    await drag(f.page, { x: plan.x + plan.width / 2, y: plan.y + 10 }, { x: friday.x + friday.width / 2, y: plan.y + 10 }, 8);
    let calls = await sent(f.page);
    const drop = calls.find((c) => /_EventDrop$/.test(c.payload.data.eventClass));
    assert.ok(drop, 'no drop was sent');
    assert.equal(drop.payload.data.infoObj.oldEvent.startStr, '2024-01-10T09:00:00+05:30');
    assert.equal(drop.payload.data.infoObj.event.startStr, '2024-01-12T09:00:00+05:30');
    assert.equal(drop.payload.data.infoObj.event.endStr, '2024-01-12T10:30:00+05:30');
    assert.equal(await f.page.evaluate(() => window.fc.cal.getEventById('plan').startStr), '2024-01-12T09:00:00+05:30');

    // stretch Urgent by one hour: the end handle is the bottom edge
    await f.page.locator('.fc-event:has-text("Urgent")').hover();
    const handle = await box(f.page, '.fc-event:has-text("Urgent") .fc-event-resizer-end');
    const slot = await box(f.page, '.fc-timegrid-slot-lane[data-time="17:00:00"]');
    await drag(f.page, { x: handle.x + handle.width / 2, y: handle.y + handle.height / 2 }, { x: handle.x + handle.width / 2, y: handle.y + handle.height / 2 + slot.height * 2 }, 6);
    calls = await sent(f.page);
    const resize = calls.find((c) => /_EventResize$/.test(c.payload.data.eventClass));
    assert.ok(resize, 'no resize was sent');
    assert.equal(resize.payload.data.infoObj.oldEvent.endStr, '2024-01-10T17:00:00+05:30');
    assert.equal(resize.payload.data.infoObj.event.endStr, '2024-01-10T18:00:00+05:30');
    assert.equal(resize.payload.data.infoObj.event.startStr, '2024-01-10T16:00:00+05:30');

    // Locked is not editable: nothing moves and nothing is sent
    const before = (await sent(f.page)).length;
    const locked = await box(f.page, '.fc-event:has-text("Locked")');
    await drag(f.page, { x: locked.x + locked.width / 2, y: locked.y + 10 }, { x: locked.x + locked.width / 2 + 150, y: locked.y + 10 }, 8);
    assert.equal((await sent(f.page)).length, before);
    assert.equal(await f.page.evaluate(() => window.fc.cal.getEventById('locked').startStr), '2024-01-11T11:00:00+05:30');
    assertCleanLoad(f);
  } finally { await f.close(); }
});

test('events added, edited and removed by the server show up, as JSON text or as parsed JSON', async () => {
  const f = await openCalendar('fullcalendar-basic', { timezoneId: KOLKATA });
  try {
    const p = f.page;
    await deliver(p, 'basicCalAdd', JSON.stringify({ id: 'added', title: 'Added', start: '2024-01-12T08:00:00', end: '2024-01-12T09:00:00' }));
    assert.ok((await eventTitles(p)).includes('added'));
    assert.equal(await p.locator('.fc-event:has-text("Added")').count(), 1);
    // the same through the parsed value, which is what a typed server response is
    await deliver(p, 'basicCalAdd', { id: 'parsed', title: 'Parsed', start: '2024-01-12T12:00:00', end: '2024-01-12T13:00:00' });
    assert.ok((await eventTitles(p)).includes('parsed'), 'an event sent as parsed JSON must be added');

    await deliver(p, 'basicCalEdit', JSON.stringify({ id: 'added', title: 'Renamed', start: '2024-01-12T08:30:00', end: '2024-01-12T09:30:00' }));
    assert.equal(await p.locator('.fc-event:has-text("Added")').count(), 0);
    assert.equal(await p.locator('.fc-event:has-text("Renamed")').count(), 1);
    assert.equal(await p.evaluate(() => window.fc.cal.getEventById('added').startStr), '2024-01-12T08:30:00+05:30');
    await deliver(p, 'basicCalEdit', { id: 'parsed', title: 'Parsed again', start: '2024-01-12T12:00:00', end: '2024-01-12T13:00:00' });
    assert.equal(await p.evaluate(() => window.fc.cal.getEventById('parsed').title), 'Parsed again');

    await deliver(p, 'basicCalDelete', JSON.stringify({ id: 'added' }));
    await deliver(p, 'basicCalDelete', { id: 'parsed' });
    assert.deepEqual(await eventTitles(p), ['locked', 'offsite', 'plan', 'sprint', 'standup', 'urgent']);
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

// ------------------------------------------------------------------------------------------------ invalid payloads

test('a refresh that is not usable is ignored and never wipes the events on show', async () => {
  const f = await openCalendar('fullcalendar-malformed', { timezoneId: KOLKATA });
  try {
    const p = f.page;
    const shown = await eventTitles(p);
    assert.ok(shown.length >= 5, 'the valid events of the malformed set are shown: ' + shown);
    for (const bad of ['{not json', '', 'null', 'true', '42', '"text"', null, undefined, 7, true]) {
      await deliver(p, 'malformedCal', bad);
      assert.deepEqual(await eventTitles(p), shown, 'payload ' + JSON.stringify(bad) + ' changed the events');
    }
    // add, edit and delete with garbage are ignored as well
    for (const name of ['malformedCalAdd', 'malformedCalEdit', 'malformedCalDelete']) {
      for (const bad of ['{not json', 'null', '[]', '[{"id":"x"}]', '"x"', 5, null, undefined]) {
        await deliver(p, name, bad);
      }
    }
    // an edit or a delete without an id has nothing to find
    await deliver(p, 'malformedCalEdit', JSON.stringify({ title: 'No id', start: '2024-01-20T09:00:00' }));
    await deliver(p, 'malformedCalDelete', JSON.stringify({ title: 'No id' }));
    assert.deepEqual(await eventTitles(p), shown);
    // ... and the calendar still works: a valid refresh replaces everything
    await deliver(p, 'malformedCal', [{ id: 'fresh', title: 'Fresh', start: '2024-01-22T09:00:00', end: '2024-01-22T10:00:00' }]);
    assert.deepEqual(await eventTitles(p), ['fresh']);
    await deliver(p, 'malformedCal', JSON.stringify([{ id: 'text', title: 'As text', start: '2024-01-23T09:00:00' }]));
    assert.deepEqual(await eventTitles(p), ['text']);
    // an empty answer clears the calendar
    await deliver(p, 'malformedCal', []);
    assert.deepEqual(await eventTitles(p), []);
    assert.deepEqual(f.pageErrors, [], 'a bad payload must be handled in the component, not thrown');
  } finally { await f.close(); }
});

test('events the server should not have sent render safely: no title, no start, reversed, markup, duplicates, unicode', async () => {
  const f = await openCalendar('fullcalendar-malformed', { timezoneId: KOLKATA });
  try {
    const p = f.page;
    const byId = Object.fromEntries((await events(p)).map((e) => [e.id, e]));
    assert.ok(byId.fine);
    assert.ok(byId.untitled, 'an event without a title is still an event');
    assert.equal(byId.untitled.title, '');
    assert.equal(byId.nostart, undefined, 'an event without a start has nowhere to go and is dropped');
    // an end before the start is dropped, the event keeps its start
    assert.equal(byId.reversed.end, null);
    // the title is text, never markup
    assert.equal(byId.markup.title, '<img src=x onerror="window.__injected=1"><b>bold</b>');
    assert.equal(await p.evaluate(() => window.__injected), undefined);
    assert.equal(await p.locator('.fc img, .fc b').count(), 0);
    assert.match(await p.locator('.fc-event:has-text("bold")').first().textContent(), /<img src=x/);
    // duplicates are two events
    assert.equal((await events(p)).filter((e) => e.id === 'dup').length, 2);
    assert.equal(await p.locator('.fc-event:has-text("Duplicate")').count(), 2);
    // unicode survives the server, the event bus and the page
    assert.equal(byId.unicode.title, 'Planung über 日本 🚀');
    assert.equal(await p.locator('.fc-event:has-text("Planung")').first().textContent().then((t) => t.includes('🚀')), true);
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

// ------------------------------------------------------------------------------------------------ date ranges

test('a valid range greys out the days around it, hides the events outside it and refuses a selection there', async () => {
  const f = await openCalendar('fullcalendar-range', { timezoneId: KOLKATA });
  try {
    const p = f.page;
    assertCleanLoad(f);
    const state = await p.evaluate(() => ({
      title: window.fc.cal.view.title,
      // the month grid keeps blank, disabled cells for the days outside the range
      blanks: document.querySelectorAll('.fc-daygrid-day.fc-day-disabled').length,
      enabled: [...document.querySelectorAll('.fc-daygrid-day[data-date]:not(.fc-day-disabled)')].map((e) => e.dataset.date),
      prev: document.querySelector('.fc-prev-button').disabled,
      next: document.querySelector('.fc-next-button').disabled,
      shown: [...document.querySelectorAll('.fc-event')].map((e) => e.textContent.trim()),
      all: window.fc.cal.getEvents().map((e) => e.id),
    }));
    // 8 to 24 January are inside: the end of the valid range is exclusive
    assert.equal(state.enabled[0], '2024-01-08');
    assert.equal(state.enabled[state.enabled.length - 1], '2024-01-24');
    assert.equal(state.enabled.length, 17);
    assert.equal(state.blanks, 42 - 17, 'the other cells of the six week grid are disabled');
    assert.ok(state.prev && state.next, 'there is no month to navigate to inside the range');
    // the server sent all three events, only the one inside the range is on show
    assert.deepEqual(state.all.sort(), ['after', 'before', 'inside']);
    assert.equal(state.shown.length, 1);
    assert.match(state.shown[0], /Inside/);

    const cell = (d) => box(p, `.fc-daygrid-day[data-date="${d}"]`);
    const centre = (b) => ({ x: b.x + b.width / 2, y: b.y + b.height / 2 });
    // inside: two days
    await drag(p, centre(await cell('2024-01-15')), centre(await cell('2024-01-16')), 4);
    let calls = await sent(p);
    assert.equal(calls.length, 1);
    assert.equal(calls[0].payload.data.infoObj.startStr, '2024-01-15');
    assert.equal(calls[0].payload.data.infoObj.endStr, '2024-01-17');
    assert.equal(calls[0].payload.data.infoObj.allDay, true);
    // across the edge, and entirely outside: refused, nothing is sent
    const blanks = p.locator('.fc-daygrid-day.fc-day-disabled');
    const blank = async (i) => centre(await blanks.nth(i).boundingBox());
    await drag(p, centre(await cell('2024-01-23')), await blank((await blanks.count()) - 1), 4);
    await drag(p, await blank(0), await blank(2), 4);
    calls = await sent(p);
    assert.equal(calls.length, 1, 'a selection outside the valid range must not reach the server');
  } finally { await f.close(); }
});

// ------------------------------------------------------------------------------------------------ time zones

// the clock stands at 03:00 UTC on 10 January 2024: it is already the 10th in UTC, Kolkata and Tokyo and still the 9th in New York
const CLOCK = '2024-01-10T03:00:00Z';

async function zone(name, clock = CLOCK) {
  const f = await openCalendar(name, { clock, timezoneId: KOLKATA });
  const p = f.page;
  const read = await p.evaluate(() => {
    const info = (id) => { const e = window.fc.cal.getEventById(id); return { instant: e.start.toISOString(), start: e.startStr, end: e.endStr }; };
    return {
      option: window.fc.cal.getOption('timeZone'),
      plugins: window.fc.cmp.calendarOptionsOriginal.plugins.map((x) => x && x.name),
      today: document.querySelector('.fc-day-today')?.dataset.date,
      noon: info('noon'), late: info('late'),
      labels: [...document.querySelectorAll('.fc-event')].map((e) => e.querySelector('.fc-event-time')?.textContent),
    };
  });
  const col = await box(p, '.fc-timegrid-col[data-date="2024-01-11"]');
  const s13 = await box(p, '.fc-timegrid-slot-lane[data-time="13:00:00"]');
  const x = col.x + col.width / 2;
  await drag(p, { x, y: s13.y + 2 }, { x, y: s13.y + 30 }, 5);
  const select = (await sent(p)).map((c) => c.payload.data.infoObj)[0];
  return { f, read, select };
}

test('UTC: events and selections are in UTC', async () => {
  const { f, read, select } = await zone('fullcalendar-zone-utc');
  try {
    assertCleanLoad(f);
    assert.equal(read.option, 'UTC');
    assert.equal(read.noon.start, '2024-01-10T12:00:00Z');
    assert.equal(read.noon.instant, '2024-01-10T12:00:00.000Z');
    assert.equal(read.today, '2024-01-10');
    assert.match(select.startStr, /^2024-01-11T13:00:00Z$/);
  } finally { await f.close(); }
});

test('local: the zone of the browser, and an event keeps the wall time the server sent', async () => {
  const { f, read, select } = await zone('fullcalendar-zone-local');
  try {
    assertCleanLoad(f);
    assert.equal(read.option, 'local');
    assert.equal(read.noon.start, '2024-01-10T12:00:00+05:30');
    assert.equal(read.noon.instant, '2024-01-10T06:30:00.000Z');
    assert.equal(read.late.end, '2024-01-11T00:30:00+05:30', 'an event across midnight ends on the next day');
    assert.equal(read.today, '2024-01-10');
    assert.equal(select.startStr, '2024-01-11T13:00:00+05:30');
  } finally { await f.close(); }
});

test('a named zone without a named time zone plugin falls back to UTC, which is why the plugin must be added', async () => {
  const { f, read, select } = await zone('fullcalendar-zone-bare');
  try {
    assert.equal(read.option, 'America/New_York');
    assert.ok(!read.plugins.some((n) => /moment-timezone|luxon/.test(n)), 'the fixture must not carry a zone plugin: ' + read.plugins);
    // FullCalendar does not know New York: no offset, UTC instants, and it is the 10th although it is the 9th in New York
    assert.equal(read.noon.start, '2024-01-10T12:00:00');
    assert.equal(read.noon.instant, '2024-01-10T12:00:00.000Z');
    assert.equal(read.today, '2024-01-10');
    assert.equal(select.startStr, '2024-01-11T13:00:00');
  } finally { await f.close(); }
});

test('a named zone with the Moment Timezone plugin: offsets, the current day and daylight saving follow New York', async () => {
  const { f, read, select } = await zone('fullcalendar-zone-moment');
  try {
    assertCleanLoad(f);
    assert.ok(read.plugins.some((n) => /moment-timezone/.test(n)), read.plugins);
    assert.equal(read.option, 'America/New_York');
    assert.equal(read.noon.start, '2024-01-10T12:00:00-05:00');
    assert.equal(read.noon.end, '2024-01-10T13:00:00-05:00');
    assert.equal(read.noon.instant, '2024-01-10T17:00:00.000Z');
    assert.equal(read.late.instant, '2024-01-11T04:30:00.000Z');
    assert.equal(read.today, '2024-01-09', 'at 03:00 UTC it is still the 9th in New York');
    assert.equal(select.startStr, '2024-01-11T13:00:00-05:00');
    assert.equal(select.endStr, '2024-01-11T14:00:00-05:00');
    // the displayed wall time of a floating event is the same in every zone
    assert.equal(read.labels[0], '12:00 - 1:00');
    // summer time: the same wall time is an hour earlier in UTC
    const summer = await f.page.evaluate(() => { const e = window.fc.cal.addEvent({ id: 'summer', title: 'Summer', start: '2024-07-10T12:00:00' }); return [e.startStr, e.start.toISOString()]; });
    assert.deepEqual(summer, ['2024-07-10T12:00:00-04:00', '2024-07-10T16:00:00.000Z']);
  } finally { await f.close(); }
});

test('a named zone with the Luxon 2 plugin: Tokyo has no daylight saving and runs nine hours ahead', async () => {
  const { f, read, select } = await zone('fullcalendar-zone-luxon');
  try {
    assertCleanLoad(f);
    assert.ok(read.plugins.some((n) => /luxon2/.test(n)), read.plugins);
    assert.equal(read.option, 'Asia/Tokyo');
    assert.equal(read.noon.start, '2024-01-10T12:00:00+09:00');
    assert.equal(read.noon.instant, '2024-01-10T03:00:00.000Z');
    assert.equal(read.today, '2024-01-10');
    assert.equal(select.startStr, '2024-01-11T13:00:00+09:00');
  } finally { await f.close(); }
});

// ------------------------------------------------------------------------------------------------ reconfiguration

const RECONFIGURE = 'reconfigureCalOptions';
const push = (f, name) => f.page.evaluate((n) => window.fc.answers.pushes[n].data.reconfigureCalOptions, name);
const firstCell = (page) => page.evaluate(() => document.querySelector('.fc-daygrid-day').dataset.date);
const columns = (page) => page.evaluate(() => [...document.querySelectorAll('.fc-col-header-cell')].map((e) => e.textContent.trim()));

test('options the server pushes when the calendar loaded are applied, and the compiled in options survive', async () => {
  const f = await openCalendar('fullcalendar-reconfigure', { timezoneId: KOLKATA, waitForOptions: true });
  try {
    assertCleanLoad(f);
    const p = f.page;
    // compiled in: Sunday first; pushed by the server on load: Monday first
    assert.equal(await p.evaluate(() => window.fc.cmp.calendarOptionsOriginal.firstDay), 0);
    assert.equal(await p.evaluate(() => window.fc.cal.getOption('firstDay')), 1);
    assert.equal(await firstCell(p), '2024-01-01');
    assert.equal((await columns(p))[0], 'Mon');
    // the plugins and the select handler of the component are still what the calendar runs with
    assert.equal(await p.evaluate(() => typeof window.fc.cal.getOption('select')), 'function');
    assert.equal(await p.evaluate(() => window.fc.cal.getOption('plugins').length), 4);
    assert.equal(await p.evaluate(() => window.fc.cal.view.type), 'dayGridMonth');
  } finally { await f.close(); }
});

test('options pushed after the calendar rendered change it: first day, weekends, hidden days, locale, zone and valid range', async () => {
  const f = await openCalendar('fullcalendar-reconfigure', { timezoneId: KOLKATA, waitForOptions: true, clock: '2024-01-10T16:00:00Z' });
  try {
    const p = f.page;
    const before = await eventTitles(p);

    await deliver(p, RECONFIGURE, await push(f, 'firstDay'));
    assert.equal(await firstCell(p), '2023-12-27', 'the week now starts on Wednesday');
    assert.equal((await columns(p))[0], 'Wed');

    await deliver(p, RECONFIGURE, await push(f, 'noWeekends'));
    assert.equal((await columns(p)).length, 5);
    assert.ok(!(await columns(p)).includes('Sat'));
    await deliver(p, RECONFIGURE, { weekends: true });
    assert.equal((await columns(p)).length, 7);

    await deliver(p, RECONFIGURE, await push(f, 'hiddenDays'));
    assert.equal((await columns(p)).length, 5);
    await deliver(p, RECONFIGURE, { hiddenDays: [] });
    assert.equal((await columns(p)).length, 7);

    await deliver(p, RECONFIGURE, await push(f, 'german'));
    assert.equal(await p.evaluate(() => window.fc.cal.getOption('locale')), 'de');
    assert.match((await columns(p))[0], /^Mo/);
    assert.equal(await firstCell(p), '2024-01-01');

    // the zone: the clock is 21:30 on the 10th in Kolkata and 01:00 on the 11th in Tokyo
    assert.equal(await p.evaluate(() => document.querySelector('.fc-day-today').dataset.date), '2024-01-10');
    await deliver(p, RECONFIGURE, await push(f, 'tokyo'));
    assert.equal(await p.evaluate(() => window.fc.cal.getOption('timeZone')), 'Asia/Tokyo');
    assert.equal(await p.evaluate(() => document.querySelector('.fc-day-today').dataset.date), '2024-01-11');
    // the events were parsed in the old zone and keep their instant: 09:00 in Kolkata is 12:30 in Tokyo ...
    assert.equal(await p.evaluate(() => window.fc.cal.getEventById('one').startStr), '2024-01-10T12:30:00+09:00');
    // ... a server that moves the zone has to send the events again to get its wall times back
    await deliver(p, 'reconfigureCal', await p.evaluate(() => window.fc.answers.events.data.reconfigureCal));
    assert.equal(await p.evaluate(() => window.fc.cal.getEventById('one').startStr), '2024-01-10T09:00:00+09:00');

    await deliver(p, RECONFIGURE, await push(f, 'validRange'));
    const enabled = await p.evaluate(() => [...document.querySelectorAll('.fc-daygrid-day[data-date]:not(.fc-day-disabled)')].map((e) => e.dataset.date));
    assert.deepEqual([enabled[0], enabled[enabled.length - 1], enabled.length], ['2024-01-08', '2024-01-14', 7], 'only the days of the new range are left');

    // events are not touched by any of it
    assert.deepEqual(await eventTitles(p), before);
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

test('a push can arrive as JSON text, an empty push changes nothing, an unusable one is ignored, and the handlers keep working', async () => {
  const f = await openCalendar('fullcalendar-reconfigure', { timezoneId: KOLKATA, waitForOptions: true });
  try {
    const p = f.page;
    await deliver(p, RECONFIGURE, JSON.stringify({ firstDay: 4 }));
    assert.equal(await p.evaluate(() => window.fc.cal.getOption('firstDay')), 4);

    const snapshot = () => p.evaluate(() => JSON.stringify({ first: window.fc.cal.getOption('firstDay'), view: window.fc.cal.view.type, plugins: window.fc.cal.getOption('plugins').length, tz: window.fc.cal.getOption('timeZone') }));
    const stable = await snapshot();
    await deliver(p, RECONFIGURE, await push(f, 'empty'));
    assert.equal(await snapshot(), stable);
    for (const bad of ['{not json', '[1,2]', 'null', '"text"', 5, true, null, undefined]) {
      await deliver(p, RECONFIGURE, bad);
      assert.equal(await snapshot(), stable, 'push ' + JSON.stringify(bad) + ' changed the calendar');
    }
    assert.deepEqual(f.pageErrors, []);

    // after all of that, selecting still reaches the server
    const a = await box(p, '.fc-daygrid-day[data-date="2024-01-15"]');
    const b = await box(p, '.fc-daygrid-day[data-date="2024-01-16"]');
    await drag(p, { x: a.x + a.width / 2, y: a.y + a.height / 2 }, { x: b.x + b.width / 2, y: b.y + b.height / 2 }, 4);
    const calls = await sent(p);
    assert.equal(calls.length, 1);
    assert.equal(calls[0].payload.data.infoObj.startStr, '2024-01-15');
  } finally { await f.close(); }
});
