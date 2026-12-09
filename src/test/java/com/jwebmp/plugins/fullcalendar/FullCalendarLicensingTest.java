package com.jwebmp.plugins.fullcalendar;

import com.jwebmp.core.base.angular.client.annotations.references.NgImportReference;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * This plugin is Apache-2.0, so it may only pull FullCalendar's MIT Standard packages. The Premium packages need a paid
 * FullCalendar licence and belong to the separate full-calendar-pro plugin.
 */
class FullCalendarLicensingTest {
    private static final Set<String> STANDARD = Set.of("angular", "core", "daygrid", "timegrid", "list", "interaction",
            "bootstrap5", "luxon2", "moment", "moment-timezone");

    private static void assertStandard(String where, String packageName) {
        if (packageName.startsWith("@fullcalendar/")) {
            assertTrue(STANDARD.contains(packageName.substring("@fullcalendar/".length())),
                    where + " references the FullCalendar Premium package " + packageName
                            + "; Premium packages belong in full-calendar-pro");
        }
    }

    @Test
    void theConfiguratorDeclaresOnlyStandardFullCalendarPackages() {
        List<String> declared = new ArrayList<>();
        for (TsDependency d : FullCalendarPageConfigurator.class.getAnnotationsByType(TsDependency.class)) {
            declared.add(d.value());
            assertStandard("FullCalendarPageConfigurator", d.value());
        }
        assertTrue(declared.contains("@fullcalendar/core"), declared.toString());
    }

    @Test
    void theComponentImportsOnlyStandardFullCalendarPackages() {
        var imports = FullCalendar.class.getAnnotationsByType(NgImportReference.class);
        assertTrue(imports.length > 0);
        for (NgImportReference i : imports) {
            assertStandard("FullCalendar", i.reference());
        }
    }
}
