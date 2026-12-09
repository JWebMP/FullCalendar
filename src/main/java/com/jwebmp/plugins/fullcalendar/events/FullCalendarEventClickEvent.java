package com.jwebmp.plugins.fullcalendar.events;

import tools.jackson.databind.ObjectMapper;
import com.guicedee.client.IGuiceContext;
import com.jwebmp.core.base.ajax.AjaxCall;
import com.jwebmp.core.base.ajax.AjaxResponse;
import com.jwebmp.core.events.click.ClickAdapter;
import io.smallrye.mutiny.Uni;

import java.util.LinkedHashMap;

import static com.guicedee.modules.services.jsonrepresentation.ObjectBinderKeys.DefaultObjectMapper;

public abstract class FullCalendarEventClickEvent extends ClickAdapter<FullCalendarEventClickEvent> {
    public FullCalendarEventClickEvent() {}

    /**
     * Called when an event of the calendar is clicked.
     *
     * @param call the call that carries the click
     * @param response the response to add results to
     * @param selectEvent the clicked event
     */
    public abstract void onEventClick(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarEventInfo selectEvent);

    @Override
    public Uni<Void> onClick(AjaxCall<?> call, AjaxResponse<?> response) {
        LinkedHashMap map = (LinkedHashMap) call.getUnknownFields().get("infoObj");
        LinkedHashMap<String, String> info = map == null ? null : (LinkedHashMap<String, String>) map.get("event");
        if (info == null) {
            // a payload without the event can not be handled; ignore it instead of failing with a NullPointerException
            return Uni.createFrom().voidItem();
        }

        ObjectMapper mapper = IGuiceContext.get(DefaultObjectMapper);
        FullCalendarEventInfo<?> el = mapper.convertValue(info, FullCalendarEventInfo.class);
        el.updateDates();
        onEventClick(call, response, el);
        return Uni.createFrom().voidItem();
    }
}
