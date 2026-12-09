package com.jwebmp.plugins.fullcalendar.options.enumerations;

/**
 * The FullCalendar plugins a calendar can enable through {@code FullCalendarOptions.addPlugin}. A constant renders as
 * the identifier the generated component imports from the matching {@code @fullcalendar/*} package.
 */
public enum FullCalendarPlugins {
    /** Month and day grid views ({@code @fullcalendar/daygrid}). */
    dayGridPlugin,
    /** Week and day time grid views ({@code @fullcalendar/timegrid}). */
    timeGridPlugin,
    /** List views ({@code @fullcalendar/list}). */
    listPlugin,
    /** Selection, date clicks, dragging and resizing ({@code @fullcalendar/interaction}). */
    interactionPlugin,
    /** Bootstrap 5 theming ({@code @fullcalendar/bootstrap5}). */
    bootstrap5Plugin,
    /** Resource timeline views. Identifier only; the Premium package comes with {@code full-calendar-pro}. */
    resourceTimelinePlugin,
    /** Resource day grid views. Identifier only; the Premium package comes with {@code full-calendar-pro}. */
    resourceDayGridPlugin,
    /** Resource time grid views. Identifier only; the Premium package comes with {@code full-calendar-pro}. */
    resourceTimeGridPlugin,
    /**
     * Named time zones through Moment Timezone ({@code @fullcalendar/moment-timezone}). Without a named time zone
     * plugin FullCalendar treats a named {@code timeZone} such as {@code America/New_York} as UTC.
     */
    momentTimezonePlugin,
    /**
     * Named time zones through Luxon 2 ({@code @fullcalendar/luxon2}). Without a named time zone plugin FullCalendar
     * treats a named {@code timeZone} such as {@code America/New_York} as UTC.
     */
    luxon2Plugin,
}
