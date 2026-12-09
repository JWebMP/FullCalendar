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
import com.jwebmp.core.htmlbuilder.javascript.JavaScriptPart;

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
public class FullCalendarHeaderButtonIcons<J extends FullCalendarHeaderButtonIcons<J>> extends JavaScriptPart<J> {

    /**
     * The class name for the previous item icon
     */
    private String prev;
    /**
     * The class name for the next item icon
     */
    private String next;
    /**
     * The previous year icon class
     */
    private String prevYear;
    /**
     * The next year icon class
     */
    private String nextYear;

    /**
     * Constructs a new button icon configuration
     */
    public FullCalendarHeaderButtonIcons() {
        // Nothing Needed
    }

    /**
     * Gets the previous class icon
     *
     * @return
     */
    public String getPrev() {
        return prev;
    }

    /**
     * Sets the previous class icon
     *
     * @param prev
     *
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setPrev(String prev) {
        this.prev = prev;
        return (J) this;
    }

    /**
     * Gets the next class icon
     *
     * @return
     */
    public String getNext() {
        return next;
    }

    /**
     * Sets the next class icon
     *
     * @param next
     *
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setNext(String next) {
        this.next = next;
        return (J) this;
    }

    /**
     * Gets the previous year provider
     *
     * @return
     */
    public String getPrevYear() {
        return prevYear;
    }

    /**
     * Sets the previous year provider
     *
     * @param prevYear
     *
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setPrevYear(String prevYear) {
        this.prevYear = prevYear;
        return (J) this;
    }

    /**
     * Gets the next year class icon
     *
     * @return
     */
    public String getNextYear() {
        return nextYear;
    }

    /**
     * Sets the next year class icon
     *
     * @param nextYear
     *
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setNextYear(String nextYear) {
        this.nextYear = nextYear;
        return (J) this;
    }
}
