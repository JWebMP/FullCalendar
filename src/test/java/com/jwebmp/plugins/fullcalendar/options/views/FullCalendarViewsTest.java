package com.jwebmp.plugins.fullcalendar.options.views;

import com.jwebmp.plugins.fullcalendar.FullCalendarTestSupport;
import com.jwebmp.plugins.fullcalendar.options.FullCalendarVisibleRange;
import com.jwebmp.plugins.fullcalendar.options.views.defaults.FullCalendarViewResourceTimeLine;
import com.jwebmp.plugins.fullcalendar.options.views.defaults.FullCalendarViewTimeGrid;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The custom views of the calendar as the options JSON renders them.
 */
class FullCalendarViewsTest {

    private static JsonNode json(FullCalendarViews views) {
        return JsonMapper.builder().build().readTree(views.toJson());
    }

    @Test
    void aViewIsRenderedUnderItsNameWithItsBuiltInType() {
        FullCalendarViews views = new FullCalendarViews();

        views.addView(new FullCalendarViewTimeGrid<>().setName("timeGridDay"));

        JsonNode rendered = json(views);
        assertEquals(1, rendered.size());
        assertEquals("timeGrid", rendered.get("timeGridDay").get("type").asString());
    }

    @Test
    void aVisibleRangeOfAViewRendersItsDates() {
        FullCalendarViews views = new FullCalendarViews();
        LocalDate day = LocalDate.of(2026, 5, 1);

        views.addView(new FullCalendarViewTimeGrid<>()
                .setName("timeGridDay")
                .setVisibleRange(new FullCalendarVisibleRange().setStart(day).setEnd(day.plusDays(1))));

        JsonNode range = json(views).get("timeGridDay").get("visibleRange");
        assertTrue(range.get("start").asString().contains("2026-05-01"), range.toString());
        assertTrue(range.get("end").asString().contains("2026-05-02"), range.toString());
    }

    @Test
    void addingTwoViewsKeepsBothAndASameNamedViewReplacesTheFirst() {
        FullCalendarViews views = new FullCalendarViews();

        views.addView(new FullCalendarViewTimeGrid<>().setName("a"));
        views.addView(new FullCalendarViewTimeGrid<>().setName("b"));
        views.addView(new FullCalendarViewResourceTimeLine().setName("a"));

        assertEquals(2, views.viewsMap().size());
        assertEquals("resourceTimeline", json(views).get("a").get("type").asString());
    }

    @Test
    void aCalendarsInitialViewIsRenderedIntoItsOptionsField() {
        var calendar = new FullCalendarTestSupport.Calendar();

        calendar.getOptions().setInitialView(new FullCalendarViewResourceTimeLine());

        assertTrue(calendar.getOptions().toJson().contains("\"initialView\" : \"resourceTimeline\""));
    }
}
