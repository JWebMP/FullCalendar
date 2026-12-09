package com.jwebmp.plugins.fullcalendar;

import com.jwebmp.core.base.angular.client.AppUtils;
import com.jwebmp.core.base.angular.client.annotations.angular.NgApp;
import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.services.interfaces.IComponent;
import com.jwebmp.core.base.angular.services.NGApplication;
import com.jwebmp.core.base.angular.services.compiler.setup.AngularAppSetup;
import com.jwebmp.plugins.fullcalendar.options.FullCalendarEvent;
import com.jwebmp.plugins.fullcalendar.options.FullCalendarEventsList;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;

/**
 * Renders the generated Angular client the way the application does, for the calendar test fixtures.
 */
public final class FullCalendarTestSupport {
    private static JsonNode packageJson;

    private FullCalendarTestSupport() {}

    /** A concrete calendar that provides one event. */
    @NgComponent("calendar-test-component")
    public static class Calendar extends FullCalendar<Calendar> {
        public Calendar() {
            super("testCal");
        }

        @Override
        public FullCalendarEventsList getInitialEvents() {
            FullCalendarEventsList list = new FullCalendarEventsList();
            list.getEvents().add(new FullCalendarEvent<>().setId("e1").setTitle("Planning"));
            return list;
        }
    }

    @NgApp(value = "calendar-test-app", bootComponent = Calendar.class)
    public static class TestApp extends NGApplication<TestApp> {}

    /** Points the thread at the test application, which the component rendering needs. */
    static void prepare() {
        IComponent.getCurrentAppFile().set(AppUtils.getAppPath(TestApp.class));
        IComponent.app.set(new TestApp());
    }

    static String renderHtml(FullCalendar<?> calendar) {
        prepare();
        return calendar.toString(true);
    }

    static String renderTs(FullCalendar<?> calendar) {
        prepare();
        calendar.toString(0);
        return calendar.renderClassTs().toString();
    }

    /** The package.json that the application generates, parsed. */
    static synchronized JsonNode packageJson() throws IOException {
        if (packageJson == null) {
            new AngularAppSetup(new TestApp()).processPackageJsonFile(TestApp.class);
            var file = AppUtils.getAppPackageJsonPath(TestApp.class, false);
            packageJson = JsonMapper.builder().build().readTree(Files.readString(file.toPath()));
        }
        return packageJson;
    }
}
