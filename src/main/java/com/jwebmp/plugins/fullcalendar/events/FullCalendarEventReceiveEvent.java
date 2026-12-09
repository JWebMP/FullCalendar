package com.jwebmp.plugins.fullcalendar.events;

import tools.jackson.databind.ObjectMapper;
import com.guicedee.client.IGuiceContext;
import com.jwebmp.core.base.ajax.AjaxCall;
import com.jwebmp.core.base.ajax.AjaxResponse;
import com.jwebmp.core.events.click.ClickAdapter;
import io.smallrye.mutiny.Uni;

import java.util.Map;

import static com.guicedee.modules.services.jsonrepresentation.ObjectBinderKeys.DefaultObjectMapper;

public abstract class FullCalendarEventReceiveEvent extends ClickAdapter<FullCalendarEventReceiveEvent> {
    public FullCalendarEventReceiveEvent() {}

    /**
     * Called when an external event is dropped on the calendar and becomes an event.
     *
     * @param call the call that carries the drop
     * @param response the response to add results to
     * @param selectEvent the received event
     */
    public abstract void onEventReceive(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarEventInfo selectEvent);

    @Override
    public Uni<Void> onClick(AjaxCall<?> call, AjaxResponse<?> response) {
        Map<String, Object> infoObj = (Map<String, Object>) call.getUnknownFields().get("infoObj");
        Object info = infoObj == null ? null : infoObj.get("event");
        if (info == null) {
            // a payload without the event can not be handled; ignore it instead of failing with a NullPointerException
            return Uni.createFrom().voidItem();
        }
        ObjectMapper mapper = IGuiceContext.get(DefaultObjectMapper);
        FullCalendarEventInfo<?> el = mapper.convertValue(info, FullCalendarEventInfo.class);
        el.updateDates();
        onEventReceive(call, response, el);
        return Uni.createFrom().voidItem();
    }
}
