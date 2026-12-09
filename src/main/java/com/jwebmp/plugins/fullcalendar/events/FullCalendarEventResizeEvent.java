package com.jwebmp.plugins.fullcalendar.events;

import tools.jackson.databind.ObjectMapper;
import com.guicedee.client.IGuiceContext;
import com.jwebmp.core.base.ajax.AjaxCall;
import com.jwebmp.core.base.ajax.AjaxResponse;
import com.jwebmp.core.events.click.ClickAdapter;
import io.smallrye.mutiny.Uni;

import java.util.LinkedHashMap;

import static com.guicedee.modules.services.jsonrepresentation.ObjectBinderKeys.DefaultObjectMapper;

public abstract class FullCalendarEventResizeEvent extends ClickAdapter<FullCalendarEventResizeEvent> {
    public FullCalendarEventResizeEvent() {}

    /**
     * Called when an event of the calendar is resized.
     *
     * @param call the call that carries the resize
     * @param response the response to add results to
     * @param oldEvent the event before the resize
     * @param selectEvent the event after the resize
     */
    public abstract void onEventResize(
            AjaxCall<?> call,
            AjaxResponse<?> response,
            FullCalendarEventInfo oldEvent,
            FullCalendarEventInfo selectEvent);

    @Override
    public Uni<Void> onClick(AjaxCall<?> call, AjaxResponse<?> response) {
        LinkedHashMap map = (LinkedHashMap) call.getUnknownFields().get("infoObj");
        if (map == null) {
            return Uni.createFrom().voidItem();
        }
        LinkedHashMap<String, String> info = (LinkedHashMap<String, String>) map.get("event");
        LinkedHashMap<String, String> info2 = (LinkedHashMap<String, String>) map.get("oldEvent");
        if (info == null || info2 == null) {
            // a payload without the event and the old event can not be handled; ignore it instead of failing with a NullPointerException
            return Uni.createFrom().voidItem();
        }

        ObjectMapper mapper = IGuiceContext.get(DefaultObjectMapper);
        FullCalendarEventInfo<?> el = mapper.convertValue(info, FullCalendarEventInfo.class);
        FullCalendarEventInfo<?> el2 = mapper.convertValue(info2, FullCalendarEventInfo.class);
        el.updateDates();
        el2.updateDates();
        onEventResize(call, response, el2, el);
        return Uni.createFrom().voidItem();
    }
}
