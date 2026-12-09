package com.jwebmp.plugins.fullcalendar;

import com.jwebmp.core.base.ajax.AjaxCall;
import com.jwebmp.core.base.ajax.AjaxResponse;
import com.jwebmp.plugins.fullcalendar.events.FullCalendarEventClickEvent;
import com.jwebmp.plugins.fullcalendar.events.FullCalendarEventDropEvent;
import com.jwebmp.plugins.fullcalendar.events.FullCalendarEventInfo;
import com.jwebmp.plugins.fullcalendar.events.FullCalendarEventReceiveEvent;
import com.jwebmp.plugins.fullcalendar.events.FullCalendarEventResizeEvent;
import com.jwebmp.plugins.fullcalendar.events.FullCalendarSelectEvent;
import com.jwebmp.plugins.fullcalendar.events.FullCalendarSelectEventInfo;
import com.jwebmp.plugins.fullcalendar.options.resources.FullCalendarResourceItem;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What the server does with what the generated client sends over the event bus. The payload shapes are the ones the
 * browser spec captures from the generated component ({@code fullcalendar.spec.mjs}): the time of an event arrives as
 * text in the time zone of the calendar, with that zone's offset when the calendar has a named or the local zone.
 */
class FullCalendarClientPayloadTest {

    private static AjaxCall<?> call(Object infoObj) {
        AjaxCall<?> call = new AjaxCall<>();
        if (infoObj != null) {
            call.getUnknownFields().put("infoObj", infoObj);
        }
        return call;
    }

    private static LinkedHashMap<String, Object> map(Object... keyValues) {
        LinkedHashMap<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put((String) keyValues[i], keyValues[i + 1]);
        }
        return map;
    }

    private static LinkedHashMap<String, Object> event(String id, String startStr, String endStr, String utcStart) {
        return map("id", id, "title", "Planning", "allDay", false, "start", utcStart, "end", null, "startStr", startStr, "endStr", endStr);
    }

    @Test
    void anEventClickKeepsTheTimeTheCalendarShowsWhateverTheZoneOffset() {
        for (String offset : List.of("+05:30", "-05:00", "Z", "+09:00")) {
            List<FullCalendarEventInfo<?>> got = new ArrayList<>();
            FullCalendarEventClickEvent click = new FullCalendarEventClickEvent() {
                @Override
                public void onEventClick(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarEventInfo info) {
                    got.add(info);
                }
            };

            click.onClick(call(map("event", event("plan", "2024-01-10T09:00:00" + offset, "2024-01-10T10:30:00" + offset, "2024-01-10T03:30:00.000Z"))), new AjaxResponse<>())
                    .await().indefinitely();

            assertEquals(1, got.size(), offset);
            assertEquals("plan", got.get(0).getId());
            assertEquals(LocalDateTime.of(2024, 1, 10, 9, 0), got.get(0).getStart(), offset);
            assertEquals(LocalDateTime.of(2024, 1, 10, 10, 30), got.get(0).getEnd(), offset);
        }
    }

    @Test
    void aSelectionOfEveryKindOfClientTimeIsReadAsTheTimeOfTheCalendar() {
        for (String start : List.of("2024-01-11T13:00:00Z", "2024-01-11T13:00:00+05:30", "2024-01-11T13:00:00-05:00",
                "2024-01-11T13:00:00+09:00", "2024-01-11T13:00:00")) {
            List<FullCalendarSelectEventInfo<?>> got = new ArrayList<>();
            FullCalendarSelectEvent select = new FullCalendarSelectEvent() {
                @Override
                public void onSelect(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarSelectEventInfo selectEvent) {
                    got.add(selectEvent);
                }
            };

            select.onClick(call(map("startStr", start, "endStr", start.replace("13:00", "14:00"), "allDay", false)), new AjaxResponse<>())
                    .await().indefinitely();

            assertEquals(LocalDateTime.of(2024, 1, 11, 13, 0), got.get(0).getStart(), start);
            assertEquals(LocalDateTime.of(2024, 1, 11, 14, 0), got.get(0).getEnd(), start);
        }
    }

    @Test
    void anAllDaySelectionIsTheMidnightOfItsDays() {
        List<FullCalendarSelectEventInfo<?>> got = new ArrayList<>();
        FullCalendarSelectEvent select = new FullCalendarSelectEvent() {
            @Override
            public void onSelect(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarSelectEventInfo selectEvent) {
                got.add(selectEvent);
            }
        };

        select.onClick(call(map("startStr", "2024-01-15", "endStr", "2024-01-17", "allDay", true)), new AjaxResponse<>()).await().indefinitely();

        assertEquals(LocalDateTime.of(2024, 1, 15, 0, 0), got.get(0).getStart());
        assertEquals(LocalDateTime.of(2024, 1, 17, 0, 0), got.get(0).getEnd());
        assertEquals(Boolean.TRUE, got.get(0).getAllDay());
    }

    @Test
    void aDropAndAResizeKeepTheTimesOfBothTheOldAndTheNewEvent() {
        List<FullCalendarEventInfo<?>> dropped = new ArrayList<>();
        FullCalendarEventDropEvent drop = new FullCalendarEventDropEvent() {
            @Override
            public void onEventDrop(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarResourceItem oldResource,
                                    FullCalendarResourceItem newResource, FullCalendarEventInfo oldEvent, FullCalendarEventInfo newEvent) {
                dropped.add(oldEvent);
                dropped.add(newEvent);
            }
        };
        Map<String, Object> payload = map(
                "oldEvent", event("plan", "2024-01-10T09:00:00+05:30", "2024-01-10T10:30:00+05:30", "2024-01-10T03:30:00.000Z"),
                "event", event("plan", "2024-01-12T09:00:00+05:30", "2024-01-12T10:30:00+05:30", "2024-01-12T03:30:00.000Z"));

        drop.onClick(call(payload), new AjaxResponse<>()).await().indefinitely();

        assertEquals(LocalDateTime.of(2024, 1, 10, 9, 0), dropped.get(0).getStart());
        assertEquals(LocalDateTime.of(2024, 1, 12, 9, 0), dropped.get(1).getStart());

        List<FullCalendarEventInfo<?>> resized = new ArrayList<>();
        FullCalendarEventResizeEvent resize = new FullCalendarEventResizeEvent() {
            @Override
            public void onEventResize(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarEventInfo oldEvent, FullCalendarEventInfo newEvent) {
                resized.add(oldEvent);
                resized.add(newEvent);
            }
        };
        resize.onClick(call(map(
                "oldEvent", event("plan", "2024-01-10T09:00:00+05:30", "2024-01-10T10:30:00+05:30", "2024-01-10T03:30:00.000Z"),
                "event", event("plan", "2024-01-10T09:00:00+05:30", "2024-01-10T12:00:00+05:30", "2024-01-10T03:30:00.000Z"))), new AjaxResponse<>())
                .await().indefinitely();

        assertEquals(LocalDateTime.of(2024, 1, 10, 10, 30), resized.get(0).getEnd());
        assertEquals(LocalDateTime.of(2024, 1, 10, 12, 0), resized.get(1).getEnd());
    }

    @Test
    void aReceivedEventIsReadFromTheEventOfThePayload() {
        List<FullCalendarEventInfo<?>> got = new ArrayList<>();
        FullCalendarEventReceiveEvent receive = new FullCalendarEventReceiveEvent() {
            @Override
            public void onEventReceive(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarEventInfo selectEvent) {
                got.add(selectEvent);
            }
        };

        receive.onClick(call(map("event", event("ext", "2024-01-10T15:00:00+05:30", null, "2024-01-10T09:30:00.000Z"), "relatedEvents", List.of())), new AjaxResponse<>())
                .await().indefinitely();

        assertEquals(1, got.size());
        assertEquals("ext", got.get(0).getId());
        assertEquals(LocalDateTime.of(2024, 1, 10, 15, 0), got.get(0).getStart());
    }

    @Test
    void payloadsWithoutWhatTheHandlerNeedsAreIgnoredAndNeverReachTheHandler() {
        List<String> reached = new ArrayList<>();
        FullCalendarEventClickEvent click = new FullCalendarEventClickEvent() {
            @Override
            public void onEventClick(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarEventInfo info) {
                reached.add("click");
            }
        };
        FullCalendarSelectEvent select = new FullCalendarSelectEvent() {
            @Override
            public void onSelect(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarSelectEventInfo selectEvent) {
                reached.add("select");
            }
        };
        FullCalendarEventDropEvent drop = new FullCalendarEventDropEvent() {
            @Override
            public void onEventDrop(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarResourceItem oldResource,
                                    FullCalendarResourceItem newResource, FullCalendarEventInfo oldEvent, FullCalendarEventInfo newEvent) {
                reached.add("drop");
            }
        };
        FullCalendarEventResizeEvent resize = new FullCalendarEventResizeEvent() {
            @Override
            public void onEventResize(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarEventInfo oldEvent, FullCalendarEventInfo newEvent) {
                reached.add("resize");
            }
        };
        FullCalendarEventReceiveEvent receive = new FullCalendarEventReceiveEvent() {
            @Override
            public void onEventReceive(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarEventInfo selectEvent) {
                reached.add("receive");
            }
        };

        for (AjaxCall<?> bad : List.of(call(null), call(map()), call(map("event", null)))) {
            assertDoesNotThrow(() -> click.onClick(bad, new AjaxResponse<>()).await().indefinitely());
            assertDoesNotThrow(() -> drop.onClick(bad, new AjaxResponse<>()).await().indefinitely());
            assertDoesNotThrow(() -> resize.onClick(bad, new AjaxResponse<>()).await().indefinitely());
            assertDoesNotThrow(() -> receive.onClick(bad, new AjaxResponse<>()).await().indefinitely());
        }
        assertDoesNotThrow(() -> select.onClick(call(null), new AjaxResponse<>()).await().indefinitely());

        assertTrue(reached.isEmpty(), "handlers reached with unusable payloads: " + reached);
    }

    @Test
    void anUnreadableClientTimeLeavesTheTimeUnset() {
        FullCalendarSelectEventInfo<?> info = new FullCalendarSelectEventInfo<>();
        info.setStartStr("not a time");

        info.updateDates();

        assertNull(info.getStart());
    }
}
