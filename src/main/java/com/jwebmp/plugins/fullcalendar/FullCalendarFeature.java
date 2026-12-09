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
package com.jwebmp.plugins.fullcalendar;

import com.jwebmp.core.Feature;
import com.jwebmp.plugins.fullcalendar.options.*;

/**
 * Adds on a ToolTip, String for custom text using header theme, Div for custom contents
 *
 * @author MMagon
 * @version 1.0
 * @since 2013/01/16
 */
public class FullCalendarFeature extends Feature<FullCalendarFeature, FullCalendarOptions<?>, FullCalendarFeature> {

    /**
     * The full calendar options list
     */
    private FullCalendarOptions<?> options;

    /**
     * Constructs a new Tooltip ComponentFeatureBase for a component. Adds the tooltip text as the Title attribute to the component
     * <p>
     *
     * @param forComponent
     */
    public FullCalendarFeature(FullCalendar forComponent) {
        super("FullCalendarFeature");
        setComponent(forComponent);
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        return super.equals(obj);
    }

    /**
     * Returns all the tooltip options
     * <p>
     *
     * @return
     */
    @Override
    public FullCalendarOptions<?> getOptions() {
        if (options == null) {
            options = new FullCalendarOptions<>();
        }
        return options;
    }

    @Override
    public void assignFunctionsToComponent() {
        String requiredString = getComponent().asBase().getJQueryID() + "fullCalendar(";
        requiredString += getOptions().toString();
        requiredString += ");" + getNewLine();
        addQuery(requiredString);
    }
}
