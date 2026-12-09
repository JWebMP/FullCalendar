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
package com.jwebmp.plugins.fullcalendar.options.toolbars;

import com.fasterxml.jackson.annotation.*;
import com.jwebmp.core.htmlbuilder.javascript.*;

/**
 * buttonIcons
 * <p>
 * Determines which icons are displayed in buttons of the header.
 * <p>
 * Object, default:
 * {
 * prev: 'left-single-arrow',
 * next: 'right-single-arrow',
 * prevYear: 'left-double-arrow',
 * nextYear: 'right-double-arrow'
 * }
 * This setting only takes affect when theme is false. If you want to change icons when theme is true, use themeButtonIcons instead.
 * <p>
 * A hash must be supplied that maps button names (from the header) to icon strings. These icon string are transformed into classNames which are styled by FullCalendar's CSS.
 * <p>
 * If a button does not have an entry, it falls back to using buttonText.
 * <p>
 * If you would prefer not to display any icons and would rather use buttonText instead, you can set the buttonIcons option to false.
 *
 * @author GedMarc
 * @since 04 Feb 2017
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class FullCalendarHeaderButtonText<J extends FullCalendarHeaderButtonText<J>> extends JavaScriptPart<J> {

    /**
     * The class name for the previous item icon
     */
    private String today;
    /**
     * The class name for the next item icon
     */
    private String month;
    /**
     * The previous year icon class
     */
    private String week;
    /**
     * The next year icon class
     */
    private String day;
    /**
     * The next year icon class
     */
    private String list;
    /**
     * Constructs a new button icon configuration
     */
    public FullCalendarHeaderButtonText() {
        // Nothing Needed
    }

    /**
     * Gets the previous class icon
     *
     * @return
     */
    public String getToday() {
        return today;
    }

    /**
     * Sets the previous class icon
     *
     * @param today
     *
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setToday(String today) {
        this.today = today;
        return (J) this;
    }

    /**
     * Gets the next class icon
     *
     * @return
     */
    public String getMonth() {
        return month;
    }

    /**
     * Sets the next class icon
     *
     * @param month
     *
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setMonth(String month) {
        this.month = month;
        return (J) this;
    }

    /**
     * Gets the previous year provider
     *
     * @return
     */
    public String getWeek() {
        return week;
    }

    /**
     * Sets the previous year provider
     *
     * @param week
     *
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setWeek(String week) {
        this.week = week;
        return (J) this;
    }

    /**
     * Gets the next year class icon
     *
     * @return
     */
    public String getDay() {
        return day;
    }

    /**
     * Sets the next year class icon
     *
     * @param day
     *
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setDay(String day) {
        this.day = day;
        return (J) this;
    }

    /**
     * Text that will be displayed on buttons of the headerToolbar/footerToolbar.
     * @return
     */
    public String getList() {
        return list;
    }

    /**
     * Text that will be displayed on buttons of the headerToolbar/footerToolbar.
     * @param list
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setList(String list) {
        this.list = list;
        return (J) this;
    }
}
