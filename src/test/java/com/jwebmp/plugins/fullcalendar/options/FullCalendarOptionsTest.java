package com.jwebmp.plugins.fullcalendar.options;

import com.jwebmp.plugins.fullcalendar.options.enumerations.FullCalendarHeaderParts;
import com.jwebmp.plugins.fullcalendar.options.toolbars.FullCalendarHeaderButtonText;
import com.jwebmp.plugins.fullcalendar.options.toolbars.FullCalendarHeaderToolBarOptions;
import com.jwebmp.plugins.fullcalendar.options.views.FullCalendarDefaultViews;
import com.jwebmp.plugins.fullcalendar.options.views.defaults.FullCalendarViewResourceTimeLine;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The calendar options object through its public API: the JSON that is handed to the Angular calendar.
 */
class FullCalendarOptionsTest {

    private static JsonNode json(FullCalendarOptions<?> options) {
        return JsonMapper.builder().build().readTree(options.toJson());
    }

    @Test
    void anOptionsObjectWithNothingSetRendersAnEmptyObject() {
        FullCalendarOptions<?> options = new FullCalendarOptions<>();

        assertEquals(0, json(options).size());
        assertEquals("", options.toString(), "an empty options object renders no braces for a script");
    }

    @Test
    void scalarOptionsAreRenderedWithTheirFullCalendarNames() {
        FullCalendarOptions<?> options = new FullCalendarOptions<>()
                .setInitialView("timeGridWeek")
                .setFirstDay(1)
                .setNavLinks(true)
                .setLocale("en-gb")
                .setWeekends(false)
                .setNowIndicator(true)
                .setHeight("auto");

        JsonNode json = json(options);

        assertEquals("timeGridWeek", json.get("initialView").asString());
        assertEquals(1, json.get("firstDay").asInt());
        assertTrue(json.get("navLinks").asBoolean());
        assertEquals("en-gb", json.get("locale").asString());
        assertFalse(json.get("weekends").asBoolean());
        assertTrue(json.get("nowIndicator").asBoolean());
    }

    @Test
    void everyFluentSetterReturnsTheSameInstance() {
        FullCalendarOptions<?> options = new FullCalendarOptions<>();

        assertSame(options, options.setEditable(true));
        assertSame(options, options.setSelectable(true));
        assertSame(options, options.setDroppable(true));
        assertSame(options, options.setLocale("af"));
        assertSame(options, options.setTimeZone("UTC"));
        assertSame(options, options.setDirection("rtl"));
        assertSame(options, options.setAspectRatio(1.5));
        assertSame(options, options.setThemeSystem("bootstrap5"));
        assertSame(options, options.setHeaderToolbar(new FullCalendarHeaderToolBarOptions<>()));
    }

    @Test
    void aFalseFlagIsKeptAndAnUnsetOneIsDropped() {
        FullCalendarOptions<?> options = new FullCalendarOptions<>().setEditable(false);

        JsonNode json = json(options);

        assertTrue(json.has("editable"));
        assertFalse(json.get("editable").asBoolean());
        assertFalse(json.has("selectable"));
        assertNull(options.getSelectable());
    }

    @Test
    void theInitialViewCanBeGivenAsAViewObjectOrAName() {
        FullCalendarOptions<?> options = new FullCalendarOptions<>().setInitialView(new FullCalendarViewResourceTimeLine());

        assertEquals(FullCalendarDefaultViews.resourceTimeline.toString(), options.getInitialView());
        assertEquals("resourceTimeline", json(options).get("initialView").asString());

        options.setInitialView(FullCalendarDefaultViews.listWeek.toString());
        assertEquals("listWeek", options.getInitialView());
    }

    @Test
    void aNullViewObjectLeavesTheInitialViewUntouched() {
        FullCalendarOptions<?> options = new FullCalendarOptions<>().setInitialView("dayGridMonth");

        options.setInitialView((com.jwebmp.plugins.fullcalendar.options.views.FullCalendarView<?>) null);

        assertEquals("dayGridMonth", options.getInitialView());
    }

    @Test
    void theHeaderToolbarRendersItsButtonsCommaSeparatedPerSection() {
        FullCalendarOptions<?> options = new FullCalendarOptions<>()
                .setHeaderToolbar(new FullCalendarHeaderToolBarOptions<>()
                        .setStart(FullCalendarHeaderParts.prev, FullCalendarHeaderParts.next, FullCalendarHeaderParts.today)
                        .setCenter(FullCalendarHeaderParts.title));

        JsonNode toolbar = json(options).get("headerToolbar");

        assertEquals("prev,next,today", toolbar.get("start").asString());
        assertEquals("title", toolbar.get("center").asString());
        assertFalse(toolbar.has("end"));
    }

    @Test
    void theButtonTextOverridesOnlyTheLabelsThatAreSet() {
        FullCalendarOptions<?> options = new FullCalendarOptions<>().setButtonText(new FullCalendarHeaderButtonText<>().setToday("Vandag"));

        JsonNode text = json(options).get("buttonText");

        assertEquals("Vandag", text.get("today").asString());
        assertEquals(1, text.size());
    }

    @Test
    void generatedHeaderToolbarAndFooterAreCreatedOnDemand() {
        FullCalendarOptions<?> options = new FullCalendarOptions<>();

        assertNotNull(options.getHeaderToolbar());
        assertNotNull(options.getFooterToolbar());
        assertSame(options.getHeaderToolbar(), options.getHeaderToolbar());
    }

    @Test
    void scriptCallbacksAreRenderedAsCodeNotAsStrings() {
        FullCalendarOptions<?> options = new FullCalendarOptions<>().setEventClick("this.handleEventClick.bind(this)");

        assertTrue(options.toJson().contains("\"eventClick\" : this.handleEventClick.bind(this)"), options.toJson());
    }

    @Test
    void aTimeSlotRendersAsAClockTimeString() {
        FullCalendarOptions<?> options = new FullCalendarOptions<>()
                .setSlotDuration(new FullCalendarTimeSlot<>().setTime(LocalTime.of(0, 15)));

        assertTrue(options.toJson().contains("\"slotDuration\""), options.toJson());
        assertTrue(options.toJson().contains("00:15"), options.toJson());
    }

    @Test
    void aVisibleRangeCarriesItsStartAndEnd() {
        FullCalendarOptions<?> options = new FullCalendarOptions<>()
                .setVisibleRange(new FullCalendarVisibleRange().setStart(LocalDate.of(2026, 5, 1)).setEnd(LocalDate.of(2026, 5, 8)));

        JsonNode range = json(options).get("visibleRange");

        assertTrue(range.get("start").asString().contains("2026-05-01"), range.toString());
        assertTrue(range.get("end").asString().contains("2026-05-08"), range.toString());
    }
}
