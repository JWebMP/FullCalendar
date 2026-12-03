package com.jwebmp.plugins.fullcalendar;

import com.jwebmp.plugins.fullcalendar.options.FullCalendarEvent;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class FullCalendarEventResourcesTest {
    @Test
    void writesResourceIdsAndReadsExistingEvents() {
        var mapper = new ObjectMapper();
        var event = new FullCalendarEvent<>().setResourceId(List.of("dock", "bench"));
        var json = mapper.readTree(mapper.writeValueAsString(event));
        assertEquals(mapper.readTree("[\"dock\",\"bench\"]"), json.get("resourceIds"));
        assertFalse(json.has("resourceId"));
        assertEquals(List.of("dock"), mapper.readValue("{\"resourceId\":\"dock\"}", FullCalendarEvent.class).getResourceId());
        assertEquals(List.of("dock", "bench"), mapper.readValue("{\"resourceId\":[\"dock\",\"bench\"]}", FullCalendarEvent.class).getResourceId());
    }
}
