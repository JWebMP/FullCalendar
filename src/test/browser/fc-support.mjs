/*
 * Support for the FullCalendar browser specs.
 *
 * The page the Java fixture test writes holds the plugin's generated Angular component: the <full-calendar> element, the
 * TypeScript class and what the server answered when the calendar asked for its events and options. A plain browser page
 * has no Angular, so this file compiles the generated class with the TypeScript compiler of the generated application and
 * mounts it on the FullCalendar global builds with stand-ins for exactly three things:
 *   - the Angular wrapper (@fullcalendar/angular): creates the calendar from the component's options, hands out its API
 *     through the ViewChild and applies a changed calendarOptions object with resetOptions, as the wrapper does;
 *   - dependency injection and the event bus: records what the component sends and delivers what the server answered, and
 *     serialises every message the way the real EventBusService does (JSON.stringify) so that a payload that cannot be
 *     sent fails here;
 *   - the decorators, uuid and rxjs, which do nothing the component's behaviour depends on.
 * Everything else, the options, the handlers, the listeners and the event handling, is the generated code.
 */
import path from 'node:path';
import { pathToFileURL } from 'node:url';

const { openFixture } = await import(process.env.JWEBMP_BROWSER_HARNESS);

let tsModule;
async function typescript(nodeModules) {
  if (!tsModule) {
    tsModule = (await import(pathToFileURL(path.join(nodeModules, 'typescript', 'lib', 'typescript.js')).href)).default;
  }
  return tsModule;
}

/** Runs in the page: mounts the compiled component and exposes it as window.fc. */
function RUNTIME(js) {
  const answers = JSON.parse(document.getElementById('server-answers').textContent);
  // an Angular application imports the plugins it uses; the global builds would register every loaded plugin by themselves,
  // so only the plugins of the options may count (the built-in event sources of the core stay)
  FullCalendar.globalPlugins.splice(0, FullCalendar.globalPlugins.length, ...FullCalendar.globalPlugins.filter((p) => !String(p.name).startsWith('@fullcalendar/')));
  const sent = [];
  const delivered = {};
  const listeners = {};
  const uncaught = [];
  let ids = 0;

  const bus = {
    listen(name, id) {
      return {
        subscribe(observer) {
          (listeners[name] ??= {})[id] = observer;
          return { unsubscribe() { delete listeners[name]?.[id]; } };
        }
      };
    },
    unregisterListener(name, id) { delete listeners[name]?.[id]; },
    send(action, data, eventType, event) {
      // what EventBusService.sendMessageNow serialises
      const news = { data: { ...data }, action };
      news.data.eventType = eventType;
      if (event) news.event = JSON.stringify(event);
      const body = JSON.stringify(news);
      sent.push({ action, eventType, body, payload: JSON.parse(body) });
      if (action === answers.listener + 'Options') {
        const d = answers.options?.data?.[action];
        if (d !== undefined) setTimeout(() => api.deliver(action, d), 0);
      } else if (action === answers.listener) {
        const d = answers.events?.data?.[action];
        if (d !== undefined) setTimeout(() => api.deliver(action, d), 0);
      }
    }
  };

  const modules = {
    '@angular/core': {
      Component: () => (c) => c, ViewChild: () => () => {}, inject: () => bus,
      ChangeDetectionStrategy: { Eager: 0 }, OnDestroy: {}, AfterViewInit: {}
    },
    '@angular/common': { CommonModule: {} },
    '@fullcalendar/angular': { FullCalendarModule: {}, FullCalendarComponent: class {} },
    '@fullcalendar/core': {},
    '@fullcalendar/interaction': { default: FullCalendar.Interaction?.default },
    '@fullcalendar/daygrid': { default: FullCalendar.DayGrid?.default },
    '@fullcalendar/timegrid': { default: FullCalendar.TimeGrid?.default },
    '@fullcalendar/list': { default: FullCalendar.List?.default },
    '@fullcalendar/bootstrap5': { default: FullCalendar.Bootstrap5?.default },
    '@fullcalendar/moment-timezone': { default: FullCalendar.MomentTimezone?.default },
    '@fullcalendar/luxon2': { default: FullCalendar.Luxon2?.default },
    // FullCalendar Premium: not loaded, the fixtures must not depend on a licensed package
    '@fullcalendar/scrollgrid': { default: undefined },
    rxjs: { bufferTime() {}, Subscription: class {} },
    uuid: { v4: () => 'id-' + (++ids) }
  };
  const req = (name) => {
    if (/EventBusService$/.test(name)) return { EventBusService: class {} };
    if (/DynamicData$/.test(name)) return { DynamicData: class {} };
    if (!(name in modules)) throw new Error('the generated component imports ' + name + ', which the fixture does not provide');
    // __esModule: the default imports of the plugins are the plugin objects, as a bundler resolves them
    return { __esModule: true, ...modules[name] };
  };

  const mod = { exports: {} };
  new Function('require', 'exports', 'module', js)(req, mod.exports, mod);
  const Component = Object.values(mod.exports).find((v) => typeof v === 'function');
  const cmp = new Component();
  const host = document.querySelector('full-calendar');
  const cal = new FullCalendar.Calendar(host, cmp.calendarOptions);
  cmp.calendarComponent = { getApi: () => cal };
  let last = cmp.calendarOptions;
  const api = {
    cmp, cal, bus, sent, delivered, listeners, uncaught, answers,
    /** The wrapper's change detection: a new calendarOptions object is applied with resetOptions. */
    check() {
      const now = cmp.calendarOptions;
      if (now === last) return;
      const keys = new Set([...Object.keys(now), ...Object.keys(last)]);
      const changed = [...keys].filter((k) => now[k] !== last[k]);
      last = now;
      cal.resetOptions(now, changed);
    },
    /** What the websocket does: hands a server answer to every listener of an address, then runs change detection. */
    deliver(name, data) {
      delivered[name] = (delivered[name] ?? 0) + 1;
      for (const observer of Object.values(listeners[name] ?? {})) {
        try { observer.next(data); } catch (e) {
          // RxJS reports an error thrown by a subscriber asynchronously, the subscription stays alive
          uncaught.push(String(e && e.message || e));
          setTimeout(() => { throw e; }, 0);
        }
      }
      api.check();
    }
  };
  window.fc = api;
  cal.render();
  cmp.ngAfterViewInit();
  return { className: Component.name, listener: answers.listener };
}

/** Opens a fixture, mounts the generated component and waits until the server answers have been applied. */
export async function openCalendar(name, { clock, timezoneId = 'Asia/Kolkata', waitForOptions = false } = {}) {
  const f = await openFixture(process.env.PLUGIN_DIR, name, {
    jwScript: false,
    contextOptions: { timezoneId, viewport: { width: 1280, height: 1500 } }
  });
  const ts = await typescript(f.site.nodeModules);
  const source = await f.page.evaluate(() => document.getElementById('component-ts').textContent);
  const js = ts.transpileModule(source, {
    compilerOptions: { module: ts.ModuleKind.CommonJS, target: ts.ScriptTarget.ES2022, experimentalDecorators: true, useDefineForClassFields: false },
    reportDiagnostics: true
  });
  const syntax = (js.diagnostics ?? []).map((d) => ts.flattenDiagnosticMessageText(d.messageText, '\n'));
  if (syntax.length) throw new Error('the generated component does not compile:\n' + syntax.join('\n'));
  if (clock) await f.page.clock.install({ time: new Date(clock) });
  f.mounted = await f.page.evaluate(RUNTIME, js.outputText);
  await f.page.waitForFunction((wanted) => window.fc.delivered[wanted.events] >= 1 && (!wanted.options || window.fc.delivered[wanted.options] >= 1),
    { events: f.mounted.listener, options: waitForOptions ? f.mounted.listener + 'Options' : null });
  await f.page.waitForTimeout(50);
  return f;
}

/** The titles and ids of the events the calendar holds. */
export const events = (page) => page.evaluate(() => window.fc.cal.getEvents().map((e) => ({ id: e.id, title: e.title, start: e.start && e.start.toISOString(), end: e.end && e.end.toISOString(), allDay: e.allDay, startStr: e.startStr })));

/** What the component sent to the server, other than its two start-up requests. */
export const interactions = (page) => page.evaluate(() => window.fc.sent.filter((s) => s.action === 'ajax').map((s) => ({ eventType: s.eventType, payload: s.payload })));
