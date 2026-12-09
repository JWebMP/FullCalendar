package com.jwebmp.plugins.fullcalendar;

import com.guicedee.client.services.websocket.IGuicedWebSocket;
import com.jwebmp.core.base.ajax.AjaxCall;
import com.jwebmp.core.base.ajax.AjaxResponse;
import com.jwebmp.core.base.angular.implementations.WebSocketAbstractCallReceiver;
import com.jwebmp.plugins.fullcalendar.FullCalendarTestSupport.Calendar;
import com.jwebmp.plugins.fullcalendar.events.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The {@link FullCalendar} component through its public API: the markup, the Angular members it declares, the option
 * wiring of the server side handlers, the opt-in templates and the server side listeners.
 */
class FullCalendarComponentTest {

    private static String field(FullCalendar<?> calendar, String prefix) {
        return calendar.fields().stream()
                .filter(f -> f.trim().startsWith(prefix))
                .findFirst()
                .orElseThrow(() -> new AssertionError(prefix + " not declared in " + calendar.fields()));
    }

    @Test
    void rendersAFullCalendarElementBoundToItsOptions() {
        String html = FullCalendarTestSupport.renderHtml(new Calendar());

        assertEquals("<full-calendar #calendar [options]='calendarOptions' id='testCal'></full-calendar>", html);
    }

    @Test
    void declaresTheCalendarOptionsAndTheListenerNameAsFields() {
        Calendar calendar = new Calendar();
        calendar.getOptions().setInitialView("timeGridWeek").setFirstDay(1);

        String options = field(calendar, "calendarOptionsOriginal");

        assertTrue(options.contains("\"initialView\" : \"timeGridWeek\""), options);
        assertTrue(options.contains("\"firstDay\" : 1"), options);
        assertTrue(field(calendar, "private listenerName").contains("'testCal'"));
        assertTrue(field(calendar, "private clazzName").contains(Calendar.class.getCanonicalName()));
        assertTrue(field(calendar, "calendarOptions:").contains("{...this.calendarOptionsOriginal}"));
    }

    @Test
    void anUnsetEventHandlerIsDeclaredOptionalAndASetOneNamesItsClass() {
        Calendar calendar = new Calendar();
        calendar.setSelectEvent(new FullCalendarSelectEventHandler());

        assertTrue(field(calendar, "dateClickEvent").contains("dateClickEvent? : string;"));
        assertTrue(field(calendar, "selectEvent").contains("selectEvent : string = '"), field(calendar, "selectEvent"));
        assertTrue(field(calendar, "selectEvent").contains(FullCalendarSelectEventHandler.class.getSimpleName()));
    }

    @Test
    void aHandlerBindsItsClientCallbackAndMakesTheCalendarEditable() {
        Calendar calendar = new Calendar();
        calendar.setEventDropEvent(new FullCalendarEventDropEvent() {
            @Override
            public void onEventDrop(
                    AjaxCall<?> call,
                    AjaxResponse<?> response,
                    com.jwebmp.plugins.fullcalendar.options.resources.FullCalendarResourceItem oldResource,
                    com.jwebmp.plugins.fullcalendar.options.resources.FullCalendarResourceItem newResource,
                    FullCalendarEventInfo oldEvent,
                    FullCalendarEventInfo newEvent) {}
        });

        FullCalendarTestSupport.renderHtml(calendar);

        assertEquals("this.handleEventDrop.bind(this)", calendar.getOptions().getEventDrop());
        assertEquals(Boolean.TRUE, calendar.getOptions().getEditable());
        assertNull(calendar.getOptions().getSelectable(), "dropping events does not need selection");
    }

    @Test
    void aSelectHandlerAlsoMakesTheCalendarSelectable() {
        Calendar calendar = new Calendar().setSelectEvent(new FullCalendarSelectEventHandler());

        FullCalendarTestSupport.renderHtml(calendar);

        assertEquals("this.handleDateSelect.bind(this)", calendar.getOptions().getSelect());
        assertEquals(Boolean.TRUE, calendar.getOptions().getSelectable());
        assertEquals(Boolean.TRUE, calendar.getOptions().getEditable());
    }

    @Test
    void aCalendarWithoutHandlersIsNeitherEditableNorSelectable() {
        Calendar calendar = new Calendar();

        FullCalendarTestSupport.renderHtml(calendar);

        assertNull(calendar.getOptions().getEditable());
        assertNull(calendar.getOptions().getSelectable());
        assertNull(calendar.getOptions().getSelect());
        assertNull(calendar.getOptions().getEventClick());
    }

    @Test
    void theHandlerSettersReturnTheSameInstanceAndTheGettersTheHandler() {
        Calendar calendar = new Calendar();
        FullCalendarDateClickEvent dateClick = new FullCalendarDateClickEvent();

        assertSame(calendar, calendar.setDateClickEvent(dateClick));
        assertSame(dateClick, calendar.getDateClickEvent());
        assertSame(calendar, calendar.setEventSource("/events"));
        assertEquals("/events", calendar.getEventSource());
        assertSame(calendar, calendar.setExternalEventContainerId("external"));
        assertEquals("external", calendar.getExternalEventContainerId());
        assertNull(calendar.getSelectEvent());
    }

    @Test
    void anEventSourceAndExternalEventsAreRenderedAsAttributes() {
        Calendar calendar = new Calendar().setEventSource("/events").setExternalEventContainerId("external");

        String html = FullCalendarTestSupport.renderHtml(calendar);

        assertTrue(html.contains("event-source='/events'"), html);
        assertTrue(html.contains("externalEvents='external'"), html);
    }

    @Test
    void templatesAreOnlyEmittedWhenTheCallerAddsThem() {
        Calendar calendar = new Calendar();
        assertSame(calendar, calendar.enableAllBaseTemplates());
        assertTrue(calendar.isEnableEventContentTemplate());
        assertTrue(calendar.isEnableListDayHeaderTemplate());

        // enabling only permits templates; none is generated unless the caller adds a NgTemplateElement
        assertFalse(FullCalendarTestSupport.renderHtml(calendar).contains("ng-template"));

        calendar.add(new NgTemplateElement<>(NgTemplateSlot.EVENT_CONTENT).withLetArg().add("<b>x</b>"));
        String html = FullCalendarTestSupport.renderHtml(calendar);
        assertTrue(html.contains("<ng-template #eventContent let-arg>"), html);
    }

    @Test
    void theTemplateFlagSettersReturnTheSameInstance() {
        Calendar calendar = new Calendar();

        assertSame(calendar, calendar.setEnableDayCellTemplate(true));
        assertTrue(calendar.isEnableDayCellTemplate());
        assertFalse(calendar.isEnableDayHeaderTemplate());
    }

    @Test
    void registersServerListenersForTheEventsAndTheOptionsOfTheCalendar() {
        FullCalendarTestSupport.renderHtml(new Calendar());

        assertTrue(IGuicedWebSocket.isWebSocketReceiverRegistered("testCal"));
        assertTrue(IGuicedWebSocket.isWebSocketReceiverRegistered("testCalOptions"));
    }

    @Test
    void theEventsListenerRespondsWithTheInitialEventsOfTheCalendar() {
        FullCalendarTestSupport.renderHtml(new Calendar());
        AjaxCall<?> call = new AjaxCall<>();
        call.setClassName(Calendar.class.getName());
        call.getUnknownFields().put("listenerName", "testCal");

        AjaxResponse<?> result = respond("testCal", call);

        assertNotNull(result);
        String data = String.valueOf(result.getDataReturns());
        assertTrue(data.contains("Planning"), data);
        assertTrue(data.contains("e1"), data);
    }

    @Test
    void theOptionsListenerRespondsWithTheOptionsAnOverridingCalendarPushes() {
        FullCalendarTestSupport.renderHtml(new PushesOptions());
        AjaxCall<?> call = new AjaxCall<>();
        call.setClassName(PushesOptions.class.getName());
        call.getUnknownFields().put("listenerName", "pushesOptions");

        AjaxResponse<?> result = respond("pushesOptions", call);

        assertNotNull(result);
        assertTrue(String.valueOf(result.getDataReturns()).contains("pushesOptions"));
        assertTrue(result.toString().contains("\"timeZone\" : \"Asia/Tokyo\""), result.toString());
    }

    @Test
    void theOptionsListenerStaysSilentWhenTheCalendarPushesNoOptions() {
        FullCalendarTestSupport.renderHtml(new Calendar());
        AjaxCall<?> call = new AjaxCall<>();
        call.setClassName(Calendar.class.getName());
        call.getUnknownFields().put("listenerName", "testCalOptions");

        assertNull(respond("testCalOptions", call), "the compiled in options are not valid JSON and must not be pushed");
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static AjaxResponse<?> respond(String listener, AjaxCall<?> call) {
        var receiver = IGuicedWebSocket.getMessagesListeners().get(listener);
        assertNotNull(receiver, listener + " has no receiver");
        return (AjaxResponse<?>) ((WebSocketAbstractCallReceiver) receiver)
                .action(call, new AjaxResponse<>())
                .await()
                .indefinitely();
    }

    @Test
    void aBaseCalendarWithoutOverridesProvidesAnEmptyEventList() {
        Bare bare = new Bare();

        assertTrue(bare.getInitialEvents().getEvents().isEmpty());
        assertNull(bare.getOnLoadOptions(), "the component options are compiled in, and are not valid JSON on the wire");
        assertEquals(List.of("AfterViewInit"), bare.interfaces());
    }

    /** A calendar that overrides nothing. */
    static class Bare extends FullCalendar<Bare> {
        Bare() {
            super("bare");
        }
    }

    /** A calendar that pushes data-only options when it has loaded. */
    public static class PushesOptions extends FullCalendar<PushesOptions> {
        public PushesOptions() {
            super("pushes");
        }

        @Override
        public com.jwebmp.plugins.fullcalendar.options.FullCalendarOptions<?> getOnLoadOptions() {
            return new com.jwebmp.plugins.fullcalendar.options.FullCalendarOptions<>().setTimeZone("Asia/Tokyo");
        }
    }

    /** A select handler that ignores the selection. */
    static class FullCalendarSelectEventHandler extends FullCalendarSelectEvent {
        @Override
        public void onSelect(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarSelectEventInfo selectEvent) {}
    }
}
