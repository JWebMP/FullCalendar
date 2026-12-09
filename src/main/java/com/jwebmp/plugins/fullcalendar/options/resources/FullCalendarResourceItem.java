package com.jwebmp.plugins.fullcalendar.options.resources;

import com.jwebmp.core.base.angular.client.annotations.angular.*;
import com.jwebmp.core.base.angular.client.services.interfaces.*;
import com.jwebmp.core.htmlbuilder.javascript.*;
import com.jwebmp.plugins.fullcalendar.options.*;

import java.util.*;

@NgDataType
public class FullCalendarResourceItem extends JavaScriptPart<FullCalendarResourceItem>
        implements INgDataType<FullCalendarResourceItem> {
    private UUID id;
    private String title;
    private String groupName;
    private String eventColor;
    private FullCalendarBusinessHours businessHours;
    private List<FullCalendarResourceItem> children = new ArrayList<>();

    /**
     * Returns the id.
     *
     * @return the id, null when it was not set
     */
    public UUID getId() {
        return id;
    }

    /**
     * Sets the id.
     *
     * @param id the new id
     * @return the FullCalendarResourceItem
     */
    public FullCalendarResourceItem setId(UUID id) {
        this.id = id;
        return this;
    }

    /**
     * Returns the title.
     *
     * @return the title, null when it was not set
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets the title.
     *
     * @param title the new title
     * @return the FullCalendarResourceItem
     */
    public FullCalendarResourceItem setTitle(String title) {
        this.title = title;
        return this;
    }

    /**
     * Returns the group name.
     *
     * @return the group name, null when it was not set
     */
    public String getGroupName() {
        return groupName;
    }

    /**
     * Sets the group name.
     *
     * @param groupName the new group name
     * @return the FullCalendarResourceItem
     */
    public FullCalendarResourceItem setGroupName(String groupName) {
        this.groupName = groupName;
        return this;
    }

    /**
     * Returns the event color.
     *
     * @return the event color, null when it was not set
     */
    public String getEventColor() {
        return eventColor;
    }

    /**
     * Sets the event color.
     *
     * @param eventColor the new event color
     * @return the FullCalendarResourceItem
     */
    public FullCalendarResourceItem setEventColor(String eventColor) {
        this.eventColor = eventColor;
        return this;
    }

    /**
     * Returns the children.
     *
     * @return the children, null when it was not set
     */
    public List<FullCalendarResourceItem> getChildren() {
        return children;
    }

    /**
     * Sets the children.
     *
     * @param children the new children
     * @return the FullCalendarResourceItem
     */
    public FullCalendarResourceItem setChildren(List<FullCalendarResourceItem> children) {
        this.children = children;
        return this;
    }

    /**
     * Returns the business hours.
     *
     * @return the business hours, null when it was not set
     */
    public FullCalendarBusinessHours getBusinessHours() {
        if (businessHours == null) {
            businessHours = new FullCalendarBusinessHours();
        }
        return businessHours;
    }

    /**
     * Sets the business hours.
     *
     * @param businessHours the new business hours
     * @return the FullCalendarResourceItem
     */
    public FullCalendarResourceItem setBusinessHours(FullCalendarBusinessHours businessHours) {
        this.businessHours = businessHours;
        return this;
    }
}
