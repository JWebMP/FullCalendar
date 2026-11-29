package com.jwebmp.plugins.fullcalendar.options.views;

import com.jwebmp.plugins.fullcalendar.options.toolbars.*;

public interface IFullCalendarViewType<J extends Enum<J> & IFullCalendarViewType<J>>
        extends IFullCalendarHeaderToolbarButton<J> {}
