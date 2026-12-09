package com.jwebmp.plugins.fullcalendar.events;

import com.jwebmp.core.base.ajax.AjaxCall;
import com.jwebmp.core.base.ajax.AjaxResponse;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A click on an event: the browser sends the event, the handler receives it parsed.
 */
class FullCalendarEventClickEventTest {

    @Test
    void theHandlerReceivesTheClickedEventWithItsParsedDates() {
        AtomicReference<FullCalendarEventInfo> received = new AtomicReference<>();
        FullCalendarEventClickEvent event = new FullCalendarEventClickEvent() {
            @Override
            public void onEventClick(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarEventInfo selectEvent) {
                received.set(selectEvent);
            }
        };
        LinkedHashMap<String, Object> clicked = new LinkedHashMap<>();
        clicked.put("id", "e1");
        clicked.put("startStr", "2026-05-01T09:00:00");
        clicked.put("endStr", "2026-05-01T10:00:00");
        clicked.put("allDay", false);
        LinkedHashMap<String, Object> info = new LinkedHashMap<>();
        info.put("event", clicked);
        AjaxCall<?> call = new AjaxCall<>();
        call.getUnknownFields().put("infoObj", info);

        event.onClick(call, new AjaxResponse<>()).await().indefinitely();

        FullCalendarEventInfo<?> info1 = received.get();
        assertNotNull(info1, "the handler was not called");
        assertEquals("e1", info1.getId());
        assertEquals(LocalDateTime.of(2026, 5, 1, 9, 0), info1.getStart());
        assertEquals(LocalDateTime.of(2026, 5, 1, 10, 0), info1.getEnd());
    }

    @Test
    void theEventInfoSettersChain() {
        FullCalendarEventInfo<?> info = new FullCalendarEventInfo<>().setId("x").setStartStr("a").setAllDay(false);

        assertEquals("x", info.getId());
        assertEquals("a", info.getStartStr());
        assertFalse(info.getAllDay());
    }
}
