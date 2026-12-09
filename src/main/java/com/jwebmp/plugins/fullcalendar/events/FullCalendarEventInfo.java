package com.jwebmp.plugins.fullcalendar.events;

import com.google.common.base.Strings;
import com.guicedee.modules.services.jsonrepresentation.IJsonRepresentation;
import com.guicedee.modules.services.jsonrepresentation.json.LocalDateTimeDeserializer;
import com.jwebmp.plugins.fullcalendar.options.resources.FullCalendarEventResourceInfo;

import java.time.LocalDateTime;

public class FullCalendarEventInfo<J extends FullCalendarEventInfo<J>> implements IJsonRepresentation<J> {
    private String id;
    private LocalDateTime start;
    private LocalDateTime end;
    private String startStr;
    private String endStr;
    private Boolean allDay;

    private FullCalendarEventResourceInfo<?> resource;

    /**
     * Returns the start.
     *
     * @return the start, null when it was not set
     */
    public LocalDateTime getStart() {
        return start;
    }

    /**
     * Sets the start.
     *
     * @param start the new start
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setStart(LocalDateTime start) {
        this.start = start;
        return (J) this;
    }

    /**
     * Returns the end.
     *
     * @return the end, null when it was not set
     */
    public LocalDateTime getEnd() {
        return end;
    }

    /**
     * Sets the end.
     *
     * @param end the new end
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setEnd(LocalDateTime end) {
        this.end = end;
        return (J) this;
    }

    /**
     * Returns the start string.
     *
     * @return the start string, null when it was not set
     */
    public String getStartStr() {
        return startStr;
    }

    /**
     * Sets the start string.
     *
     * @param startStr the new start string
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setStartStr(String startStr) {
        this.startStr = startStr;
        return (J) this;
    }

    /**
     * Returns the end string.
     *
     * @return the end string, null when it was not set
     */
    public String getEndStr() {
        return endStr;
    }

    /**
     * Sets the end string.
     *
     * @param endStr the new end string
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setEndStr(String endStr) {
        this.endStr = endStr;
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
     * Parses {@code startStr} and {@code endStr} into {@code start} and {@code end}; an empty or missing string leaves the date unchanged.
     */
    public void updateDates() {
        if (!Strings.isNullOrEmpty(startStr)) {
            start = new LocalDateTimeDeserializer().convert(startStr);
        }
        if (!Strings.isNullOrEmpty(endStr)) {
            end = new LocalDateTimeDeserializer().convert(endStr);
        }
    }

    /**
     * Returns the id.
     *
     * @return the id, null when it was not set
     */
    public String getId() {
        return id;
    }

    /**
     * Sets the id.
     *
     * @param id the new id
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setId(String id) {
        this.id = id;
        return (J) this;
    }
}
