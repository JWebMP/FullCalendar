package com.jwebmp.plugins.fullcalendar.options.resources;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.guicedee.modules.services.jsonrepresentation.IJsonRepresentation;
import com.jwebmp.plugins.fullcalendar.options.FullCalendarBusinessHours;

import java.util.Map;
import java.util.Set;

public class FullCalendarEventResourceInfo<J extends FullCalendarEventResourceInfo<J>> implements IJsonRepresentation<J> {
    private String id;
    private String title;

    private Map<String, Object> extendedProps;

    @JsonAnyGetter
    @JsonAnySetter
    private Map<String, Object> unknownProperties;

    private Set<String> eventClassNames;
    private String eventTextColor;
    private String eventBorderColor;
    private String eventBackgroundColor;
    private String eventAllow;
    private String eventOverlap;
    private String eventConstraint;

    private FullCalendarBusinessHours businessHours;

    /**
     * Returns the id.
     *
     * @return the id, null when it was not set
     */
    public String getId() {
        return id;
    }

    /**
     * Sets the id.
     *
     * @param id the new id
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setId(String id) {
        this.id = id;
        return (J) this;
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
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setTitle(String title) {
        this.title = title;
        return (J) this;
    }

    /**
     * Returns the extended props.
     *
     * @return the extended props, null when it was not set
     */
    public Map<String, Object> getExtendedProps() {
        return extendedProps;
    }

    /**
     * Sets the extended props.
     *
     * @param extendedProps the new extended props
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setExtendedProps(Map<String, Object> extendedProps) {
        this.extendedProps = extendedProps;
        return (J) this;
    }

    /**
     * Returns the event class names.
     *
     * @return the event class names, null when it was not set
     */
    public Set<String> getEventClassNames() {
        return eventClassNames;
    }

    /**
     * Sets the event class names.
     *
     * @param eventClassNames the new event class names
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setEventClassNames(Set<String> eventClassNames) {
        this.eventClassNames = eventClassNames;
        return (J) this;
    }

    /**
     * Returns the event text color.
     *
     * @return the event text color, null when it was not set
     */
    public String getEventTextColor() {
        return eventTextColor;
    }

    /**
     * Sets the event text color.
     *
     * @param eventTextColor the new event text color
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setEventTextColor(String eventTextColor) {
        this.eventTextColor = eventTextColor;
        return (J) this;
    }

    /**
     * Returns the event border color.
     *
     * @return the event border color, null when it was not set
     */
    public String getEventBorderColor() {
        return eventBorderColor;
    }

    /**
     * Sets the event border color.
     *
     * @param eventBorderColor the new event border color
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setEventBorderColor(String eventBorderColor) {
        this.eventBorderColor = eventBorderColor;
        return (J) this;
    }

    /**
     * Returns the event background color.
     *
     * @return the event background color, null when it was not set
     */
    public String getEventBackgroundColor() {
        return eventBackgroundColor;
    }

    /**
     * Sets the event background color.
     *
     * @param eventBackgroundColor the new event background color
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setEventBackgroundColor(String eventBackgroundColor) {
        this.eventBackgroundColor = eventBackgroundColor;
        return (J) this;
    }

    /**
     * Returns the event allow.
     *
     * @return the event allow, null when it was not set
     */
    public String getEventAllow() {
        return eventAllow;
    }

    /**
     * Sets the event allow.
     *
     * @param eventAllow the new event allow
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setEventAllow(String eventAllow) {
        this.eventAllow = eventAllow;
        return (J) this;
    }

    /**
     * Returns the event overlap.
     *
     * @return the event overlap, null when it was not set
     */
    public String getEventOverlap() {
        return eventOverlap;
    }

    /**
     * Sets the event overlap.
     *
     * @param eventOverlap the new event overlap
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setEventOverlap(String eventOverlap) {
        this.eventOverlap = eventOverlap;
        return (J) this;
    }

    /**
     * Returns the event constraint.
     *
     * @return the event constraint, null when it was not set
     */
    public String getEventConstraint() {
        return eventConstraint;
    }

    /**
     * Sets the event constraint.
     *
     * @param eventConstraint the new event constraint
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setEventConstraint(String eventConstraint) {
        this.eventConstraint = eventConstraint;
        return (J) this;
    }

    /**
     * Returns the business hours.
     *
     * @return the business hours, null when it was not set
     */
    public FullCalendarBusinessHours getBusinessHours() {
        if (businessHours == null) {
            return new FullCalendarBusinessHours();
        }
        return businessHours;
    }

    /**
     * Sets the business hours.
     *
     * @param businessHours the new business hours
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setBusinessHours(FullCalendarBusinessHours businessHours) {
        this.businessHours = businessHours;
        return (J) this;
    }

    /**
     * Returns the unknown properties.
     *
     * @return the unknown properties, null when it was not set
     */
    public Map<String, Object> getUnknownProperties() {
        return unknownProperties;
    }

    /**
     * Sets the unknown properties.
     *
     * @param unknownProperties the new unknown properties
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setUnknownProperties(Map<String, Object> unknownProperties) {
        this.unknownProperties = unknownProperties;
        return (J) this;
    }
}
