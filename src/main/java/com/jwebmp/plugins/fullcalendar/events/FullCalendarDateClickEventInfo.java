package com.jwebmp.plugins.fullcalendar.events;

import com.google.common.base.Strings;
import com.guicedee.modules.services.jsonrepresentation.IJsonRepresentation;
import com.guicedee.modules.services.jsonrepresentation.json.LocalDateTimeDeserializer;
import com.jwebmp.plugins.fullcalendar.options.resources.FullCalendarEventResourceInfo;

import java.time.LocalDateTime;

public class FullCalendarDateClickEventInfo<J extends FullCalendarDateClickEventInfo<J>> implements IJsonRepresentation<J> {
    private LocalDateTime date;
    private String dateStr;
    private Boolean allDay;

    private FullCalendarEventResourceInfo<?> resource;

    /**
     * Returns the date.
     *
     * @return the date, null when it was not set
     */
    public LocalDateTime getDate() {
        return date;
    }

    /**
     * Sets the date.
     *
     * @param date the new date
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setDate(LocalDateTime date) {
        this.date = date;
        return (J) this;
    }

    /**
     * Returns the date string.
     *
     * @return the date string, null when it was not set
     */
    public String getDateStr() {
        return dateStr;
    }

    /**
     * Sets the date string.
     *
     * @param dateStr the new date string
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setDateStr(String dateStr) {
        this.dateStr = dateStr;
        return (J) this;
    }

    /**
     * Returns the all day.
     *
     * @return the all day, null when it was not set
     */
    public Boolean getAllDay() {
        return allDay;
    }

    /**
     * Sets the all day.
     *
     * @param allDay the new all day
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setAllDay(Boolean allDay) {
        this.allDay = allDay;
        return (J) this;
    }

    /**
     * Returns the resource.
     *
     * @return the resource, null when it was not set
     */
    public FullCalendarEventResourceInfo<?> getResource() {
        return resource;
    }

    /**
     * Sets the resource.
     *
     * @param resource the new resource
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setResource(FullCalendarEventResourceInfo<?> resource) {
        this.resource = resource;
        return (J) this;
    }

    /**
     * Parses {@code dateStr} into {@code date}; an empty or missing string leaves the date unchanged.
     */
    public void updateDates() {
        if (!Strings.isNullOrEmpty(dateStr)) {
            date = new LocalDateTimeDeserializer().convert(dateStr);
        }
    }
}
