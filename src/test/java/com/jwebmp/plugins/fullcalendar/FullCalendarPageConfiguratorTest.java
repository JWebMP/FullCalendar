package com.jwebmp.plugins.fullcalendar;

import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.plugins.PluginInformation;
import com.jwebmp.core.services.IPageConfigurator;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.*;

/**
 * What the plugin contributes to an application: the FullCalendar npm packages, and the licence notice that has to
 * accompany the Premium ones.
 */
class FullCalendarPageConfiguratorTest {

    private static final Class<?> CONFIGURATOR = FullCalendarPageConfigurator.class;
    private static Map<String, String> declared() {
        Map<String, String> dependencies = new TreeMap<>();
        for (TsDependency dependency : CONFIGURATOR.getAnnotationsByType(TsDependency.class)) {
            dependencies.put(dependency.value(), dependency.version());
        }
        return dependencies;
    }

    @Test
    void declaresTheTenMitFullCalendarPackages() {
        assertEquals(
                Set.of(
                        "@fullcalendar/angular",
                        "@fullcalendar/bootstrap5",
                        "@fullcalendar/core",
                        "@fullcalendar/daygrid",
                        "@fullcalendar/interaction",
                        "@fullcalendar/list",
                        "@fullcalendar/luxon2",
                        "@fullcalendar/moment",
                        "@fullcalendar/moment-timezone",
                        "@fullcalendar/timegrid"),
                declared().keySet());
    }

    @Test
    void everyPackageIsOnTheLatestSixLine() {
        // the core and angular packages are 7.x since FullCalendar 7, a different architecture (the umbrella
        // "fullcalendar" package and subpath plugins) that this wrapper does not generate code for; all plugins stay on 6
        declared().forEach((name, version) -> assertEquals("^6.1.22", version, name));
    }

    @Test
    void theNoticeListsEveryPackageAsMitAndPointsPremiumToTheProPlugin() throws Exception {
        String notice = Files.readString(Path.of("NOTICE"));

        assertTrue(notice.contains("full-calendar-pro"), "the notice must point Premium packages to the Pro plugin");
        for (String name : declared().keySet()) {
            String line = Arrays.stream(notice.split("\\R"))
                    .filter(l -> l.trim().startsWith(name + " "))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError(name + " is not listed in NOTICE"));
            assertTrue(line.contains(" - MIT - "), name + " must be marked MIT: " + line);
        }
    }

    @Test
    void thePluginInformationMatchesTheDeclaredNpmVersion() {
        PluginInformation info = CONFIGURATOR.getAnnotation(PluginInformation.class);

        assertEquals("full-calendar", info.pluginUniqueName());
        assertEquals("6.1.22", info.pluginVersion());
        assertEquals("com.jwebmp.plugins.fullcalendar", info.pluginModuleName());
    }

    @Test
    void isProvidedToTheModuleSystemAsAPageConfigurator() {
        var provided = CONFIGURATOR.getModule().getDescriptor().provides().stream()
                .filter(p -> p.service().equals(IPageConfigurator.class.getName()))
                .flatMap(p -> p.providers().stream())
                .toList();

        assertEquals(List.of(CONFIGURATOR.getName()), provided);
        assertTrue(new FullCalendarPageConfigurator().enabled());
    }
}
