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
package com.jwebmp.plugins.fullcalendar.options.enumerations;

import com.jwebmp.plugins.fullcalendar.options.toolbars.IFullCalendarHeaderToolbarButton;

import static com.guicedee.modules.services.jsonrepresentation.json.StaticStrings.STRING_SPACE;

/**
 * @author GedMarc
 * @since 04 Feb 2017
 */
public enum FullCalendarHeaderParts implements IFullCalendarHeaderToolbarButton<FullCalendarHeaderParts> {
    /**
     * text containing the current month/week/day
     */
    title,
    /**
     * button for moving the calendar back one month/week/day
     */
    prev,
    /**
     * button for moving the calendar forward one month/week/day
     */
    next,
    /**
     * button for moving the calendar back on year
     */
    prevYear,
    /**
     * button for moving the calendar forward one year
     */
    nextYear,
    /**
     * button for moving the calendar to the current month/week/day
     */
    today,
    /**
     * A space between
     */
    space,
    /**
     * A month button to be shown
     */
    month,
    /**
     * The agenda week to be shown
     */
    agendaWeek,
    /**
     * The agenda day to be shown
     */
    agendaDay,
    /**
     * The list week to be shown
     */
    listWeek;

    /**
     * Any data for this enumeration
     */
    private String data;

    FullCalendarHeaderParts() {
        // Nothing needed
    }

    /**
     * Returns the data of this enum
     *
     * @return
     */
    public String getData() {
        return this.data;
    }

    /**
     * Sets the data of this enumeration
     *
     * @param data
     * @return
     */
    public FullCalendarHeaderParts setData(String data) {
        this.data = data;
        return this;
    }

    /**
     * returns the name
     *
     * @return
     */
    @Override
    public String toString() {
        if (this == space) {
            return STRING_SPACE;
        }
        return name();
    }
}
