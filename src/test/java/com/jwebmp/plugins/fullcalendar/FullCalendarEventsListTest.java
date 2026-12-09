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

import com.jwebmp.plugins.fullcalendar.options.FullCalendarEvent;
import com.jwebmp.plugins.fullcalendar.options.FullCalendarEventsList;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author GedMarc
 */
public class FullCalendarEventsListTest {

    @Test
    public void serializesSingleEventAsJsonArray() {
        var events = new FullCalendarEventsList();
        events.getEvents().add(new FullCalendarEvent<>().setId("planning-1").setTitle("Planning meeting"));

        var mapper = new ObjectMapper();
        var json = mapper.readTree(events.toString());

        assertTrue(json.isArray());
        assertEquals(1, json.size());
        assertEquals(mapper.readTree("\"planning-1\""), json.get(0).get("id"));
        assertEquals(mapper.readTree("\"Planning meeting\""), json.get(0).get("title"));
    }

    @Test
    public void serializesEmptyEventListAsEmptyJsonArray() {
        var mapper = new ObjectMapper();
        var json = mapper.readTree(new FullCalendarEventsList().toString());

        assertTrue(json.isArray());
        assertEquals(0, json.size());
    }
}
