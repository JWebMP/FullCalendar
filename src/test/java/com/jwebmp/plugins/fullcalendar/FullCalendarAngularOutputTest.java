package com.jwebmp.plugins.fullcalendar;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The Angular files that the calendar generates: the imports of the component against the dependencies of the
 * generated package.json.
 */
class FullCalendarAngularOutputTest {

    private static final Pattern IMPORT_SOURCE =
            Pattern.compile("^import\\s+(?:[^'\\n]*?\\s+from\\s+)?'([^']*)'", Pattern.MULTILINE);

    private static String packageOf(String specifier) {
        String[] parts = specifier.split("/");
        return specifier.startsWith("@") ? parts[0] + "/" + parts[1] : parts[0];
    }

    @Test
    void thePackageJsonDependsOnEveryFullCalendarPackageOnTheSixLine() throws Exception {
        JsonNode dependencies = FullCalendarTestSupport.packageJson().get("dependencies");

        for (String name : Set.of(
                "core", "angular", "daygrid", "timegrid", "list", "interaction", "scrollgrid", "adaptive", "bootstrap5")) {
            assertEquals("^6.1.22", dependencies.get("@fullcalendar/" + name).asString(), name);
        }
    }

    @Test
    void everyFullCalendarPackageTheComponentImportsIsInThePackageJson() throws Exception {
        JsonNode dependencies = FullCalendarTestSupport.packageJson().get("dependencies");
        String ts = FullCalendarTestSupport.renderTs(new FullCalendarTestSupport.Calendar());
        Set<String> undeclared = new TreeSet<>();
        Set<String> imported = new TreeSet<>();
        Matcher matcher = IMPORT_SOURCE.matcher(ts);
        while (matcher.find()) {
            String name = packageOf(matcher.group(1));
            if (name.startsWith("@fullcalendar/")) {
                imported.add(name);
                if (!dependencies.has(name)) {
                    undeclared.add(name);
                }
            }
        }

        assertTrue(imported.containsAll(Set.of("@fullcalendar/core", "@fullcalendar/angular", "@fullcalendar/daygrid")), imported.toString());
        assertEquals(Set.of(), undeclared, "imported by the generated component but not in package.json");
    }

    @Test
    void theGeneratedComponentIsAnAfterViewInitFullCalendarHost() {
        String ts = FullCalendarTestSupport.renderTs(new FullCalendarTestSupport.Calendar());

        assertTrue(ts.contains("FullCalendarModule"), ts);
        assertTrue(ts.contains("AfterViewInit"), ts);
        assertTrue(ts.contains("calendarOptions: CalendarOptions"), ts);
    }
}
