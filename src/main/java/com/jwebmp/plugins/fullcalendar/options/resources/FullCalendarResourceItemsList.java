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
package com.jwebmp.plugins.fullcalendar.options.resources;

import com.fasterxml.jackson.annotation.*;
import com.jwebmp.core.base.angular.client.annotations.angular.*;
import com.jwebmp.core.base.angular.client.services.interfaces.*;
import com.jwebmp.core.htmlbuilder.javascript.*;

import java.util.*;

/**
 * @author GedMarc
 * @since 05 Feb 2017
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
@NgDataType
public class FullCalendarResourceItemsList extends JavaScriptPart<FullCalendarResourceItemsList>
        implements INgDataType<FullCalendarResourceItemsList> {

    /**
     * A list of calendar events
     */
    private List<FullCalendarResourceItem> resources;

    /**
     * Returns the list of calendar events
     *
     * @return
     */
    @JsonValue
    public List<FullCalendarResourceItem> getResources() {
        if (resources == null) {
            resources = new ArrayList<>();
        }

        return resources;
    }

    /**
     * Sets the list of calendar events
     *
     * @param resources
     */
    public void setResources(List<FullCalendarResourceItem> resources) {
        this.resources = resources;
    }
}
