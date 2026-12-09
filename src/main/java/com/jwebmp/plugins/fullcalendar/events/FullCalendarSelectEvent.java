package com.jwebmp.plugins.fullcalendar.events;

import tools.jackson.databind.ObjectMapper;
import com.guicedee.client.IGuiceContext;
import com.jwebmp.core.base.ajax.AjaxCall;
import com.jwebmp.core.base.ajax.AjaxResponse;
import com.jwebmp.core.events.click.ClickAdapter;
import io.smallrye.mutiny.Uni;

import java.util.LinkedHashMap;

import static com.guicedee.modules.services.jsonrepresentation.ObjectBinderKeys.DefaultObjectMapper;

public abstract class FullCalendarSelectEvent extends ClickAdapter<FullCalendarSelectEvent> {
    public FullCalendarSelectEvent() {}

    /**
     * Called when a range of dates is selected on the calendar.
     *
     * @param call the call that carries the selection
     * @param response the response to add results to
     * @param selectEvent the selected range
     */
    public abstract void onSelect(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarSelectEventInfo selectEvent);

    @Override
    public Uni<Void> onClick(AjaxCall<?> call, AjaxResponse<?> response) {
        LinkedHashMap map = (LinkedHashMap) call.getUnknownFields().get("infoObj");
        if (map == null) {
            // a payload without the selection can not be handled; ignore it instead of failing with a NullPointerException
            return Uni.createFrom().voidItem();
        }
        ObjectMapper mapper = IGuiceContext.get(DefaultObjectMapper);
        FullCalendarSelectEventInfo<?> el = mapper.convertValue(map, FullCalendarSelectEventInfo.class);
        el.updateDates();
        onSelect(call, response, el);
        return Uni.createFrom().voidItem();
    }
}
