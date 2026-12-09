package com.jwebmp.plugins.fullcalendar;

import com.guicedee.client.services.websocket.IGuicedWebSocket;
import com.jwebmp.core.base.ajax.AjaxCall;
import com.jwebmp.core.base.ajax.AjaxResponse;
import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.base.angular.implementations.WebSocketAbstractCallReceiver;
import com.jwebmp.plugins.fullcalendar.events.FullCalendarDateClickEvent;
import com.jwebmp.plugins.fullcalendar.events.FullCalendarDateClickEventInfo;
import com.jwebmp.plugins.fullcalendar.events.FullCalendarEventClickEvent;
import com.jwebmp.plugins.fullcalendar.events.FullCalendarEventDropEvent;
import com.jwebmp.plugins.fullcalendar.events.FullCalendarEventInfo;
import com.jwebmp.plugins.fullcalendar.events.FullCalendarEventResizeEvent;
import com.jwebmp.plugins.fullcalendar.events.FullCalendarSelectEvent;
import com.jwebmp.plugins.fullcalendar.events.FullCalendarSelectEventInfo;
import com.jwebmp.plugins.fullcalendar.options.FullCalendarEvent;
import com.jwebmp.plugins.fullcalendar.options.FullCalendarEventsList;
import com.jwebmp.plugins.fullcalendar.options.FullCalendarOptions;
import com.jwebmp.plugins.fullcalendar.options.FullCalendarVisibleRange;
import com.jwebmp.plugins.fullcalendar.options.enumerations.FullCalendarPlugins;
import com.jwebmp.plugins.fullcalendar.options.resources.FullCalendarResourceItem;
import com.jwebmp.testing.BrowserFixture;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Writes the pages the headless-browser spec in {@code src/test/browser} drives in Chrome (run it with
 * {@code node ../../testlib/browser/run.mjs .} after this test).
 * <p>
 * The generated Angular component is the plugin's real output: its {@code <full-calendar>} element and its TypeScript
 * class come from {@link FullCalendar}, and the events and options the page serves come from the server side websocket
 * receivers the plugin registers. The Angular runtime itself is not available to a plain browser page, so the spec
 * compiles the generated class and mounts it on the FullCalendar global builds with a stand-in for the Angular wrapper,
 * the dependency injection and the event bus; the packages are the ones the configurator declares with
 * {@code @TsDependency}.
 */
class FullCalendarBrowserFixtureTest {

    /** FullCalendar Premium packages the Apache-2.0 plugin lists but the fixtures must not load. */
    private static final Set<String> PREMIUM = Set.of("@fullcalendar/adaptive", "@fullcalendar/scrollgrid");

    /** The Angular wrapper needs the Angular runtime, which the fixtures replace. */
    private static final Set<String> NOT_RUNNABLE = Set.of("@fullcalendar/angular");

    private static Map<String, String> dependencies() throws Exception {
        Map<String, String> deps = new TreeMap<>();
        for (TsDependency d : FullCalendarPageConfigurator.class.getAnnotationsByType(TsDependency.class)) {
            if (!PREMIUM.contains(d.value()) && !NOT_RUNNABLE.contains(d.value())) {
                deps.put(d.value(), d.version());
            }
        }
        assertTrue(deps.containsKey("@fullcalendar/core"), "the configurator no longer declares the FullCalendar core package");
        // peer dependencies of the declared time zone plugins, which npm installs next to them in an application
        deps.put("moment", "^2.29.1");
        deps.put("moment-timezone", "^0.5.40");
        deps.put("luxon", "^2.0.0");
        // the TypeScript compiler of the generated application compiles the component class in the spec
        String typescript = FullCalendarTestSupport.packageJson().path("devDependencies").path("typescript").asString("");
        if (typescript.isEmpty()) {
            typescript = FullCalendarTestSupport.packageJson().path("dependencies").path("typescript").asString("");
        }
        assertFalse(typescript.isEmpty(), "the generated package.json has no typescript");
        deps.put("typescript", typescript);
        return deps;
    }

    /** The scripts a page loads: the global builds of the declared packages, in dependency order. */
    private static String scripts(boolean zones, boolean locales) {
        StringBuilder head = new StringBuilder("<meta charset=\"utf-8\">\n<link rel=\"icon\" href=\"data:,\">\n");
        String[] bundles = {
                "@fullcalendar/core/index.global.min.js",
                locales ? "@fullcalendar/core/locales-all.global.min.js" : null,
                "@fullcalendar/daygrid/index.global.min.js",
                "@fullcalendar/timegrid/index.global.min.js",
                "@fullcalendar/list/index.global.min.js",
                "@fullcalendar/interaction/index.global.min.js",
                zones ? "moment/min/moment.min.js" : null,
                zones ? "moment-timezone/builds/moment-timezone-with-data.min.js" : null,
                zones ? "@fullcalendar/moment-timezone/index.global.min.js" : null,
                zones ? "luxon/build/global/luxon.min.js" : null,
                zones ? "@fullcalendar/luxon2/index.global.min.js" : null,
        };
        for (String b : bundles) {
            if (b != null) {
                head.append("<script src=\"/node_modules/").append(b).append("\"></script>\n");
            }
        }
        return head.toString();
    }

    /** What the server answers the calendar when it asks for its events (and its options). */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static String serverAnswer(FullCalendar<?> calendar, String listener) {
        AjaxCall<?> call = new AjaxCall<>();
        call.setClassName(calendar.getClass().getName());
        call.getUnknownFields().put("listenerName", listener);
        var receiver = IGuicedWebSocket.getMessagesListeners().get(listener);
        assertNotNull(receiver, listener + " has no receiver");
        AjaxResponse<?> response = (AjaxResponse<?>) ((WebSocketAbstractCallReceiver) receiver)
                .action(call, new AjaxResponse<>())
                .await()
                .indefinitely();
        return response == null ? "null" : response.toString();
    }

    private static String push(FullCalendar<?> calendar, FullCalendarOptions<?> options) {
        AjaxResponse<?> response = new AjaxResponse<>();
        response.addDataResponse(calendar.getListenerNameOnLoadOptions(), options);
        return response.toString();
    }

    static String json(String s) {
        return s.replace("</", "<\\/");
    }

    private static void write(String name, FullCalendar<?> calendar, Map<String, FullCalendarOptions<?>> pushes,
                              boolean zones, boolean locales) throws Exception {
        String element = FullCalendarTestSupport.renderHtml(calendar);
        String ts = FullCalendarTestSupport.renderTs(calendar);
        assertTrue(element.startsWith("<full-calendar"), element);
        assertFalse(ts.contains("</script"), "the component can not be embedded in a page");
        StringBuilder answers = new StringBuilder("{\"events\":")
                .append(serverAnswer(calendar, calendar.getListenerName()))
                .append(",\"options\":")
                .append(serverAnswer(calendar, calendar.getListenerNameOnLoadOptions()))
                .append(",\"pushes\":{");
        boolean first = true;
        for (var e : pushes.entrySet()) {
            answers.append(first ? "" : ",").append('"').append(e.getKey()).append("\":").append(push(calendar, e.getValue()));
            first = false;
        }
        answers.append("},\"listener\":\"").append(calendar.getListenerName()).append("\"}");
        String html = "<!DOCTYPE html>\n<html><head>\n" + scripts(zones, locales) + "</head><body>\n"
                + "<div id=\"host\">" + element + "</div>\n"
                + "<script type=\"text/plain\" id=\"component-ts\">" + ts + "</script>\n"
                + "<script type=\"application/json\" id=\"server-answers\">" + json(answers.toString()) + "</script>\n"
                + "</body></html>\n";
        BrowserFixture.write(name, html, dependencies());
    }

    // ----------------------------------------------------------------------------------------------- handlers

    /** Select handler of the fixtures. */
    public static class Select extends FullCalendarSelectEvent {
        @Override
        public void onSelect(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarSelectEventInfo selectEvent) {}
    }

    /** Date click handler of the fixtures. */
    public static class DateClick extends FullCalendarDateClickEvent {
        @Override
        public void onDateClick(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarDateClickEventInfo dateClick) {}
    }

    /** Event click handler of the fixtures. */
    public static class EventClick extends FullCalendarEventClickEvent {
        @Override
        public void onEventClick(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarEventInfo selectEvent) {}
    }

    /** Event drop handler of the fixtures. */
    public static class EventDrop extends FullCalendarEventDropEvent {
        @Override
        public void onEventDrop(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarResourceItem oldResource,
                                FullCalendarResourceItem newResource, FullCalendarEventInfo oldEvent,
                                FullCalendarEventInfo newEvent) {}
    }

    /** Event resize handler of the fixtures. */
    public static class EventResize extends FullCalendarEventResizeEvent {
        @Override
        public void onEventResize(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarEventInfo oldEvent,
                                  FullCalendarEventInfo selectEvent) {}
    }

    private static FullCalendarEvent<?> event(String id, String title, LocalDateTime start, LocalDateTime end) {
        return new FullCalendarEvent<>().setId(id).setTitle(title).setStart(start).setEnd(end);
    }

    private static void interactive(FullCalendar<?> calendar) {
        calendar.setSelectEvent(new Select());
        calendar.setDateClickEvent(new DateClick());
        calendar.setEventClickEvent(new EventClick());
        calendar.setEventDropEvent(new EventDrop());
        calendar.setEventResizeEvent(new EventResize());
    }

    // ----------------------------------------------------------------------------------------------- calendars

    /** A week view with every kind of event and every interaction handler. */
    @NgComponent("basic-calendar")
    public static class BasicCalendar extends FullCalendar<BasicCalendar> {
        public BasicCalendar() {
            super("basicCal");
            getOptions().setInitialView("timeGridWeek").setInitialDate(LocalDate.of(2024, 1, 10)).setFirstDay(1)
                    .setSelectable(true).setEditable(true)
                    .addPlugin(FullCalendarPlugins.dayGridPlugin)
                    .addPlugin(FullCalendarPlugins.timeGridPlugin)
                    .addPlugin(FullCalendarPlugins.listPlugin)
                    .addPlugin(FullCalendarPlugins.interactionPlugin);
            interactive(this);
        }

        @Override
        public FullCalendarEventsList getInitialEvents() {
            FullCalendarEventsList list = new FullCalendarEventsList();
            list.getEvents().add(event("plan", "Planning", LocalDateTime.of(2024, 1, 10, 9, 0), LocalDateTime.of(2024, 1, 10, 10, 30)));
            list.getEvents().add(new FullCalendarEvent<>().setId("offsite").setTitle("Offsite").setAllDay(true)
                    .setStart(LocalDateTime.of(2024, 1, 11, 0, 0)));
            list.getEvents().add(event("sprint", "Sprint", LocalDateTime.of(2024, 1, 12, 0, 0), LocalDateTime.of(2024, 1, 15, 0, 0)).setAllDay(true));
            list.getEvents().add(new FullCalendarEvent<>().setId("standup").setTitle("Standup")
                    .setStart(LocalDateTime.of(2024, 1, 10, 14, 0)));
            list.getEvents().add(event("urgent", "Urgent", LocalDateTime.of(2024, 1, 10, 16, 0), LocalDateTime.of(2024, 1, 10, 17, 0))
                    .setColor("rgb(200, 0, 0)").setTextColor("rgb(255, 255, 255)")
                    .setClassNames(List.of("fixture-urgent")));
            list.getEvents().add(event("locked", "Locked", LocalDateTime.of(2024, 1, 11, 11, 0), LocalDateTime.of(2024, 1, 11, 12, 0))
                    .setEditable(false));
            return list;
        }
    }

    /** A month view that is restricted to a valid range. */
    @NgComponent("range-calendar")
    public static class RangeCalendar extends FullCalendar<RangeCalendar> {
        public RangeCalendar() {
            super("rangeCal");
            getOptions().setInitialView("dayGridMonth").setInitialDate(LocalDate.of(2024, 1, 10)).setFirstDay(1)
                    .setValidRange(new FullCalendarVisibleRange(LocalDate.of(2024, 1, 8), LocalDate.of(2024, 1, 25)))
                    .setSelectable(true).setEditable(true)
                    .addPlugin(FullCalendarPlugins.dayGridPlugin)
                    .addPlugin(FullCalendarPlugins.interactionPlugin);
            interactive(this);
        }

        @Override
        public FullCalendarEventsList getInitialEvents() {
            FullCalendarEventsList list = new FullCalendarEventsList();
            list.getEvents().add(event("inside", "Inside", LocalDateTime.of(2024, 1, 15, 9, 0), LocalDateTime.of(2024, 1, 15, 10, 0)));
            list.getEvents().add(event("before", "Before", LocalDateTime.of(2024, 1, 3, 9, 0), LocalDateTime.of(2024, 1, 3, 10, 0)));
            list.getEvents().add(event("after", "After", LocalDateTime.of(2024, 1, 29, 9, 0), LocalDateTime.of(2024, 1, 29, 10, 0)));
            return list;
        }
    }

    /** A week view of one time zone: the same two events whichever the zone and the plugin. */
    public abstract static class ZoneCalendar<J extends ZoneCalendar<J>> extends FullCalendar<J> {
        protected ZoneCalendar(String id, String zone, FullCalendarPlugins zonePlugin) {
            super(id);
            getOptions().setInitialView("timeGridWeek").setInitialDate(LocalDate.of(2024, 1, 10)).setTimeZone(zone)
                    .setSelectable(true)
                    .addPlugin(FullCalendarPlugins.dayGridPlugin)
                    .addPlugin(FullCalendarPlugins.timeGridPlugin)
                    .addPlugin(FullCalendarPlugins.interactionPlugin);
            if (zonePlugin != null) {
                getOptions().addPlugin(zonePlugin);
            }
            setSelectEvent(new Select());
        }

        @Override
        public FullCalendarEventsList getInitialEvents() {
            FullCalendarEventsList list = new FullCalendarEventsList();
            list.getEvents().add(event("noon", "Noon", LocalDateTime.of(2024, 1, 10, 12, 0), LocalDateTime.of(2024, 1, 10, 13, 0)));
            list.getEvents().add(event("late", "Late", LocalDateTime.of(2024, 1, 10, 23, 30), LocalDateTime.of(2024, 1, 11, 0, 30)));
            return list;
        }
    }

    /** UTC. */
    @NgComponent("zone-utc")
    public static class ZoneUtc extends ZoneCalendar<ZoneUtc> {
        public ZoneUtc() {
            super("zoneUtc", "UTC", null);
        }
    }

    /** The browser's own time zone. */
    @NgComponent("zone-local")
    public static class ZoneLocal extends ZoneCalendar<ZoneLocal> {
        public ZoneLocal() {
            super("zoneLocal", "local", null);
        }
    }

    /** A named zone without a named time zone plugin. */
    @NgComponent("zone-named-bare")
    public static class ZoneNamedBare extends ZoneCalendar<ZoneNamedBare> {
        public ZoneNamedBare() {
            super("zoneNamedBare", "America/New_York", null);
        }
    }

    /** A named zone with the Moment Timezone plugin. */
    @NgComponent("zone-moment")
    public static class ZoneMoment extends ZoneCalendar<ZoneMoment> {
        public ZoneMoment() {
            super("zoneMoment", "America/New_York", FullCalendarPlugins.momentTimezonePlugin);
        }
    }

    /** A named zone with the Luxon 2 plugin. */
    @NgComponent("zone-luxon")
    public static class ZoneLuxon extends ZoneCalendar<ZoneLuxon> {
        public ZoneLuxon() {
            super("zoneLuxon", "Asia/Tokyo", FullCalendarPlugins.luxon2Plugin);
        }
    }

    /** A calendar the server reconfigures after it rendered. */
    @NgComponent("reconfigure-calendar")
    public static class ReconfigureCalendar extends FullCalendar<ReconfigureCalendar> {
        public ReconfigureCalendar() {
            super("reconfigureCal");
            getOptions().setInitialView("dayGridMonth").setInitialDate(LocalDate.of(2024, 1, 10)).setFirstDay(0)
                    .addPlugin(FullCalendarPlugins.dayGridPlugin)
                    .addPlugin(FullCalendarPlugins.timeGridPlugin)
                    .addPlugin(FullCalendarPlugins.interactionPlugin)
                    .addPlugin(FullCalendarPlugins.momentTimezonePlugin);
            setSelectEvent(new Select());
        }

        @Override
        public FullCalendarEventsList getInitialEvents() {
            FullCalendarEventsList list = new FullCalendarEventsList();
            list.getEvents().add(event("one", "One", LocalDateTime.of(2024, 1, 10, 9, 0), LocalDateTime.of(2024, 1, 10, 10, 0)));
            list.getEvents().add(event("weekend", "Weekend", LocalDateTime.of(2024, 1, 13, 9, 0), LocalDateTime.of(2024, 1, 13, 10, 0)));
            return list;
        }

        /** Options that the server pushes as soon as the calendar loaded. */
        @Override
        public FullCalendarOptions<?> getOnLoadOptions() {
            return new FullCalendarOptions<>().setFirstDay(1);
        }
    }

    /** Events that the server should never have sent: no title, no start, reversed ranges, markup and duplicates. */
    @NgComponent("malformed-calendar")
    public static class MalformedCalendar extends FullCalendar<MalformedCalendar> {
        public MalformedCalendar() {
            super("malformedCal");
            getOptions().setInitialView("dayGridMonth").setInitialDate(LocalDate.of(2024, 1, 10)).setFirstDay(1)
                    .addPlugin(FullCalendarPlugins.dayGridPlugin)
                    .addPlugin(FullCalendarPlugins.interactionPlugin);
        }

        @Override
        public FullCalendarEventsList getInitialEvents() {
            FullCalendarEventsList list = new FullCalendarEventsList();
            list.getEvents().add(event("fine", "Fine", LocalDateTime.of(2024, 1, 10, 9, 0), LocalDateTime.of(2024, 1, 10, 10, 0)));
            list.getEvents().add(new FullCalendarEvent<>().setId("untitled").setStart(LocalDateTime.of(2024, 1, 11, 9, 0)));
            list.getEvents().add(new FullCalendarEvent<>().setId("nostart").setTitle("No start"));
            list.getEvents().add(event("reversed", "Reversed", LocalDateTime.of(2024, 1, 16, 12, 0), LocalDateTime.of(2024, 1, 16, 9, 0)));
            list.getEvents().add(event("markup", "<img src=x onerror=\"window.__injected=1\"><b>bold</b>",
                    LocalDateTime.of(2024, 1, 17, 9, 0), LocalDateTime.of(2024, 1, 17, 10, 0)));
            list.getEvents().add(event("dup", "Duplicate one", LocalDateTime.of(2024, 1, 18, 9, 0), LocalDateTime.of(2024, 1, 18, 10, 0)));
            list.getEvents().add(event("dup", "Duplicate two", LocalDateTime.of(2024, 1, 18, 11, 0), LocalDateTime.of(2024, 1, 18, 12, 0)));
            list.getEvents().add(event("unicode", "Planung über 日本 🚀", LocalDateTime.of(2024, 1, 19, 9, 0), LocalDateTime.of(2024, 1, 19, 10, 0)));
            return list;
        }
    }

    // ----------------------------------------------------------------------------------------------- fixtures

    @Test
    @DisplayName("A week view with every event kind and every interaction handler")
    void basic() throws Exception {
        write("fullcalendar-basic", new BasicCalendar(), Map.of(), false, false);
    }

    @Test
    @DisplayName("A month view restricted to a valid range")
    void range() throws Exception {
        write("fullcalendar-range", new RangeCalendar(), Map.of(), false, false);
    }

    @Test
    @DisplayName("The same events in UTC, local, a named zone without plugin and with the Moment and Luxon plugins")
    void zones() throws Exception {
        write("fullcalendar-zone-utc", new ZoneUtc(), Map.of(), true, false);
        write("fullcalendar-zone-local", new ZoneLocal(), Map.of(), true, false);
        write("fullcalendar-zone-bare", new ZoneNamedBare(), Map.of(), true, false);
        write("fullcalendar-zone-moment", new ZoneMoment(), Map.of(), true, false);
        write("fullcalendar-zone-luxon", new ZoneLuxon(), Map.of(), true, false);
    }

    @Test
    @DisplayName("A calendar the server reconfigures after it rendered")
    void reconfigure() throws Exception {
        Map<String, FullCalendarOptions<?>> pushes = new LinkedHashMap<>();
        pushes.put("firstDay", new FullCalendarOptions<>().setFirstDay(3));
        pushes.put("noWeekends", new FullCalendarOptions<>().setWeekends(false));
        pushes.put("hiddenDays", new FullCalendarOptions<>().setHiddenDays(Set.of(0, 6)));
        pushes.put("german", new FullCalendarOptions<>().setLocale("de").setFirstDay(1));
        pushes.put("tokyo", new FullCalendarOptions<>().setTimeZone("Asia/Tokyo"));
        pushes.put("validRange", new FullCalendarOptions<>().setValidRange(new FullCalendarVisibleRange(LocalDate.of(2024, 1, 8), LocalDate.of(2024, 1, 15))));
        pushes.put("empty", new FullCalendarOptions<>());
        write("fullcalendar-reconfigure", new ReconfigureCalendar(), pushes, true, true);
    }

    @Test
    @DisplayName("Events that the server should not have sent")
    void malformed() throws Exception {
        write("fullcalendar-malformed", new MalformedCalendar(), Map.of(), false, false);
    }
}
