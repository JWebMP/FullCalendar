package com.jwebmp.plugins.fullcalendar.options;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;
import com.guicedee.modules.services.jsonrepresentation.IJsonRepresentation;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class FullCalendarTimeSlot<J extends FullCalendarTimeSlot<J>> implements IJsonRepresentation<J> {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:SS");

    @JsonIgnore
    private LocalTime time;

    /**
     * Returns the time.
     *
     * @return the time, null when it was not set
     */
    public LocalTime getTime() {
        return time;
    }

    /**
     * Sets the time.
     *
     * @param time the new time
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setTime(LocalTime time) {
        this.time = time;
        return (J) this;
    }

    /**
     * Renders the time as the clock time string that FullCalendar expects.
     *
     * @return the formatted time
     */
    @JsonValue
    public String jsonRepresentation() {
        return formatter.format(time);
    }
}
