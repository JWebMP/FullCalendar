/*
 * Copyright (C) 2017 GedMarc
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package com.jwebmp.plugins.fullcalendar;

import com.guicedee.client.IGuiceContext;
import com.jwebmp.core.base.angular.client.services.interfaces.INgApp;
import com.jwebmp.core.base.angular.services.compiler.TypeScriptCompiler;
import com.jwebmp.plugins.fullcalendar.options.FullCalendarEvent;
import com.jwebmp.plugins.fullcalendar.options.FullCalendarEventsList;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import static com.jwebmp.core.base.angular.client.services.interfaces.AnnotationUtils.getTsFilename;
import static com.jwebmp.core.base.angular.client.services.interfaces.IComponent.getClassDirectory;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author GedMarc
 */
public class FullCalendarEventsListTest {

    public static void main(String[] args) {
        IGuiceContext.instance().inject();
    }

    public FullCalendarEventsListTest() {}

    @Test
    public void testAppSearch() throws IOException, InterruptedException {
        IGuiceContext.instance().inject();
        for (INgApp<?> app : TypeScriptCompiler.getAllApps()) {
            TypeScriptCompiler compiler = new TypeScriptCompiler(app);

            System.out.println("Generating @NgApp (" + getTsFilename(app.getClass()) + ") " + "in folder "
                    + getClassDirectory(app.getClass()));
            System.out.println("================");
            //	compiler.renderAppTS(app);
            System.out.println("================");
        }
        TimeUnit.SECONDS.sleep(2L);
    }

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
