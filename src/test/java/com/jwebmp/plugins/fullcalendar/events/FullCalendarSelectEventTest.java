package com.jwebmp.plugins.fullcalendar.events;

import com.jwebmp.core.base.ajax.AjaxCall;
import com.jwebmp.core.base.ajax.AjaxResponse;
import com.jwebmp.core.base.html.DivSimple;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A selection of a date range: the browser sends the selection, the handler receives it parsed.
 */
class FullCalendarSelectEventTest {

    @Test
    void theHandlerReceivesTheSelectedRangeParsedFromItsStrings() {
        AtomicReference<FullCalendarSelectEventInfo> received = new AtomicReference<>();
        FullCalendarSelectEvent event = new FullCalendarSelectEvent() {
            @Override
            public void onSelect(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarSelectEventInfo selectEvent) {
                received.set(selectEvent);
            }
        };
        LinkedHashMap<String, Object> info = new LinkedHashMap<>();
        info.put("startStr", "2026-05-01T09:00:00");
        info.put("endStr", "2026-05-01T17:00:00");
        info.put("allDay", false);
        AjaxCall<?> call = new AjaxCall<>();
        call.getUnknownFields().put("infoObj", info);

        event.onClick(call, new AjaxResponse<>()).await().indefinitely();

        FullCalendarSelectEventInfo selected = received.get();
        assertNotNull(selected, "the handler was not called");
        assertEquals(LocalDateTime.of(2026, 5, 1, 9, 0), selected.getStart());
        assertEquals(LocalDateTime.of(2026, 5, 1, 17, 0), selected.getEnd());
        assertEquals(Boolean.FALSE, selected.getAllDay());
    }

    @Test
    void theEventIsAClickEventSoItCanBeAttachedToAComponent() {
        FullCalendarSelectEvent event = new FullCalendarSelectEvent() {
            @Override
            public void onSelect(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarSelectEventInfo selectEvent) {}
        };
        DivSimple<?> div = new DivSimple<>();

        div.addEvent(event);

        assertTrue(div.getEvents().contains(event));
    }

    @Test
    void theInfoSettersChain() {
        FullCalendarSelectEventInfo<?> info = new FullCalendarSelectEventInfo<>().setStartStr("s").setEndStr("e").setAllDay(true);

        assertEquals("s", info.getStartStr());
        assertEquals("e", info.getEndStr());
        assertTrue(info.getAllDay());
    }
}
