package com.jwebmp.plugins.fullcalendar.events;

import com.jwebmp.core.base.ajax.AjaxCall;
import com.jwebmp.core.base.ajax.AjaxResponse;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A click on a date: the browser sends the click info, the handler receives it parsed.
 */
class FullCalendarDateClickEventTest {

    private static AjaxCall<?> callWith(LinkedHashMap<String, Object> info) {
        AjaxCall<?> call = new AjaxCall<>();
        if (info != null) {
            call.getUnknownFields().put("infoObj", info);
        }
        return call;
    }

    private static AtomicReference<FullCalendarDateClickEventInfo> capture(FullCalendarDateClickEvent[] holder) {
        AtomicReference<FullCalendarDateClickEventInfo> received = new AtomicReference<>();
        holder[0] = new FullCalendarDateClickEvent() {
            @Override
            public void onDateClick(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarDateClickEventInfo info) {
                received.set(info);
            }
        };
        return received;
    }

    @Test
    void theHandlerReceivesTheClickedDateParsedFromItsString() {
        var holder = new FullCalendarDateClickEvent[1];
        var received = capture(holder);
        LinkedHashMap<String, Object> info = new LinkedHashMap<>();
        info.put("dateStr", "2026-05-01T10:30:00");
        info.put("allDay", false);

        holder[0].onClick(callWith(info), new AjaxResponse<>()).await().indefinitely();

        FullCalendarDateClickEventInfo clicked = received.get();
        assertNotNull(clicked, "the handler was not called");
        assertEquals("2026-05-01T10:30:00", clicked.getDateStr());
        assertEquals(LocalDateTime.of(2026, 5, 1, 10, 30), clicked.getDate());
        assertEquals(Boolean.FALSE, clicked.getAllDay());
    }

    @Test
    void aClickWithoutInfoCallsTheHandlerWithNothing() {
        var holder = new FullCalendarDateClickEvent[1];
        AtomicReference<FullCalendarDateClickEventInfo> received = new AtomicReference<>();
        received.set(new FullCalendarDateClickEventInfo());
        holder[0] = new FullCalendarDateClickEvent() {
            @Override
            public void onDateClick(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarDateClickEventInfo info) {
                received.set(info);
            }
        };

        holder[0].onClick(callWith(null), new AjaxResponse<>()).await().indefinitely();

        assertNull(received.get());
    }

    @Test
    void theInfoSettersChainAndAnEmptyDateStringLeavesTheDateUnset() {
        FullCalendarDateClickEventInfo<?> info = new FullCalendarDateClickEventInfo<>().setDateStr("").setAllDay(true);

        info.updateDates();

        assertNull(info.getDate());
        assertTrue(info.getAllDay());
    }
}
