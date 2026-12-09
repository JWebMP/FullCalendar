package com.jwebmp.plugins.fullcalendar.options.views;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;
import com.guicedee.modules.services.jsonrepresentation.IJsonRepresentation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class FullCalendarViews implements IJsonRepresentation<FullCalendarViews> {
    @JsonIgnore
    private List<FullCalendarView<?>> views = new ArrayList<>();

    /**
     * Adds a view; a view with the same name replaces the earlier one when rendered.
     *
     * @param view the view to add
     * @return this
     */
    public FullCalendarViews addView(FullCalendarView<?> view) {
        views.add(view);
        return this;
    }

    /**
     * Returns the views by name, in the order they were added, which is the JSON shape of the {@code views} option.
     *
     * @return the views by name
     */
    @JsonValue
    public Map<String, FullCalendarView<?>> viewsMap() {
        Map<String, FullCalendarView<?>> viewsMap = new LinkedHashMap<>();
        for (FullCalendarView<?> view : views) {
            viewsMap.put(view.getName(), view);
        }
        return viewsMap;
    }
}
