package com.jwebmp.plugins.fullcalendar.options.views;

import com.fasterxml.jackson.annotation.*;
import com.jwebmp.core.base.angular.client.annotations.angular.NgDataType;
import com.jwebmp.core.base.angular.client.services.interfaces.INgDataType;
import com.jwebmp.core.htmlbuilder.javascript.*;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
@NgDataType
public class FullCalendarViewDuration<J extends FullCalendarViewDuration<J>> extends JavaScriptPart<J>
        implements INgDataType<J> {
    private String years;
    private String months;
    private String weeks;
    private Integer days;

    /**
     * Returns the years.
     *
     * @return the years, null when it was not set
     */
    public String getYears() {
        return years;
    }

    /**
     * Sets the years.
     *
     * @param years the new years
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setYears(String years) {
        this.years = years;
        return (J) this;
    }

    /**
     * Returns the months.
     *
     * @return the months, null when it was not set
     */
    public String getMonths() {
        return months;
    }

    /**
     * Sets the months.
     *
     * @param months the new months
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setMonths(String months) {
        this.months = months;
        return (J) this;
    }

    /**
     * Returns the weeks.
     *
     * @return the weeks, null when it was not set
     */
    public String getWeeks() {
        return weeks;
    }

    /**
     * Sets the weeks.
     *
     * @param weeks the new weeks
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setWeeks(String weeks) {
        this.weeks = weeks;
        return (J) this;
    }

    /**
     * Returns the days.
     *
     * @return the days, null when it was not set
     */
    public Integer getDays() {
        return days;
    }

    /**
     * Sets the days.
     *
     * @param days the new days
     * @return this
     */
    @SuppressWarnings("unchecked")
    public J setDays(Integer days) {
        this.days = days;
        return (J) this;
    }
}
