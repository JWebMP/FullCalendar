package com.jwebmp.plugins.fullcalendar.events;

import tools.jackson.databind.*;
import com.guicedee.client.IGuiceContext;

import com.jwebmp.core.base.ajax.*;
import com.jwebmp.core.events.click.*;
import io.smallrye.mutiny.Uni;

import java.util.*;

import static com.guicedee.modules.services.jsonrepresentation.ObjectBinderKeys.*;

public class FullCalendarDateClickEvent extends ClickAdapter<FullCalendarDateClickEvent> {
    public FullCalendarDateClickEvent() {}

    /**
     * Called when a date of the calendar is clicked. Override to handle the click; the default does nothing.
     *
     * @param call the call that carries the click
     * @param response the response to add results to
     * @param dateClickEvent the clicked date, null when the browser sent no click information
     */
    public void onDateClick(
            AjaxCall<?> call, AjaxResponse<?> response, FullCalendarDateClickEventInfo dateClickEvent) {}

    @Override
    public Uni<Void> onClick(AjaxCall<?> call, AjaxResponse<?> response) {
        LinkedHashMap map = (LinkedHashMap) call.getUnknownFields().get("infoObj");
        // LinkedHashMap<String, String> info = (LinkedHashMap<String, String>) map.get("event");
        ObjectMapper mapper = IGuiceContext.get(DefaultObjectMapper);
        FullCalendarDateClickEventInfo<?> el = mapper.convertValue(map, FullCalendarDateClickEventInfo.class);
        if (el != null) el.updateDates();
        onDateClick(call, response, el);
        return Uni.createFrom().voidItem();
    }
}
