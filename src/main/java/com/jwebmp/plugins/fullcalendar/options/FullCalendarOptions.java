/*
 * Copyright (C) 2017 GedMarc
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.jwebmp.plugins.fullcalendar.options;

import com.fasterxml.jackson.annotation.*;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import com.guicedee.client.IGuiceContext;
import com.jwebmp.core.base.interfaces.IComponentHierarchyBase;
import com.jwebmp.core.base.servlets.interfaces.IDataComponent;
import com.jwebmp.core.htmlbuilder.javascript.JavaScriptPart;
import com.jwebmp.plugins.fullcalendar.options.enumerations.FullCalendarPlugins;
import com.jwebmp.plugins.fullcalendar.options.resources.*;
import com.jwebmp.plugins.fullcalendar.options.titles.*;
import com.jwebmp.plugins.fullcalendar.options.toolbars.*;

import com.jwebmp.plugins.fullcalendar.options.views.*;
import com.jwebmp.plugins.fullcalendar.options.views.defaults.*;
import jakarta.validation.constraints.NotNull;

import java.time.*;
import java.util.*;

/**
 * All the options
 * <p>
 *
 * @author GedMarc
 * @version 1.0
 * <p>
 * <p>
 * @since Mar 4, 2015
 */
@SuppressWarnings("JavaDoc")
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class FullCalendarOptions<J extends FullCalendarOptions<J>> extends JavaScriptPart<J> implements IDataComponent {
    /**
     * The header
     */
    private FullCalendarHeaderToolBarOptions<?> headerToolbar;
    /**
     * The footer
     */
    private FullCalendarHeaderToolBarOptions<?> footerToolbar;

    /**
     * can click day/week names to navigate views
     */
    private Boolean navLinks;
    /**
     * The grid is editable or not
     */
    private Boolean editable;
    /**
     * The events for this calendar
     */
    private FullCalendarEventsList events;
    /**
     * Renders the calendar with a given theme system.
     * <p>
     * String, default: 'standard'
     * <p>
     * 'standard'
     * Renders a minimal look &amp; feel, the look in most of the demos. Does not require any CSS files beyond the FullCalendar base files.
     * 'bootstrap'
     * Prepares the calendar for a Bootstrap 4 theme. There are other instructions you must follow to get Bootstrap theming working »
     */
    private String themeSystem;

    /**
     * You can specify options that apply only to specific calendar views. Provide separate options objects within the views option, keyed by the name of your view.
     */
    private FullCalendarViews views;
    /**
     * Reads the name field for the name of the initial view
     */
    /**
     * The initial view displayed when the calendar loads (e.g., 'dayGridMonth', 'timeGridWeek').
     * In v6, this is a String representing the view name.
     */
    private String initialView;

    /**
     * The code of the locale to display (e.g., 'en', 'es', 'fr').
     */
    private String locale;

    /**
     * Array of locale codes to prefer in order.
     */
    private List<String> locales;

    /**
     * IANA timezone string (e.g., 'America/New_York', 'UTC', 'Europe/London').
     */
    private String timeZone;

    /**
     * Text direction: 'ltr' or 'rtl'.
     */
    private String direction;

    /**
     * First day of the week (0=Sunday, 1=Monday, etc).
     */
    private Integer firstDay;

    /**
     * Default duration for all-day events.
     */
    private String defaultAllDayEventDuration;

    /**
     * Default duration for timed events.
     */
    private String defaultTimedEventDuration;

    /**
     * Whether new events should be all-day by default.
     */
    private Boolean defaultAllDay;

    /**
     * The current date/time for the calendar.
     */
    private String now;

    /**
     * Determines the text that will be displayed in the headerToolbar’s title.
     */
    private FullCalendarTitleFormat titleFormat;
    /**
     * Determines the separator text when formatting the date range in the toolbar title.
     * <p>
     * String, default: ' \u2013 ' (en dash)
     */
    private String titleRangeSeparator;
    /**
     * Text that will be displayed on buttons of the headerToolbar/footerToolbar.
     */
    private FullCalendarHeaderButtonText<?> buttonText;
    /**
     * Icons that will be displayed in buttons of the headerToolbar/footerToolbar.
     * This setting only takes affect when themeSystem is 'standard'. If you want to change icons when themeSystem is 'bootstrap', use bootstrapFontAwesome instead.
     */
    private FullCalendarHeaderButtonIcons<?> buttonIcons;

    /**
     * Icons that will be displayed in buttons of the headerToolbar/footerToolbar.
     * This setting only takes affect when themeSystem is 'standard'. If you want to change icons when themeSystem is 'bootstrap', use bootstrapFontAwesome instead.
     */
    private FullCalendarHeaderButtonIcons<?> bootstrapFontAwesome;

    private String height;
    private String contentHeight;
    private Double aspectRatio;
    private Boolean expandRows;
    private Boolean handleWindowResize;
    private Integer windowResizeDelay;
    private Boolean stickyHeaderDates;
    private Boolean stickyFooterScrollbar;

    @JsonRawValue
    private List<FullCalendarPlugins> plugins;

    /**
     * The options for the component
     */
    public FullCalendarOptions() {
        // Nothing Needed
    }

    /**
     * The header options. never null
     *
     * @return
     */
    public FullCalendarHeaderToolBarOptions<?> getHeaderToolbar() {
        if (headerToolbar == null) {
            headerToolbar = new FullCalendarHeaderToolBarOptions<>();
        }
        return headerToolbar;
    }

    /**
     * Sets the header
     *
     * @param headerToolbar
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setHeaderToolbar(FullCalendarHeaderToolBarOptions<?> headerToolbar) {
        this.headerToolbar = headerToolbar;
        return (J) this;
    }

    /**
     * The footer of the calendar
     *
     * @return
     */
    public FullCalendarHeaderToolBarOptions<?> getFooterToolbar() {
        if (footerToolbar == null) {
            footerToolbar = new FullCalendarHeaderToolBarOptions<>();
        }
        return footerToolbar;
    }

    /**
     * Sets the footer
     *
     * @param footerToolbar
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setFooterToolbar(FullCalendarHeaderToolBarOptions<?> footerToolbar) {
        this.footerToolbar = footerToolbar;
        return (J) this;
    }

    @NotNull
    @Override
    public StringBuilder renderData() {
        try {
            return new StringBuilder(IGuiceContext.get(ObjectMapper.class).writeValueAsString(getEvents()));
        } catch (JacksonException e) {
            return new StringBuilder();
        }
    }

    /**
     * The events for this calendar
     *
     * @return
     */
    public FullCalendarEventsList getEvents() {
        if (events == null) {
            events = new FullCalendarEventsList();
        }
        return events;
    }

    /**
     * The events for this calendar
     *
     * @param events
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setEvents(FullCalendarEventsList events) {
        this.events = events;
        return (J) this;
    }

    /**
     * can click day/week names to navigate views
     *
     * @return
     */
    public Boolean getNavLinks() {
        return navLinks;
    }

    /**
     * can click day/week names to navigate views
     *
     * @param navLinks
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setNavLinks(Boolean navLinks) {
        this.navLinks = navLinks;
        return (J) this;
    }

    /**
     * The grid is editable or not
     *
     * @return
     */
    public Boolean getEditable() {
        return editable;
    }

    /**
     * The grid is editable or not
     *
     * @param editable
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setEditable(Boolean editable) {
        this.editable = editable;
        return (J) this;
    }

    /**
     * You can specify options that apply only to specific calendar views. Provide separate options objects within the views option, keyed by the name of your view.
     *
     * @return
     */
    public FullCalendarViews getViews() {
        if (views == null) {
            views = new FullCalendarViews();
        }
        return views;
    }

    /**
     * You can specify options that apply only to specific calendar views. Provide separate options objects within the views option, keyed by the name of your view.
     *
     * @param views
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setViews(FullCalendarViews views) {
        this.views = views;
        return (J) this;
    }

    /**
     * The initial view displayed when the calendar loads (e.g., 'dayGridMonth', 'timeGridWeek').
     * Can be a String view name or extracted from a FullCalendarView object.
     *
     * @return
     */
    public String getInitialView() {
        return initialView;
    }

    /**
     * The initial view displayed when the calendar loads as a String view name.
     * Example: 'dayGridMonth', 'timeGridWeek', 'listWeek', etc.
     *
     * @param initialView The view name as a String
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setInitialView(String initialView) {
        this.initialView = initialView;
        return (J) this;
    }

    /**
     * The initial view displayed when the calendar loads using a custom FullCalendarView object.
     * The view's type will be extracted and used as the initial view string.
     *
     * @param initialView A FullCalendarView object with type configuration
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setInitialView(FullCalendarView<?> initialView) {
        if (initialView != null && initialView.getType() != null) {
            this.initialView = initialView.getType().toString();
        }
        return (J) this;
    }

    /**
     * The code of the locale to display.
     *
     * @return
     */
    public String getLocale() {
        return locale;
    }

    /**
     * The code of the locale to display.
     *
     * @param locale
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setLocale(String locale) {
        this.locale = locale;
        return (J) this;
    }

    /**
     * Array of locale codes to prefer.
     *
     * @return
     */
    public List<String> getLocales() {
        return locales;
    }

    /**
     * Array of locale codes to prefer.
     *
     * @param locales
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setLocales(List<String> locales) {
        this.locales = locales;
        return (J) this;
    }

    /**
     * IANA timezone string to display all dates in.
     *
     * @return
     */
    public String getTimeZone() {
        return timeZone;
    }

    /**
     * IANA timezone string to display all dates in. {@code local} and {@code UTC} work as they are. A named zone such as
     * {@code America/New_York} needs a named time zone plugin as well, add
     * {@link FullCalendarPlugins#momentTimezonePlugin} or {@link FullCalendarPlugins#luxon2Plugin}; without one
     * FullCalendar silently treats the named zone as UTC. The events of {@code FullCalendarEvent} carry no offset and so
     * are read as local times of this zone.
     *
     * @param timeZone the time zone to display the dates in
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setTimeZone(String timeZone) {
        this.timeZone = timeZone;
        return (J) this;
    }

    /**
     * Text direction: 'ltr' (left-to-right) or 'rtl' (right-to-left).
     *
     * @return
     */
    public String getDirection() {
        return direction;
    }

    /**
     * Text direction: 'ltr' (left-to-right) or 'rtl' (right-to-left).
     *
     * @param direction
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setDirection(String direction) {
        this.direction = direction;
        return (J) this;
    }

    /**
     * The first day of the week (0=Sunday, 1=Monday, etc).
     *
     * @return
     */
    public Integer getFirstDay() {
        return firstDay;
    }

    /**
     * The first day of the week (0=Sunday, 1=Monday, etc).
     *
     * @param firstDay
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setFirstDay(Integer firstDay) {
        this.firstDay = firstDay;
        return (J) this;
    }

    /**
     * Default duration for all-day events when none is specified.
     *
     * @return
     */
    public String getDefaultAllDayEventDuration() {
        return defaultAllDayEventDuration;
    }

    /**
     * Default duration for all-day events when none is specified.
     *
     * @param defaultAllDayEventDuration
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setDefaultAllDayEventDuration(String defaultAllDayEventDuration) {
        this.defaultAllDayEventDuration = defaultAllDayEventDuration;
        return (J) this;
    }

    /**
     * Default duration for timed events when none is specified.
     *
     * @return
     */
    public String getDefaultTimedEventDuration() {
        return defaultTimedEventDuration;
    }

    /**
     * Default duration for timed events when none is specified.
     *
     * @param defaultTimedEventDuration
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setDefaultTimedEventDuration(String defaultTimedEventDuration) {
        this.defaultTimedEventDuration = defaultTimedEventDuration;
        return (J) this;
    }

    /**
     * Whether new events should be all-day by default.
     *
     * @return
     */
    public Boolean getDefaultAllDay() {
        return defaultAllDay;
    }

    /**
     * Whether new events should be all-day by default.
     *
     * @param defaultAllDay
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setDefaultAllDay(Boolean defaultAllDay) {
        this.defaultAllDay = defaultAllDay;
        return (J) this;
    }

    /**
     * The current date/time to use as "now" for the calendar.
     *
     * @return
     */
    public String getNow() {
        return now;
    }

    /**
     * The current date/time to use as "now" for the calendar.
     *
     * @param now
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setNow(String now) {
        this.now = now;
        return (J) this;
    }

    /**
     * Determines the text that will be displayed in the headerToolbar’s title.
     *
     * @return
     */
    public FullCalendarTitleFormat getTitleFormat() {
        if (titleFormat == null) {
            titleFormat = new FullCalendarTitleFormat();
        }
        return titleFormat;
    }

    /**
     * Determines the text that will be displayed in the headerToolbar’s title.
     *
     * @param titleFormat
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setTitleFormat(FullCalendarTitleFormat titleFormat) {
        this.titleFormat = titleFormat;
        return (J) this;
    }

    /**
     * Determines the separator text when formatting the date range in the toolbar title.
     * <p>
     * String, default: ' \u2013 ' (en dash)
     *
     * @return
     */
    public String getTitleRangeSeparator() {
        return titleRangeSeparator;
    }

    /**
     * Determines the separator text when formatting the date range in the toolbar title.
     * <p>
     * String, default: ' \u2013 ' (en dash)
     *
     * @param titleRangeSeparator
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setTitleRangeSeparator(String titleRangeSeparator) {
        this.titleRangeSeparator = titleRangeSeparator;
        return (J) this;
    }

    /**
     * Text that will be displayed on buttons of the headerToolbar/footerToolbar.
     *
     * @return
     */
    public FullCalendarHeaderButtonText<?> getButtonText() {
        if (buttonText == null) {
            buttonText = new FullCalendarHeaderButtonText<>();
        }
        return buttonText;
    }

    /**
     * Text that will be displayed on buttons of the headerToolbar/footerToolbar.
     *
     * @param buttonText
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setButtonText(FullCalendarHeaderButtonText<?> buttonText) {
        this.buttonText = buttonText;
        return (J) this;
    }

    /**
     * Icons that will be displayed in buttons of the headerToolbar/footerToolbar.
     * This setting only takes affect when themeSystem is 'standard'. If you want to change icons when themeSystem is 'bootstrap', use bootstrapFontAwesome instead.
     *
     * @return
     */
    public FullCalendarHeaderButtonIcons<?> getButtonIcons() {
        if (buttonIcons == null) {
            buttonIcons = new FullCalendarHeaderButtonIcons<>();
        }
        return buttonIcons;
    }

    /**
     * Icons that will be displayed in buttons of the headerToolbar/footerToolbar.
     * This setting only takes affect when themeSystem is 'standard'. If you want to change icons when themeSystem is 'bootstrap', use bootstrapFontAwesome instead.
     *
     * @param buttonIcons
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setButtonIcons(FullCalendarHeaderButtonIcons<?> buttonIcons) {
        this.buttonIcons = buttonIcons;
        return (J) this;
    }

    /**
     * Icons that will be displayed in buttons of the headerToolbar/footerToolbar.
     * This setting only takes affect when themeSystem is 'standard'. If you want to change icons when themeSystem is 'bootstrap', use bootstrapFontAwesome instead.
     *
     * @return
     */
    public FullCalendarHeaderButtonIcons<?> getBootstrapFontAwesome() {
        if (bootstrapFontAwesome == null) {
            bootstrapFontAwesome = new FullCalendarHeaderButtonIcons<>();
        }
        return bootstrapFontAwesome;
    }

    /**
     * Icons that will be displayed in buttons of the headerToolbar/footerToolbar.
     * This setting only takes affect when themeSystem is 'standard'. If you want to change icons when themeSystem is 'bootstrap', use bootstrapFontAwesome instead.
     *
     * @param bootstrapFontAwesome
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setBootstrapFontAwesome(FullCalendarHeaderButtonIcons<?> bootstrapFontAwesome) {
        this.bootstrapFontAwesome = bootstrapFontAwesome;
        return (J) this;
    }

    /**
     * Renders the calendar with a given theme system.
     * <p>
     * String, default: 'standard'
     * <p>
     * 'standard'
     * Renders a minimal look &amp; feel, the look in most of the demos. Does not require any CSS files beyond the FullCalendar base files.
     * 'bootstrap'
     * Prepares the calendar for a Bootstrap 4 theme. There are other instructions you must follow to get Bootstrap theming working »
     *
     * @return
     */
    public String getThemeSystem() {
        return themeSystem;
    }

    /**
     * Renders the calendar with a given theme system.
     * <p>
     * String, default: 'standard'
     * <p>
     * 'standard'
     * Renders a minimal look &amp; feel, the look in most of the demos. Does not require any CSS files beyond the FullCalendar base files.
     * 'bootstrap'
     * Prepares the calendar for a Bootstrap 4 theme. There are other instructions you must follow to get Bootstrap theming working »
     *
     * @param themeSystem
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setThemeSystem(String themeSystem) {
        this.themeSystem = themeSystem;
        return (J) this;
    }

    /**
     * Sets the height of the entire calendar, including header and footer.
     * <p>
     * Integer, "auto", a CSS value like "100%"
     *
     * @return
     */
    public String getHeight() {
        return height;
    }

    /**
     * Sets the height of the entire calendar, including header and footer.
     * <p>
     * Integer, "auto", a CSS value like "100%"
     *
     * @param height
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setHeight(String height) {
        this.height = height;
        return (J) this;
    }

    /**
     * Sets the height of the view area of the calendar.
     * <p>
     * Integer, "auto"
     *
     * @return
     */
    public String getContentHeight() {
        return contentHeight;
    }

    /**
     * Sets the height of the view area of the calendar.
     * <p>
     * Integer, "auto"
     *
     * @param contentHeight
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setContentHeight(String contentHeight) {
        this.contentHeight = contentHeight;
        return (J) this;
    }

    /**
     * Sets the width-to-height aspect ratio of the calendar.
     * <p>
     * Float, default: 1.35
     *
     * @return
     */
    public Double getAspectRatio() {
        return aspectRatio;
    }

    /**
     * Sets the width-to-height aspect ratio of the calendar.
     * <p>
     * Float, default: 1.35
     *
     * @param aspectRatio
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setAspectRatio(Double aspectRatio) {
        this.aspectRatio = aspectRatio;
        return (J) this;
    }

    /**
     * If the rows of a given view don’t take up the entire height, they will expand to fit.
     * <p>
     * Boolean, default: false
     *
     * @return
     */
    public Boolean getExpandRows() {
        return expandRows;
    }

    /**
     * If the rows of a given view don’t take up the entire height, they will expand to fit.
     * <p>
     * Boolean, default: false
     *
     * @param expandRows
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setExpandRows(Boolean expandRows) {
        this.expandRows = expandRows;
        return (J) this;
    }

    /**
     * Whether to automatically resize the calendar when the browser window resizes.
     * <p>
     * Boolean, default: true
     *
     * @return
     */
    public Boolean getHandleWindowResize() {
        return handleWindowResize;
    }

    /**
     * Whether to automatically resize the calendar when the browser window resizes.
     * <p>
     * Boolean, default: true
     *
     * @param handleWindowResize
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setHandleWindowResize(Boolean handleWindowResize) {
        this.handleWindowResize = handleWindowResize;
        return (J) this;
    }

    /**
     * The time the calendar will wait to adjust its size after a window resize occurs, in milliseconds.
     * <p>
     * Integer. default: 100
     *
     * @return
     */
    public Integer getWindowResizeDelay() {
        return windowResizeDelay;
    }

    /**
     * The time the calendar will wait to adjust its size after a window resize occurs, in milliseconds.
     * <p>
     * Integer. default: 100
     *
     * @param windowResizeDelay
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setWindowResizeDelay(Integer windowResizeDelay) {
        this.windowResizeDelay = windowResizeDelay;
        return (J) this;
    }

    /**
     * Whether to fix the date-headers at the top of the calendar to the viewport while scrolling.
     * <p>
     * 'auto' (the default), true, false
     * <p>
     * The default value of 'auto' will look at the height setting and if it is 'auto', meaning the calendar has the potential to be very tall, sticky-header-dates will be activated.
     *
     * @return
     */
    public Boolean getStickyHeaderDates() {
        return stickyHeaderDates;
    }

    /**
     * Whether to fix the date-headers at the top of the calendar to the viewport while scrolling.
     * <p>
     * 'auto' (the default), true, false
     * <p>
     * The default value of 'auto' will look at the height setting and if it is 'auto', meaning the calendar has the potential to be very tall, sticky-header-dates will be activated.
     *
     * @param stickyHeaderDates
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setStickyHeaderDates(Boolean stickyHeaderDates) {
        this.stickyHeaderDates = stickyHeaderDates;
        return (J) this;
    }

    /**
     * Whether to fix the view’s horizontal scrollbar to the bottom of the viewport while scrolling.
     * <p>
     * 'auto' (the default), true, false
     * <p>
     * When a view has horizontal scrollbars, for example, timeline view or the daygrid or timegrid views when the (dayMinWidth) settings is activated, and calendar is within view but the scrollbars are below the fold of the screen, this setting will fix the scrollbar to the bottom of the viewport.
     * <p>
     * The default value of 'auto' will look at the height setting and if it is 'auto', meaning the calendar has the potential to be very tall, sticky-footer-scrollbars will be activated.
     *
     * @return
     */
    public Boolean getStickyFooterScrollbar() {
        return stickyFooterScrollbar;
    }

    /**
     * Whether to fix the view’s horizontal scrollbar to the bottom of the viewport while scrolling.
     * <p>
     * 'auto' (the default), true, false
     * <p>
     * When a view has horizontal scrollbars, for example, timeline view or the daygrid or timegrid views when the (dayMinWidth) settings is activated, and calendar is within view but the scrollbars are below the fold of the screen, this setting will fix the scrollbar to the bottom of the viewport.
     * <p>
     * The default value of 'auto' will look at the height setting and if it is 'auto', meaning the calendar has the potential to be very tall, sticky-footer-scrollbars will be activated.
     *
     * @param stickyFooterScrollbar
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setStickyFooterScrollbar(Boolean stickyFooterScrollbar) {
        this.stickyFooterScrollbar = stickyFooterScrollbar;
        return (J) this;
    }

    private Boolean fixedWeekCount;
    private Boolean showNonCurrentDates;

    /**
     * Determines the number of weeks displayed in a month view.
     * <p>
     * Boolean, default: true
     *
     * @return
     */
    public Boolean getFixedWeekCount() {
        return fixedWeekCount;
    }

    /**
     * Determines the number of weeks displayed in a month view.
     * <p>
     * Boolean, default: true
     *
     * @param fixedWeekCount
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setFixedWeekCount(Boolean fixedWeekCount) {
        this.fixedWeekCount = fixedWeekCount;
        return (J) this;
    }

    /**
     * In month view, whether dates in the previous or next month should be rendered at all.
     * <p>
     * Boolean, default: true
     *
     * @return
     */
    public Boolean getShowNonCurrentDates() {
        return showNonCurrentDates;
    }

    /**
     * In month view, whether dates in the previous or next month should be rendered at all.
     * <p>
     * Boolean, default: true
     *
     * @param showNonCurrentDates
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setShowNonCurrentDates(Boolean showNonCurrentDates) {
        this.showNonCurrentDates = showNonCurrentDates;
        return (J) this;
    }

    private FullCalendarTitleFormatTypes listDayFormat;
    private FullCalendarTitleFormatTypes listDaySideFormat;

    /**
     * A Date Formatter that affects the text on the right side of the day headings in list view.
     *
     * @return
     */
    public FullCalendarTitleFormatTypes getListDayFormat() {
        return listDayFormat;
    }

    /**
     * A Date Formatter that affects the text on the right side of the day headings in list view.
     *
     * @param listDayFormat
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setListDayFormat(FullCalendarTitleFormatTypes listDayFormat) {
        this.listDayFormat = listDayFormat;
        return (J) this;
    }

    /**
     * A Date Formatter that affects the text on the left side of the day headings in list view.
     *
     * @return
     */
    public FullCalendarTitleFormatTypes getListDaySideFormat() {
        return listDaySideFormat;
    }

    /**
     * A Date Formatter that affects the text on the left side of the day headings in list view.
     *
     * @param listDaySideFormat
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setListDaySideFormat(FullCalendarTitleFormatTypes listDaySideFormat) {
        this.listDaySideFormat = listDaySideFormat;
        return (J) this;
    }

    private Integer eventMinHeight;
    private Integer eventShortHeight;
    private Boolean slotEventOverlap;
    private Boolean allDaySlot;

    /**
     * In timeGrid view, the minimum height an event is allowed to be.
     * <p>
     * Number, default: 15
     *
     * @return
     */
    public Integer getEventMinHeight() {
        return eventMinHeight;
    }

    /**
     * In timeGrid view, the minimum height an event is allowed to be.
     * <p>
     * Number, default: 15
     *
     * @param eventMinHeight
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setEventMinHeight(Integer eventMinHeight) {
        this.eventMinHeight = eventMinHeight;
        return (J) this;
    }

    /**
     * In timeGrid view, the height threshold for when an event has a “short” style.
     * <p>
     * Number, default: 30
     *
     * @return
     */
    public Integer getEventShortHeight() {
        return eventShortHeight;
    }

    /**
     * In timeGrid view, the height threshold for when an event has a “short” style.
     * <p>
     * Number, default: 30
     *
     * @param eventShortHeight
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setEventShortHeight(Integer eventShortHeight) {
        this.eventShortHeight = eventShortHeight;
        return (J) this;
    }

    /**
     * Determines if timed events in TimeGrid view should visually overlap.
     * <p>
     * Boolean, default: true
     * <p>
     * When set to true (the default), events will overlap each other. At most half of each event will be obscured:
     *
     * @return
     */
    public Boolean getSlotEventOverlap() {
        return slotEventOverlap;
    }

    /**
     * Determines if timed events in TimeGrid view should visually overlap.
     * <p>
     * Boolean, default: true
     * <p>
     * When set to true (the default), events will overlap each other. At most half of each event will be obscured:
     *
     * @param slotEventOverlap
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setSlotEventOverlap(Boolean slotEventOverlap) {
        this.slotEventOverlap = slotEventOverlap;
        return (J) this;
    }

    /**
     * Determines if the “all-day” slot is displayed at the top of the calendar.
     * <p>
     * Boolean, default: true
     *
     * @return
     */
    public Boolean getAllDaySlot() {
        return allDaySlot;
    }

    /**
     * Determines if the “all-day” slot is displayed at the top of the calendar.
     * <p>
     * Boolean, default: true
     *
     * @param allDaySlot
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setAllDaySlot(Boolean allDaySlot) {
        this.allDaySlot = allDaySlot;
        return (J) this;
    }

    private String resourceGroupField;
    private String resourceAreaWidth;
    private List<FullCalendarResourceAreaColumn> resourceAreaColumns;
    private Boolean resourcesInitiallyExpanded;
    private Integer slotMinWidth;
    private Integer eventMinWidth;

    /**
     * Visually groups resources by certain criteria.
     *
     * @return
     */
    public String getResourceGroupField() {
        return resourceGroupField;
    }

    /**
     * Visually groups resources by certain criteria.
     *
     * @param resourceGroupField
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setResourceGroupField(String resourceGroupField) {
        this.resourceGroupField = resourceGroupField;
        return (J) this;
    }

    /**
     * Determines the width of the area that contains the list of resources.
     * <p>
     * default: "30%"
     *
     * @return
     */
    public String getResourceAreaWidth() {
        return resourceAreaWidth;
    }

    /**
     * Determines the width of the area that contains the list of resources.
     * <p>
     * default: "30%"
     *
     * @param resourceAreaWidth
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setResourceAreaWidth(String resourceAreaWidth) {
        this.resourceAreaWidth = resourceAreaWidth;
        return (J) this;
    }

    /**
     * Turns the resource area from a plain list of titles into a grid of data.
     * <p>
     * An array of objects can be provided, each with information about a column:
     *
     * @return
     */
    public List<FullCalendarResourceAreaColumn> getResourceAreaColumns() {
        return resourceAreaColumns;
    }

    /**
     * Turns the resource area from a plain list of titles into a grid of data.
     * <p>
     * An array of objects can be provided, each with information about a column:
     *
     * @param resourceAreaColumns
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setResourceAreaColumns(List<FullCalendarResourceAreaColumn> resourceAreaColumns) {
        this.resourceAreaColumns = resourceAreaColumns;
        return (J) this;
    }

    /**
     * Whether child resources should be expanded when the view loads.
     * <p>
     * Boolean, default: true
     *
     * @return
     */
    public Boolean getResourcesInitiallyExpanded() {
        return resourcesInitiallyExpanded;
    }

    /**
     * Whether child resources should be expanded when the view loads.
     * <p>
     * Boolean, default: true
     *
     * @param resourcesInitiallyExpanded
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setResourcesInitiallyExpanded(Boolean resourcesInitiallyExpanded) {
        this.resourcesInitiallyExpanded = resourcesInitiallyExpanded;
        return (J) this;
    }

    /**
     * Determines how wide each of the time-axis slots will be. Specified as a number of pixels.
     * <p>
     * When not specified, a reasonable value will be automatically computed.
     *
     * @return
     */
    public Integer getSlotMinWidth() {
        return slotMinWidth;
    }

    /**
     * Determines how wide each of the time-axis slots will be. Specified as a number of pixels.
     * <p>
     * When not specified, a reasonable value will be automatically computed.
     *
     * @param slotMinWidth
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setSlotMinWidth(Integer slotMinWidth) {
        this.slotMinWidth = slotMinWidth;
        return (J) this;
    }

    /**
     * In timeline view, the minimum width an event is allowed to be.
     * <p>
     * Number, default: 30
     *
     * @return
     */
    public Integer getEventMinWidth() {
        return eventMinWidth;
    }

    /**
     * In timeline view, the minimum width an event is allowed to be.
     * <p>
     * Number, default: 30
     *
     * @param eventMinWidth
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setEventMinWidth(Integer eventMinWidth) {
        this.eventMinWidth = eventMinWidth;
        return (J) this;
    }

    private Boolean datesAboveResources;

    /**
     * Determines if resourceTimeGrid or resourceDayGrid views should render their date headings above their resource headings.
     * <p>
     * Boolean, default: false
     *
     * @return
     */
    public Boolean getDatesAboveResources() {
        return datesAboveResources;
    }

    /**
     * Determines if resourceTimeGrid or resourceDayGrid views should render their date headings above their resource headings.
     * <p>
     * Boolean, default: false
     *
     * @param datesAboveResources
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setDatesAboveResources(Boolean datesAboveResources) {
        this.datesAboveResources = datesAboveResources;
        return (J) this;
    }

    private FullCalendarViewDuration duration;
    private Integer dayCount;
    private FullCalendarVisibleRange visibleRange;

    /**
     * Sets the exact duration of a custom view.
     *
     * @return
     */
    public FullCalendarViewDuration getDuration() {
        return duration;
    }

    /**
     * Sets the exact duration of a custom view.
     *
     * @param duration
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setDuration(FullCalendarViewDuration duration) {
        this.duration = duration;
        return (J) this;
    }

    /**
     * Sets the exact date range that is visible in a view.
     *
     * @return
     */
    public FullCalendarVisibleRange getVisibleRange() {
        return visibleRange;
    }

    /**
     * Sets the exact date range that is visible in a view.
     *
     * @param visibleRange
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setVisibleRange(FullCalendarVisibleRange visibleRange) {
        this.visibleRange = visibleRange;
        return (J) this;
    }

    private Boolean weekends;
    private Set<Integer> hiddenDays;
    private Boolean dayHeaders;
    private FullCalendarTitleFormat dayHeaderFormat;
    private Integer dayMinWidth;
    private FullCalendarTimeSlot<?> slotDuration;
    private FullCalendarTimeSlot<?> slotLabelInterval;
    private FullCalendarTitleFormat slotLabelFormat;
    private FullCalendarTimeSlot<?> slotMinTime;
    private FullCalendarTimeSlot<?> slotMaxTime;
    private LocalDateTime scrollTime;
    private Boolean scrollTimeReset;

    /**
     * Number of days to show
     *
     * @return
     */
    public Integer getDayCount() {
        return dayCount;
    }

    /**
     * Number of days to show
     *
     * @param dayCount
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setDayCount(Integer dayCount) {
        this.dayCount = dayCount;
        return (J) this;
    }

    /**
     * Whether to include Saturday/Sunday columns in any of the calendar views.
     * <p>
     * Boolean, default: true
     *
     * @return
     */
    public Boolean getWeekends() {
        return weekends;
    }

    /**
     * Whether to include Saturday/Sunday columns in any of the calendar views.
     * *
     * * Boolean, default: true
     *
     * @param weekends
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setWeekends(Boolean weekends) {
        this.weekends = weekends;
        return (J) this;
    }

    /**
     * Exclude certain days-of-the-week from being displayed.
     * <p>
     * Array, default: []
     * <p>
     * The value is an array of day-of-week indices to hide. Each index is zero-base (Sunday=0) and ranges from 0-6. Example:
     * <p>
     * hiddenDays: [ 2, 4 ] // hide Tuesdays and Thursdays
     * <p>
     * hiddenDays: [ 1, 3, 5 ] // hide Mondays, Wednesdays, and Fridays
     *
     * @return
     */
    public Set<Integer> getHiddenDays() {
        return hiddenDays;
    }

    /**
     * Exclude certain days-of-the-week from being displayed.
     * <p>
     * Array, default: []
     * <p>
     * The value is an array of day-of-week indices to hide. Each index is zero-base (Sunday=0) and ranges from 0-6. Example:
     * <p>
     * hiddenDays: [ 2, 4 ] // hide Tuesdays and Thursdays
     * <p>
     * hiddenDays: [ 1, 3, 5 ] // hide Mondays, Wednesdays, and Fridays
     *
     * @param hiddenDays
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setHiddenDays(Set<Integer> hiddenDays) {
        this.hiddenDays = hiddenDays;
        return (J) this;
    }

    /**
     * Whether the day headers should appear. For the Month, TimeGrid, and DayGrid views.
     * <p>
     * Boolean, default: true
     * <p>
     * The default is to show these column headers, but if you would like to hide them, especially if you have a single-day view and you feel the column header is unnecessary, you can set it to false.
     *
     * @return
     */
    public Boolean getDayHeaders() {
        return dayHeaders;
    }

    /**
     * Whether the day headers should appear. For the Month, TimeGrid, and DayGrid views.
     * <p>
     * Boolean, default: true
     * <p>
     * The default is to show these column headers, but if you would like to hide them, especially if you have a single-day view and you feel the column header is unnecessary, you can set it to false.
     *
     * @param dayHeaders
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setDayHeaders(Boolean dayHeaders) {
        this.dayHeaders = dayHeaders;
        return (J) this;
    }

    /**
     * Determines the text that will be displayed on the calendar’s column headings.
     * <p>
     * Date Formatter, default:
     * <p>
     * // like 'Mon', for month view
     * { weekday: 'short' }
     * <p>
     * // like 'Mon 9/7', for week views
     * { weekday: 'short', month: 'numeric', day: 'numeric', omitCommas: true }
     * <p>
     * // like 'Monday', for day views
     * { weekday: 'long' }
     * As noted above, each view has a specific default. Get fine-tuned control with View-Specific Options. A single string alone will set the value for all views.
     *
     * @return
     */
    public FullCalendarTitleFormat getDayHeaderFormat() {
        return dayHeaderFormat;
    }

    /**
     * Determines the text that will be displayed on the calendar’s column headings.
     * <p>
     * Date Formatter, default:
     * <p>
     * // like 'Mon', for month view
     * { weekday: 'short' }
     * <p>
     * // like 'Mon 9/7', for week views
     * { weekday: 'short', month: 'numeric', day: 'numeric', omitCommas: true }
     * <p>
     * // like 'Monday', for day views
     * { weekday: 'long' }
     * As noted above, each view has a specific default. Get fine-tuned control with View-Specific Options. A single string alone will set the value for all views.
     *
     * @param dayHeaderFormat
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setDayHeaderFormat(FullCalendarTitleFormat dayHeaderFormat) {
        this.dayHeaderFormat = dayHeaderFormat;
        return (J) this;
    }

    /**
     * If specified, when the calendar gets narrow enough where day cells can no longer meet their dayMinWidth, horizontal scrollbars will appear.
     * <p>
     * number of pixels, undefined
     * <p>
     * For vertical resource view, daygrid view, and timegrid view.
     *
     * @return
     */
    public Integer getDayMinWidth() {
        return dayMinWidth;
    }

    /**
     * If specified, when the calendar gets narrow enough where day cells can no longer meet their dayMinWidth, horizontal scrollbars will appear.
     * <p>
     * number of pixels, undefined
     * <p>
     * For vertical resource view, daygrid view, and timegrid view.
     *
     * @param dayMinWidth
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setDayMinWidth(Integer dayMinWidth) {
        this.dayMinWidth = dayMinWidth;
        return (J) this;
    }

    /**
     * The frequency for displaying time slots.
     * <p>
     * Duration, default: '00:30:00' (30 minutes)
     *
     * @return
     */
    public FullCalendarTimeSlot<?> getSlotDuration() {
        return slotDuration;
    }

    /**
     * The frequency for displaying time slots.
     * <p>
     * Duration, default: '00:30:00' (30 minutes)
     *
     * @param slotDuration
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setSlotDuration(FullCalendarTimeSlot<?> slotDuration) {
        this.slotDuration = slotDuration;
        return (J) this;
    }

    /**
     * The frequency that the time slots should be labelled with text.
     * <p>
     * Duration
     * <p>
     * If not specified, a reasonable value will be automatically computed based on slotDuration. When specifying this option, give a Duration-ish input, like "01:00" or {hours:1}. This will cause the header labels to appear on the hour marks, even if slotDuration was hypothetically 15 or 30 minutes long.
     *
     * @return
     */
    public FullCalendarTimeSlot<?> getSlotLabelInterval() {
        return slotLabelInterval;
    }

    /**
     * The frequency that the time slots should be labelled with text.
     * <p>
     * Duration
     * <p>
     * If not specified, a reasonable value will be automatically computed based on slotDuration. When specifying this option, give a Duration-ish input, like "01:00" or {hours:1}. This will cause the header labels to appear on the hour marks, even if slotDuration was hypothetically 15 or 30 minutes long.
     *
     * @param slotLabelInterval
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setSlotLabelInterval(FullCalendarTimeSlot<?> slotLabelInterval) {
        this.slotLabelInterval = slotLabelInterval;
        return (J) this;
    }

    /**
     * Determines the text that will be displayed within a time slot.
     * <p>
     * Date Formatter, default:
     * <p>
     * {
     * hour: 'numeric',
     * minute: '2-digit',
     * omitZeroMinute: true,
     * meridiem: 'short'
     * }
     * The default English value will produce times that look like 5pm and 5:30pm.
     * <p>
     * Timeline View
     * For Timeline view, one string can be given for creating a single header row, or an array of strings can be given to create multiple tiers of header rows.
     * <p>
     * slotLabelFormat: [
     * { month: 'long', year: 'numeric' }, // top level of text
     * { weekday: 'short' } // lower level of text
     * ]
     *
     * @return
     */
    public FullCalendarTitleFormat getSlotLabelFormat() {
        return slotLabelFormat;
    }

    /**
     * Determines the text that will be displayed within a time slot.
     * <p>
     * Date Formatter, default:
     * <p>
     * {
     * hour: 'numeric',
     * minute: '2-digit',
     * omitZeroMinute: true,
     * meridiem: 'short'
     * }
     * The default English value will produce times that look like 5pm and 5:30pm.
     * <p>
     * Timeline View
     * For Timeline view, one string can be given for creating a single header row, or an array of strings can be given to create multiple tiers of header rows.
     * <p>
     * slotLabelFormat: [
     * { month: 'long', year: 'numeric' }, // top level of text
     * { weekday: 'short' } // lower level of text
     * ]
     *
     * @param slotLabelFormat
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setSlotLabelFormat(FullCalendarTitleFormat slotLabelFormat) {
        this.slotLabelFormat = slotLabelFormat;
        return (J) this;
    }

    /**
     * Determines the first time slot that will be displayed for each day.
     * <p>
     * Duration, default: "00:00:00"
     * <p>
     * The default "00:00:00" means the start time will be at the very beginning of the day (midnight).
     * <p>
     * Determines the first time slot, even when the scrollbars have been scrolled all the way back.
     *
     * @return
     */
    public FullCalendarTimeSlot<?> getSlotMinTime() {
        return slotMinTime;
    }

    /**
     * Determines the first time slot that will be displayed for each day.
     * <p>
     * Duration, default: "00:00:00"
     * <p>
     * The default "00:00:00" means the start time will be at the very beginning of the day (midnight).
     * <p>
     * Determines the first time slot, even when the scrollbars have been scrolled all the way back.
     *
     * @param slotMinTime
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setSlotMinTime(FullCalendarTimeSlot<?> slotMinTime) {
        this.slotMinTime = slotMinTime;
        return (J) this;
    }

    /**
     * Determines the last time slot that will be displayed for each day. In line with the discussion about the Event object, it is important to stress that this should be specified as an exclusive end time.
     * <p>
     * Duration, default: "24:00:00"
     * <p>
     * The default "24:00:00" means the end time will be at the very end of the day (midnight).
     * <p>
     * Determines the last slot, even when the scrollbars have been scrolled all the way back.
     *
     * @return
     */
    public FullCalendarTimeSlot<?> getSlotMaxTime() {
        return slotMaxTime;
    }

    /**
     * Determines the last time slot that will be displayed for each day. In line with the discussion about the Event object, it is important to stress that this should be specified as an exclusive end time.
     * <p>
     * Duration, default: "24:00:00"
     * <p>
     * The default "24:00:00" means the end time will be at the very end of the day (midnight).
     * <p>
     * Determines the last slot, even when the scrollbars have been scrolled all the way back.
     *
     * @param slotMaxTime
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setSlotMaxTime(FullCalendarTimeSlot<?> slotMaxTime) {
        this.slotMaxTime = slotMaxTime;
        return (J) this;
    }

    /**
     * Determines how far forward the scroll pane is initially scrolled.
     * <p>
     * Duration, default: '06:00:00' (6am)
     * <p>
     * The user will be able to scroll back to see events before this time. If you want to prevent users from doing this, use the slotMinTime option instead.
     * <p>
     * By default, scrollTime is reapplied to the view whenever the date range changes. To disable this, set scrollTimeReset to false.
     *
     * @return
     */
    public LocalDateTime getScrollTime() {
        return scrollTime;
    }

    /**
     * Determines how far forward the scroll pane is initially scrolled.
     * <p>
     * Duration, default: '06:00:00' (6am)
     * <p>
     * The user will be able to scroll back to see events before this time. If you want to prevent users from doing this, use the slotMinTime option instead.
     * <p>
     * By default, scrollTime is reapplied to the view whenever the date range changes. To disable this, set scrollTimeReset to false.
     *
     * @param scrollTime
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setScrollTime(LocalDateTime scrollTime) {
        this.scrollTime = scrollTime;
        return (J) this;
    }

    /**
     * Whether the view should scroll to scrollTime every time the date range changes.
     * <p>
     * Boolean, default: true
     * <p>
     * By default, whenever the date range changes either via the API or the end-user clicking prev/next, the scroll is reset. Set scrollTimeReset to false to disable this behavior.
     *
     * @return
     */
    public Boolean getScrollTimeReset() {
        return scrollTimeReset;
    }

    /**
     * Whether the view should scroll to scrollTime every time the date range changes.
     * <p>
     * Boolean, default: true
     * <p>
     * By default, whenever the date range changes either via the API or the end-user clicking prev/next, the scroll is reset. Set scrollTimeReset to false to disable this behavior.
     *
     * @param scrollTimeReset
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setScrollTimeReset(Boolean scrollTimeReset) {
        this.scrollTimeReset = scrollTimeReset;
        return (J) this;
    }

    private LocalDate initialDate;
    private FullCalendarVisibleRange validRange;

    /**
     * he initial date displayed when the calendar first loads.
     * <p>
     * Date
     * <p>
     * When not specified, this value defaults to the current date.
     * <p>
     * This value can be anything that can parse into a Date, including an ISO8601 date string like "2014-02-01".
     *
     * @return
     */
    public LocalDate getInitialDate() {
        return initialDate;
    }

    /**
     * he initial date displayed when the calendar first loads.
     * <p>
     * Date
     * <p>
     * When not specified, this value defaults to the current date.
     * <p>
     * This value can be anything that can parse into a Date, including an ISO8601 date string like "2014-02-01".
     *
     * @param initialDate
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setInitialDate(LocalDate initialDate) {
        this.initialDate = initialDate;
        return (J) this;
    }

    /**
     * Limits which dates the user can navigate to and where events can go.
     * <p>
     * Object
     * <p>
     * Dates outside of the valid range will be grayed-out. The user will not be able to drag or resize events into these areas.
     * <p>
     * The prev/next buttons in the headerToolbar will be grayed out to prevent the user from navigating to an invalid range.
     * <p>
     * The validRange property can have start and end properties. You may specify one without specifying the other to create an open-ended range.
     *
     * @return
     */
    public FullCalendarVisibleRange getValidRange() {
        return validRange;
    }

    /**
     * Limits which dates the user can navigate to and where events can go.
     * <p>
     * Object
     * <p>
     * Dates outside of the valid range will be grayed-out. The user will not be able to drag or resize events into these areas.
     * <p>
     * The prev/next buttons in the headerToolbar will be grayed out to prevent the user from navigating to an invalid range.
     * <p>
     * The validRange property can have start and end properties. You may specify one without specifying the other to create an open-ended range.
     *
     * @param validRange
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setValidRange(FullCalendarVisibleRange validRange) {
        this.validRange = validRange;
        return (J) this;
    }

    private Boolean weekNumbers;
    private String weekNumberCalculation;
    private String weekText;
    private String weekTextLong;
    private FullCalendarTitleFormat weekNumberFormat;

    /**
     * Determines if week numbers should be displayed on the calendar.
     * <p>
     * Boolean, default: false
     * <p>
     * If set to true, week numbers will be displayed on the side of each row of days in Month/DayGrid views as well as at the top-left corner of the TimeGrid views. View a simple demo.
     * <p>
     * By default, FullCalendar will use the current locale’s week number calculation method. To display other types of week numbers, see weekNumberCalculation.
     *
     * @return
     */
    public Boolean getWeekNumbers() {
        return weekNumbers;
    }

    /**
     * Determines if week numbers should be displayed on the calendar.
     * <p>
     * Boolean, default: false
     * <p>
     * If set to true, week numbers will be displayed on the side of each row of days in Month/DayGrid views as well as at the top-left corner of the TimeGrid views. View a simple demo.
     * <p>
     * By default, FullCalendar will use the current locale’s week number calculation method. To display other types of week numbers, see weekNumberCalculation.
     *
     * @param weekNumbers
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setWeekNumbers(Boolean weekNumbers) {
        this.weekNumbers = weekNumbers;
        return (J) this;
    }

    /**
     * weekNumberCalculation
     * The method for calculating week numbers that are displayed with the weekNumbers setting.
     * <p>
     * "local" (default), "ISO", or a function
     * <p>
     * Specifying "local" causes the locale-specific calculation to be used, as determined by the calendar’s locale setting. This is the default.
     * <p>
     * Specifiying "ISO" results in ISO8601 week numbers. Specifying "ISO" changes the default value of firstDay to 1 (Monday).
     * <p>
     * You may also specify a function, which must accept a single Date and return an integer week number.
     *
     * @return
     */
    public String getWeekNumberCalculation() {
        return weekNumberCalculation;
    }

    /**
     * weekNumberCalculation
     * The method for calculating week numbers that are displayed with the weekNumbers setting.
     * <p>
     * "local" (default), "ISO", or a function
     * <p>
     * Specifying "local" causes the locale-specific calculation to be used, as determined by the calendar’s locale setting. This is the default.
     * <p>
     * Specifiying "ISO" results in ISO8601 week numbers. Specifying "ISO" changes the default value of firstDay to 1 (Monday).
     * <p>
     * You may also specify a function, which must accept a single Date and return an integer week number.
     *
     * @param weekNumberCalculation
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setWeekNumberCalculation(String weekNumberCalculation) {
        this.weekNumberCalculation = weekNumberCalculation;
        return (J) this;
    }

    /**
     * The heading text for week numbers. Also affects weeks in date formatting.
     * <p>
     * String, default: "W"
     * <p>
     * This text will go above the week number column in the DayGrid views. It will go alongside the week number text in the top-left cell for TimeGrid views.
     * <p>
     * The default value will change based on the current locale.
     *
     * @return
     */
    public String getWeekText() {
        return weekText;
    }

    /**
     * The heading text for week numbers. Also affects weeks in date formatting.
     * <p>
     * String, default: "W"
     * <p>
     * This text will go above the week number column in the DayGrid views. It will go alongside the week number text in the top-left cell for TimeGrid views.
     * <p>
     * The default value will change based on the current locale.
     *
     * @param weekText
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setWeekText(String weekText) {
        this.weekText = weekText;
        return (J) this;
    }

    /**
     * Like weekText but only used when the date-formatting week setting is set to 'long'.
     * <p>
     * String, default: "Week"
     *
     * @return
     */
    public String getWeekTextLong() {
        return weekTextLong;
    }

    /**
     * Like weekText but only used when the date-formatting week setting is set to 'long'.
     * <p>
     * String, default: "Week"
     *
     * @param weekTextLong
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setWeekTextLong(String weekTextLong) {
        this.weekTextLong = weekTextLong;
        return (J) this;
    }

    /**
     * Controls the week number text.
     * <p>
     * Date Formatter, default: { week: 'narrow' }
     * <p>
     * The formatted text depends on weekText.
     * <p>
     * If set to { week: 'short' }, and weekText is set to "W", a value like "W 6" will be outputted.
     * <p>
     * If set to { week: 'narrow' }, and weekText is set to "W", a value like "W6" will be outputted.
     * <p>
     * If set to { week: 'numeric' }, a plain numeric value like "6" will be outputted.
     *
     * @return
     */
    public FullCalendarTitleFormat getWeekNumberFormat() {
        return weekNumberFormat;
    }

    /**
     * Controls the week number text.
     * <p>
     * Date Formatter, default: { week: 'narrow' }
     * <p>
     * The formatted text depends on weekText.
     * <p>
     * If set to { week: 'short' }, and weekText is set to "W", a value like "W 6" will be outputted.
     * <p>
     * If set to { week: 'narrow' }, and weekText is set to "W", a value like "W6" will be outputted.
     * <p>
     * If set to { week: 'numeric' }, a plain numeric value like "6" will be outputted.
     *
     * @param weekNumberFormat
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setWeekNumberFormat(FullCalendarTitleFormat weekNumberFormat) {
        this.weekNumberFormat = weekNumberFormat;
        return (J) this;
    }

    private Boolean nowIndicator;

    /**
     * Whether or not to display a marker indicating the current time.
     * <p>
     * Boolean. default: false
     * <p>
     * The indicator will automatically reposition itself while the user is viewing the calendar.
     * <p>
     * When set to true in one of the TimeGrid views (view live demo):
     *
     * @return
     */
    public Boolean getNowIndicator() {
        return nowIndicator;
    }

    /**
     * Whether or not to display a marker indicating the current time.
     * <p>
     * Boolean. default: false
     * <p>
     * The indicator will automatically reposition itself while the user is viewing the calendar.
     * <p>
     * When set to true in one of the TimeGrid views (view live demo):
     *
     * @param nowIndicator
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setNowIndicator(Boolean nowIndicator) {
        this.nowIndicator = nowIndicator;
        return (J) this;
    }

    private List<FullCalendarBusinessHours> businessHours;

    /**
     * Emphasizes certain time slots on the calendar. By default, Monday-Friday, 9am-5pm.
     * <p>
     * boolean / object / array. default: false
     * <p>
     * If true, the default business hours will be emphasized (view live demo). If false (the default), there will be no emphasis.
     * <p>
     * An object may be given to render business hours with fine-grain control over the days/hours. The object may have any of the following properties:
     *
     * @return
     */
    public List<FullCalendarBusinessHours> getBusinessHours() {
        return businessHours;
    }

    /**
     * Sets the business hours.
     *
     * @param businessHours the new business hours
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setBusinessHours(List<FullCalendarBusinessHours> businessHours) {
        this.businessHours = businessHours;
        return (J) this;
    }

    private Boolean eventStartEditable;
    private Boolean eventResizableFromStart;
    private Boolean eventDurationEditable;
    private Boolean eventResourceEditable;
    private Boolean droppable;

    private Integer eventDragMinDistance;
    private Integer dragRevertDuration;

    private Boolean dragScroll;
    private String snapDuration;
    private Boolean allDayMaintainDuration;

    private Integer longPressDelay;
    private Integer eventLongPressDelay;
    private Integer selectLongPressDelay;

    /**
     * For touch devices, the amount of time the user must hold down before an event becomes draggable or a date becomes selectable.
     * <p>
     * Integer, default: 1000 (1 second)
     * <p>
     * This value is specified in milliseconds.
     * <p>
     * Only applicable when the calendar is being used on a touch device. Otherwise, there is no delay.
     * <p>
     * This setting controls event dragging and date selecting. For further granularity, please see the following settings:
     *
     * @return
     */
    public Integer getLongPressDelay() {
        return longPressDelay;
    }

    /**
     * For touch devices, the amount of time the user must hold down before an event becomes draggable or a date becomes selectable.
     * <p>
     * Integer, default: 1000 (1 second)
     * <p>
     * This value is specified in milliseconds.
     * <p>
     * Only applicable when the calendar is being used on a touch device. Otherwise, there is no delay.
     * <p>
     * This setting controls event dragging and date selecting. For further granularity, please see the following settings:
     *
     * @param longPressDelay
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setLongPressDelay(Integer longPressDelay) {
        this.longPressDelay = longPressDelay;
        return (J) this;
    }

    /**
     * For touch devices, the amount of time the user must hold down before an event becomes draggable.
     * <p>
     * Integer, default: 1000 (1 second)
     * <p>
     * This value is specified in milliseconds. If not specified, it falls back to longPressDelay.
     * <p>
     * Only applicable when the calendar is being used on a touch device. Otherwise, there is no delay.
     *
     * @return
     */
    public Integer getEventLongPressDelay() {
        return eventLongPressDelay;
    }

    /**
     * For touch devices, the amount of time the user must hold down before an event becomes draggable.
     * <p>
     * Integer, default: 1000 (1 second)
     * <p>
     * This value is specified in milliseconds. If not specified, it falls back to longPressDelay.
     * <p>
     * Only applicable when the calendar is being used on a touch device. Otherwise, there is no delay.
     *
     * @param eventLongPressDelay
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setEventLongPressDelay(Integer eventLongPressDelay) {
        this.eventLongPressDelay = eventLongPressDelay;
        return (J) this;
    }

    /**
     * For touch devices, the amount of time the user must hold down before a date becomes selectable.
     * <p>
     * Integer, default: 1000 (1 second)
     * <p>
     * This value is specified in milliseconds. If not specified, it falls back to longPressDelay.
     * <p>
     * Only applicable when the calendar is being used on a touch device. Otherwise, there is no delay.
     *
     * @return
     */
    public Integer getSelectLongPressDelay() {
        return selectLongPressDelay;
    }

    /**
     * For touch devices, the amount of time the user must hold down before a date becomes selectable.
     * <p>
     * Integer, default: 1000 (1 second)
     * <p>
     * This value is specified in milliseconds. If not specified, it falls back to longPressDelay.
     * <p>
     * Only applicable when the calendar is being used on a touch device. Otherwise, there is no delay.
     *
     * @param selectLongPressDelay
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setSelectLongPressDelay(Integer selectLongPressDelay) {
        this.selectLongPressDelay = selectLongPressDelay;
        return (J) this;
    }

    /**
     * Allow events’ start times to be editable through dragging.
     * <p>
     * Boolean, default: true
     * <p>
     * You must enable the interaction plugin before using this setting. See code samples on the editable article »
     * <p>
     * This option can be overridden on a per-source basis with the startEditable Event Source Object option or on a per-event basis with the startEditable Event Object option.
     *
     * @return
     */
    public Boolean getEventStartEditable() {
        return eventStartEditable;
    }

    /**
     * Allow events’ start times to be editable through dragging.
     * <p>
     * Boolean, default: true
     * <p>
     * You must enable the interaction plugin before using this setting. See code samples on the editable article »
     * <p>
     * This option can be overridden on a per-source basis with the startEditable Event Source Object option or on a per-event basis with the startEditable Event Object option.
     *
     * @param eventStartEditable
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setEventStartEditable(Boolean eventStartEditable) {
        this.eventStartEditable = eventStartEditable;
        return (J) this;
    }

    /**
     * Whether the user can resize an event from its starting edge.
     * <p>
     * true or false (default)
     * <p>
     * By default, the user cannot.
     *
     * @return
     */
    public Boolean getEventResizableFromStart() {
        return eventResizableFromStart;
    }

    /**
     * Whether the user can resize an event from its starting edge.
     * <p>
     * true or false (default)
     * <p>
     * By default, the user cannot.
     *
     * @param eventResizableFromStart
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setEventResizableFromStart(Boolean eventResizableFromStart) {
        this.eventResizableFromStart = eventResizableFromStart;
        return (J) this;
    }

    /**
     * Allow events’ durations to be editable through resizing.
     * <p>
     * Boolean, default: true
     * <p>
     * You must enable the interaction plugin before using this setting. See code samples on the editable article
     * <p>
     * This option can be overridden on a per-source basis with the durationEditable Event Source Object option or on a per-event basis with the durationEditable Event Object option.
     *
     * @return
     */
    public Boolean getEventDurationEditable() {
        return eventDurationEditable;
    }

    /**
     * Allow events’ durations to be editable through resizing.
     * <p>
     * Boolean, default: true
     * <p>
     * You must enable the interaction plugin before using this setting. See code samples on the editable article
     * <p>
     * This option can be overridden on a per-source basis with the durationEditable Event Source Object option or on a per-event basis with the durationEditable Event Object option.
     *
     * @param eventDurationEditable
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setEventDurationEditable(Boolean eventDurationEditable) {
        this.eventDurationEditable = eventDurationEditable;
        return (J) this;
    }

    /**
     * Determines whether the user can drag events between resources.
     * <p>
     * Boolean
     * <p>
     * The default value is inherited from the master editable flag, which is false by default.
     * <p>
     * You must enable the interaction plugin before using this setting. See code samples on the editable article
     * <p>
     * A variation of this property called resourceEditable can be set on an Event Object for more granular control:
     *
     * @return
     */
    public Boolean getEventResourceEditable() {
        return eventResourceEditable;
    }

    /**
     * Determines whether the user can drag events between resources.
     * <p>
     * Boolean
     * <p>
     * The default value is inherited from the master editable flag, which is false by default.
     * <p>
     * You must enable the interaction plugin before using this setting. See code samples on the editable article
     * <p>
     * A variation of this property called resourceEditable can be set on an Event Object for more granular control:
     *
     * @param eventResourceEditable
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setEventResourceEditable(Boolean eventResourceEditable) {
        this.eventResourceEditable = eventResourceEditable;
        return (J) this;
    }

    /**
     * Determines if external draggable elements or events from other calendars can be dropped onto the calendar.
     * <p>
     * Boolean, default: false
     * <p>
     * It’s important to enable this setting if you want to use the drop callback or the eventReceive callback.
     *
     * @return
     */
    public Boolean getDroppable() {
        return droppable;
    }

    /**
     * Determines if external draggable elements or events from other calendars can be dropped onto the calendar.
     * <p>
     * Boolean, default: false
     * <p>
     * It’s important to enable this setting if you want to use the drop callback or the eventReceive callback.
     *
     * @param droppable
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setDroppable(Boolean droppable) {
        this.droppable = droppable;
        return (J) this;
    }

    /**
     * How many pixels the user’s mouse/touch must move before an event drag activates.
     * <p>
     * Integer, default: 5
     *
     * @return
     */
    public Integer getEventDragMinDistance() {
        return eventDragMinDistance;
    }

    /**
     * How many pixels the user’s mouse/touch must move before an event drag activates.
     * <p>
     * Integer, default: 5
     *
     * @param eventDragMinDistance
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setEventDragMinDistance(Integer eventDragMinDistance) {
        this.eventDragMinDistance = eventDragMinDistance;
        return (J) this;
    }

    /**
     * Time it takes for an event to revert to its original position after an unsuccessful drag.
     * <p>
     * Integer, default: 500
     * <p>
     * Time is in milliseconds (1 second = 1000 milliseconds).
     *
     * @return
     */
    public Integer getDragRevertDuration() {
        return dragRevertDuration;
    }

    /**
     * Time it takes for an event to revert to its original position after an unsuccessful drag.
     * <p>
     * Integer, default: 500
     * <p>
     * Time is in milliseconds (1 second = 1000 milliseconds).
     *
     * @param dragRevertDuration
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setDragRevertDuration(Integer dragRevertDuration) {
        this.dragRevertDuration = dragRevertDuration;
        return (J) this;
    }

    /**
     * Whether to automatically scoll the scroll-containers during event drag-and-drop and date selecting.
     * <p>
     * Boolean, default: true
     * <p>
     * If enabled, the scroll container will automatically scroll once the mouse gets close to the edge.
     *
     * @return
     */
    public Boolean getDragScroll() {
        return dragScroll;
    }

    /**
     * Whether to automatically scoll the scroll-containers during event drag-and-drop and date selecting.
     * <p>
     * Boolean, default: true
     * <p>
     * If enabled, the scroll container will automatically scroll once the mouse gets close to the edge.
     *
     * @param dragScroll
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setDragScroll(Boolean dragScroll) {
        this.dragScroll = dragScroll;
        return (J) this;
    }

    /**
     * The time interval at which a dragged event will snap to the time axis. Also affects the granularity at which selections can be made.
     * <p>
     * Duration (ISO 8601 format, e.g., '00:15:00' for 15 minutes)
     * <p>
     * The default value will be whatever slotDuration is, which defaults to half an hour.
     *
     * @return
     */
    public String getSnapDuration() {
        return snapDuration;
    }

    /**
     * The time interval at which a dragged event will snap to the time axis. Also affects the granularity at which selections can be made.
     * <p>
     * Duration (ISO 8601 format, e.g., '00:15:00' for 15 minutes)
     * <p>
     * The default value will be whatever slotDuration is, which defaults to half an hour.
     *
     * @param snapDuration
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setSnapDuration(String snapDuration) {
        this.snapDuration = snapDuration;
        return (J) this;
    }

    /**
     * Determines how an event’s duration should be mutated when it is dragged from a timed section to an all-day section and vice versa.
     * <p>
     * true or false (the default)
     * <p>
     * When true, the duration will remain roughly the same before and after it is dragged to/from an all-day section. “Roughly” because if an event has a duration with hourly precision, it will be rounded down to the nearest whole-day.
     * <p>
     * When false, the default, the event’s duration will be reset to defaultAllDayEventDuration (probably one day) if it is being dropped in an all-day section or defaultTimedEventDuration (probably one hour) if it is being dropped in a timed section.
     *
     * @return
     */
    public Boolean getAllDayMaintainDuration() {
        return allDayMaintainDuration;
    }

    /**
     * Determines how an event’s duration should be mutated when it is dragged from a timed section to an all-day section and vice versa.
     * <p>
     * true or false (the default)
     * <p>
     * When true, the duration will remain roughly the same before and after it is dragged to/from an all-day section. “Roughly” because if an event has a duration with hourly precision, it will be rounded down to the nearest whole-day.
     * <p>
     * When false, the default, the event’s duration will be reset to defaultAllDayEventDuration (probably one day) if it is being dropped in an all-day section or defaultTimedEventDuration (probably one hour) if it is being dropped in a timed section.
     *
     * @param allDayMaintainDuration
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setAllDayMaintainDuration(Boolean allDayMaintainDuration) {
        this.allDayMaintainDuration = allDayMaintainDuration;
        return (J) this;
    }

    private String schedulerLicenseKey;

    /**
     * Returns the scheduler license key.
     *
     * @return the scheduler license key, null when it was not set
     */
    public String getSchedulerLicenseKey() {
        return schedulerLicenseKey;
    }

    /**
     * Sets the scheduler license key.
     *
     * @param schedulerLicenseKey the new scheduler license key
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setSchedulerLicenseKey(String schedulerLicenseKey) {
        this.schedulerLicenseKey = schedulerLicenseKey;
        return (J) this;
    }

    private Integer eventMaxStack;

    /**
     * Returns the event max stack.
     *
     * @return the event max stack, null when it was not set
     */
    public Integer getEventMaxStack() {
        return eventMaxStack;
    }

    /**
     * Sets the event max stack.
     *
     * @param eventMaxStack the new event max stack
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setEventMaxStack(Integer eventMaxStack) {
        this.eventMaxStack = eventMaxStack;
        return (J) this;
    }

    private String resourceOrder;

    /**
     * Returns the resource order.
     *
     * @return the resource order, null when it was not set
     */
    public String getResourceOrder() {
        return resourceOrder;
    }

    /**
     * Sets the resource order.
     *
     * @param resourceOrder the new resource order
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setResourceOrder(String resourceOrder) {
        this.resourceOrder = resourceOrder;
        return (J) this;
    }

    private String resourceAreaHeaderContent;

    /**
     * Returns the resource area header content.
     *
     * @return the resource area header content, null when it was not set
     */
    public String getResourceAreaHeaderContent() {
        return resourceAreaHeaderContent;
    }

    /**
     * Sets the resource area header content.
     *
     * @param resourceAreaHeaderContent the new resource area header content
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setResourceAreaHeaderContent(String resourceAreaHeaderContent) {
        this.resourceAreaHeaderContent = resourceAreaHeaderContent;
        return (J) this;
    }

    // Allows injecting HTML into the resource area header using FullCalendar's resourceAreaHeaderDidMount hook
    @JsonRawValue
    private String resourceAreaHeaderDidMount;

    /**
     * Returns the resource area header did mount.
     *
     * @return the resource area header did mount, null when it was not set
     */
    public String getResourceAreaHeaderDidMount() {
        return resourceAreaHeaderDidMount;
    }

    /**
     * Sets the resource area header html.
     *
     * @param component the new resource area header html
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setResourceAreaHeaderHtml(IComponentHierarchyBase<?, ?> component) {
        component.asBase().setTiny(true);
        return setResourceAreaHeaderHtml(component.toString(true));
    }

    /**
     * Convenience: set the resource area header to a block of HTML.
     * Behind the scenes this sets FullCalendar's resourceAreaHeaderDidMount to assign innerHTML.
     * Note: the provided HTML is inserted as-is; do not include Angular bindings.
     */
    @SuppressWarnings("unchecked")
    public J setResourceAreaHeaderHtml(String html) {
        // When using HTML/didMount, ensure the string-based content is disabled to avoid duplicate headers
        this.resourceAreaHeaderContent = null;
        if (html == null) {
            this.resourceAreaHeaderDidMount = null;
            return (J) this;
        }
        // Escape backticks to safely wrap in a JS template string
        String safeHtml = html.replace("`", "\\`");
        this.resourceAreaHeaderDidMount = "(arg) => { const el = arg.el; el.innerHTML = `" + safeHtml + "`; }";
        return (J) this;
    }

    /**
     * Expert mode: provide a raw JavaScript function body for resourceAreaHeaderDidMount.
     * Example: (arg) => { arg.el.textContent = 'My Header'; }
     */
    @SuppressWarnings("unchecked")
    public J setResourceAreaHeaderDidMount(String resourceAreaHeaderDidMount) {
        // Using didMount should suppress string-based header content to prevent duplicate rendering
        this.resourceAreaHeaderContent = null;
        this.resourceAreaHeaderDidMount = resourceAreaHeaderDidMount;
        return (J) this;
    }

    private Boolean selectable;

    /**
     * Returns the selectable.
     *
     * @return the selectable, null when it was not set
     */
    public Boolean getSelectable() {
        return selectable;
    }

    /**
     * Sets the selectable.
     *
     * @param selectable the new selectable
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setSelectable(Boolean selectable) {
        this.selectable = selectable;
        return (J) this;
    }

    @JsonRawValue
    private String select;

    @JsonRawValue
    private String eventClick;

    @JsonRawValue
    private String dateClick;

    @JsonRawValue
    private String drop;

    @JsonRawValue
    private String eventDrop;

    @JsonRawValue
    private String eventReceive;

    @JsonRawValue
    private String eventResize;

    /**
     * Returns the select.
     *
     * @return the select, null when it was not set
     */
    public String getSelect() {
        return select;
    }

    /**
     * Sets the select.
     *
     * @param select the new select
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setSelect(String select) {
        this.select = select;
        return (J) this;
    }

    /**
     * Returns the event click.
     *
     * @return the event click, null when it was not set
     */
    public String getEventClick() {
        return eventClick;
    }

    /**
     * Sets the event click.
     *
     * @param eventClick the new event click
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setEventClick(String eventClick) {
        this.eventClick = eventClick;
        return (J) this;
    }

    /**
     * Returns the date click.
     *
     * @return the date click, null when it was not set
     */
    public String getDateClick() {
        return dateClick;
    }

    /**
     * Sets the date click.
     *
     * @param dateClick the new date click
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setDateClick(String dateClick) {
        this.dateClick = dateClick;
        return (J) this;
    }

    /**
     * Returns the drop.
     *
     * @return the drop, null when it was not set
     */
    public String getDrop() {
        return drop;
    }

    /**
     * Sets the drop.
     *
     * @param drop the new drop
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setDrop(String drop) {
        this.drop = drop;
        return (J) this;
    }

    /**
     * Returns the event drop.
     *
     * @return the event drop, null when it was not set
     */
    public String getEventDrop() {
        return eventDrop;
    }

    /**
     * Sets the event drop.
     *
     * @param eventDrop the new event drop
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setEventDrop(String eventDrop) {
        this.eventDrop = eventDrop;
        return (J) this;
    }

    /**
     * Returns the event receive.
     *
     * @return the event receive, null when it was not set
     */
    public String getEventReceive() {
        return eventReceive;
    }

    /**
     * Sets the event receive.
     *
     * @param eventReceive the new event receive
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setEventReceive(String eventReceive) {
        this.eventReceive = eventReceive;
        return (J) this;
    }

    /**
     * Returns the event resize.
     *
     * @return the event resize, null when it was not set
     */
    public String getEventResize() {
        return eventResize;
    }

    /**
     * Sets the event resize.
     *
     * @param eventResize the new event resize
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setEventResize(String eventResize) {
        this.eventResize = eventResize;
        return (J) this;
    }

    /**
     * Callback for when an event drag starts.
     * Receives event drag start information.
     * Example: (info) => { console.log('Drag started:', info.event.title); }
     */
    @JsonRawValue
    private String eventDragStart;

    /**
     * Returns the event drag start.
     *
     * @return the event drag start, null when it was not set
     */
    public String getEventDragStart() {
        return eventDragStart;
    }

    /**
     * Sets the event drag start.
     *
     * @param eventDragStart the new event drag start
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setEventDragStart(String eventDragStart) {
        this.eventDragStart = eventDragStart;
        return (J) this;
    }

    /**
     * Callback for when an event drag stops.
     * Called after eventDrop if the event was dropped successfully.
     * Receives event drag stop information.
     * Example: (info) => { console.log('Drag stopped:', info.event.title); }
     */
    @JsonRawValue
    private String eventDragStop;

    /**
     * Returns the event drag stop.
     *
     * @return the event drag stop, null when it was not set
     */
    public String getEventDragStop() {
        return eventDragStop;
    }

    /**
     * Sets the event drag stop.
     *
     * @param eventDragStop the new event drag stop
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setEventDragStop(String eventDragStop) {
        this.eventDragStop = eventDragStop;
        return (J) this;
    }

    /**
     * Callback for when an event resize starts.
     * Receives event resize start information.
     * Example: (info) => { console.log('Resize started:', info.event.title); }
     */
    @JsonRawValue
    private String eventResizeStart;

    /**
     * Returns the event resize start.
     *
     * @return the event resize start, null when it was not set
     */
    public String getEventResizeStart() {
        return eventResizeStart;
    }

    /**
     * Sets the event resize start.
     *
     * @param eventResizeStart the new event resize start
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setEventResizeStart(String eventResizeStart) {
        this.eventResizeStart = eventResizeStart;
        return (J) this;
    }

    /**
     * Callback for when an event resize stops.
     * Called after eventResize if the event was resized successfully.
     * Receives event resize stop information.
     * Example: (info) => { console.log('Resize stopped:', info.event.title); }
     */
    @JsonRawValue
    private String eventResizeStop;

    /**
     * Returns the event resize stop.
     *
     * @return the event resize stop, null when it was not set
     */
    public String getEventResizeStop() {
        return eventResizeStop;
    }

    /**
     * Sets the event resize stop.
     *
     * @param eventResizeStop the new event resize stop
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setEventResizeStop(String eventResizeStop) {
        this.eventResizeStop = eventResizeStop;
        return (J) this;
    }

    /**
     * Controls which preset rendering style events use.
     * Options: 'auto' (default), 'block', 'list-item', 'background', 'inverse-background', 'none'
     * Example: 'background' renders events as background fills.
     */
    private String eventDisplay;

    /**
     * Returns the event display.
     *
     * @return the event display, null when it was not set
     */
    public String getEventDisplay() {
        return eventDisplay;
    }

    /**
     * Sets the event display.
     *
     * @param eventDisplay the new event display
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setEventDisplay(String eventDisplay) {
        this.eventDisplay = eventDisplay;
        return (J) this;
    }

    /**
     * Setting to true will cause all events to be focusable/tabbable.
     * By default, only events with an event.url property are tabbable.
     * Can be set per-event via event.interactive property.
     */
    private Boolean eventInteractive;

    /**
     * Returns the event interactive.
     *
     * @return the event interactive, null when it was not set
     */
    public Boolean getEventInteractive() {
        return eventInteractive;
    }

    /**
     * Sets the event interactive.
     *
     * @param eventInteractive the new event interactive
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setEventInteractive(Boolean eventInteractive) {
        this.eventInteractive = eventInteractive;
        return (J) this;
    }

    /**
     * Determines which events can be dropped/moved to the calendar.
     * Can be a function that returns true/false, or a string with CSS selector.
     * Example: (dragEvent) => dragEvent.extendedProps.allowed === true
     */
    @JsonRawValue
    private String dropAccept;

    /**
     * Returns the drop accept.
     *
     * @return the drop accept, null when it was not set
     */
    public String getDropAccept() {
        return dropAccept;
    }

    /**
     * Sets the drop accept.
     *
     * @param dropAccept the new drop accept
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setDropAccept(String dropAccept) {
        this.dropAccept = dropAccept;
        return (J) this;
    }

    /**
     * Determines if and how events can overlap on the calendar.
     * Can be a function or boolean value.
     * Example: false prevents overlaps
     */
    @JsonRawValue
    private String eventOverlap;

    /**
     * Returns the event overlap.
     *
     * @return the event overlap, null when it was not set
     */
    public String getEventOverlap() {
        return eventOverlap;
    }

    /**
     * Sets the event overlap.
     *
     * @param eventOverlap the new event overlap
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setEventOverlap(String eventOverlap) {
        this.eventOverlap = eventOverlap;
        return (J) this;
    }

    /**
     * Constrains where events can be dragged/resized.
     * Can be a constraint ID, business hours key, or function.
     * Example: 'businessHours' restricts to business hours.
     */
    @JsonRawValue
    private String eventConstraint;

    /**
     * Returns the event constraint.
     *
     * @return the event constraint, null when it was not set
     */
    public String getEventConstraint() {
        return eventConstraint;
    }

    /**
     * Sets the event constraint.
     *
     * @param eventConstraint the new event constraint
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setEventConstraint(String eventConstraint) {
        this.eventConstraint = eventConstraint;
        return (J) this;
    }

    /**
     * Text for the "more" link when dayMaxEvents or dayMaxEventRows limits events.
     * Can include %d placeholder for event count.
     * Example: '+%d more' displays as '+2 more' for 2 hidden events.
     */
    private String moreLinkText;

    /**
     * Returns the more link text.
     *
     * @return the more link text, null when it was not set
     */
    public String getMoreLinkText() {
        return moreLinkText;
    }

    /**
     * Sets the more link text.
     *
     * @param moreLinkText the new more link text
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setMoreLinkText(String moreLinkText) {
        this.moreLinkText = moreLinkText;
        return (J) this;
    }

    /**
     * CSS class names to apply to the more-link element.
     * Can be a string of class names (space-separated) or an array.
     * Example: 'text-primary font-bold'
     */
    private String moreLinkClassNames;

    /**
     * Returns the more link class names.
     *
     * @return the more link class names, null when it was not set
     */
    public String getMoreLinkClassNames() {
        return moreLinkClassNames;
    }

    /**
     * Sets the more link class names.
     *
     * @param moreLinkClassNames the new more link class names
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setMoreLinkClassNames(String moreLinkClassNames) {
        this.moreLinkClassNames = moreLinkClassNames;
        return (J) this;
    }

    /**
     * Callback triggered when the more-link is clicked.
     * Can return a view name to navigate or be a custom function.
     * Options: 'popover' (default), 'week', 'day', view name, or function.
     * Example: (info) => { console.log('More link clicked for', info.date); }
     */
    @JsonRawValue
    private String moreLinkClick;

    /**
     * Returns the more link click.
     *
     * @return the more link click, null when it was not set
     */
    public String getMoreLinkClick() {
        return moreLinkClick;
    }

    /**
     * Sets the more link click.
     *
     * @param moreLinkClick the new more link click
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setMoreLinkClick(String moreLinkClick) {
        this.moreLinkClick = moreLinkClick;
        return (J) this;
    }

    /**
     * Callback for when external events are dropped on the calendar.
     * Allows custom handling of dropped external items.
     * Example: (info) => { console.log('Event received:', info.event); }
     */
    @JsonRawValue
    private String eventLeave;

    /**
     * Returns the event leave.
     *
     * @return the event leave, null when it was not set
     */
    public String getEventLeave() {
        return eventLeave;
    }

    /**
     * Sets the event leave.
     *
     * @param eventLeave the new event leave
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setEventLeave(String eventLeave) {
        this.eventLeave = eventLeave;
        return (J) this;
    }

    /**
     * Adds a plugin to the plugins of the calendar.
     *
     * @param view the plugin to add
     * @return this
     */
    public FullCalendarOptions<?> addPlugin(FullCalendarPlugins view) {
        getPlugins().add(view);
        return this;
    }

    /**
     * Returns the plugins.
     *
     * @return the plugins, null when it was not set
     */
    public List<FullCalendarPlugins> getPlugins() {
        if (plugins == null) {
            plugins = new ArrayList<>();
        }
        return plugins;
    }

    /**
     * Sets the plugins.
     *
     * @param plugins the new plugins
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setPlugins(List<FullCalendarPlugins> plugins) {
        this.plugins = plugins;
        return (J) this;
    }
}
