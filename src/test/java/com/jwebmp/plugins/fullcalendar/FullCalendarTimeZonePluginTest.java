package com.jwebmp.plugins.fullcalendar;

import com.jwebmp.plugins.fullcalendar.FullCalendarTestSupport.Calendar;
import com.jwebmp.plugins.fullcalendar.options.enumerations.FullCalendarPlugins;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A named time zone needs a named time zone plugin; the generated component has to import the plugins that the options
 * name, or the calendar fails to start. The browser spec shows what each of them does to a calendar.
 */
class FullCalendarTimeZonePluginTest {

    @Test
    void theMomentTimezonePluginIsImportedAndListedInTheOptions() {
        Calendar calendar = new Calendar();
        calendar.getOptions().setTimeZone("America/New_York").addPlugin(FullCalendarPlugins.momentTimezonePlugin);

        String ts = FullCalendarTestSupport.renderTs(calendar);

        assertTrue(ts.contains("import momentTimezonePlugin from '@fullcalendar/moment-timezone';"), ts);
        assertTrue(ts.contains("\"plugins\" : [momentTimezonePlugin]"), ts);
        assertTrue(ts.contains("\"timeZone\" : \"America/New_York\""), ts);
    }

    @Test
    void theLuxon2PluginIsImportedAndListedInTheOptions() {
        Calendar calendar = new Calendar();
        calendar.getOptions().setTimeZone("Asia/Tokyo").addPlugin(FullCalendarPlugins.luxon2Plugin);

        String ts = FullCalendarTestSupport.renderTs(calendar);

        assertTrue(ts.contains("import luxon2Plugin from '@fullcalendar/luxon2';"), ts);
        assertTrue(ts.contains("\"plugins\" : [luxon2Plugin]"), ts);
    }

    @Test
    void theConfiguratorDeclaresThePackagesOfTheTimeZonePlugins() throws Exception {
        var dependencies = FullCalendarTestSupport.packageJson().path("dependencies");

        assertTrue(dependencies.has("@fullcalendar/moment-timezone"), dependencies.toString());
        assertTrue(dependencies.has("@fullcalendar/luxon2"), dependencies.toString());
    }
}
