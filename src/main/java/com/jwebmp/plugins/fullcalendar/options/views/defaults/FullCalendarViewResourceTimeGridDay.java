package com.jwebmp.plugins.fullcalendar.options.views.defaults;

import com.fasterxml.jackson.annotation.*;
import com.jwebmp.core.base.angular.client.annotations.angular.NgDataType;
import com.jwebmp.core.base.angular.client.services.interfaces.INgDataType;
import com.jwebmp.plugins.fullcalendar.options.views.*;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
@NgDataType
public class FullCalendarViewResourceTimeGridDay extends FullCalendarView<FullCalendarViewResourceTimeGridDay>
        implements INgDataType<FullCalendarViewResourceTimeGridDay> {
    public FullCalendarViewResourceTimeGridDay() {
        setType(FullCalendarDefaultViews.resourceTimeGridDay);
    }
}
