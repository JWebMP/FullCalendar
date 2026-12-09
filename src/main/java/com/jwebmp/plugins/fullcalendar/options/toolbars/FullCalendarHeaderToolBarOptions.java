/*
 * Copyright (C) 2017 GedMarc
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.jwebmp.plugins.fullcalendar.options.toolbars;

import com.fasterxml.jackson.annotation.*;
import com.jwebmp.core.htmlbuilder.javascript.JavaScriptPart;
import com.jwebmp.plugins.fullcalendar.options.enumerations.FullCalendarHeaderParts;

import java.util.Arrays;
import java.util.List;

import static com.guicedee.modules.services.jsonrepresentation.json.StaticStrings.STRING_COMMNA;

/**
 * header
 * <p>
 * Defines the buttons and title at the top of the calendar.
 *
 * @author GedMarc
 * @since 04 Feb 2017
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class FullCalendarHeaderToolBarOptions<J extends FullCalendarHeaderToolBarOptions<J>> extends JavaScriptPart<J> {
    /**
     * An object can be supplied with properties left, center, and right. These properties contain strings with comma/space separated values. Values separated by a comma will be
     * displayed adjacently.
     * Values separated by a space will be displayed with a small gap in between.
     */
    @JsonIgnoreProperties(allowSetters = true)
    private List<IFullCalendarHeaderToolbarButton<?>> start;
    /**
     * An object can be supplied with properties left, center, and right. These properties contain strings with comma/space separated values. Values separated by a comma will be
     * displayed adjacently.
     * Values separated by a space will be displayed with a small gap in between.
     */
    @JsonIgnoreProperties(allowSetters = true)
    private List<IFullCalendarHeaderToolbarButton<?>> end;
    /**
     * An object can be supplied with properties left, center, and right. These properties contain strings with comma/space separated values. Values separated by a comma will be
     * displayed adjacently.
     * Values separated by a space will be displayed with a small gap in between.
     */
    @JsonIgnoreProperties(allowSetters = true)
    private List<IFullCalendarHeaderToolbarButton<?>> center;

    /**
     * A new instance of the header options
     */
    public FullCalendarHeaderToolBarOptions() {
        // No config
    }

    /**
     * An object can be supplied with properties left, center, and right. These properties contain strings with comma/space separated values. Values separated by a comma will be
     * displayed adjacently.
     * Values separated by a space will be displayed with a small gap in between.
     *
     * @param start
     * @param end
     * @param center
     */
    public FullCalendarHeaderToolBarOptions(
            List<IFullCalendarHeaderToolbarButton<?>> start,
            List<IFullCalendarHeaderToolbarButton<?>> end,
            List<IFullCalendarHeaderToolbarButton<?>> center) {
        this.start = start;
        this.end = end;
        this.center = center;
    }

    @JsonProperty("start")
    protected String getLeftJson() {
        StringBuilder sb = new StringBuilder();
        if (getStart() != null) {
            for (IFullCalendarHeaderToolbarButton<?> leftPart : getStart()) {

                sb.append(leftPart.toString());
                if (leftPart != FullCalendarHeaderParts.space) {
                    sb.append(STRING_COMMNA);
                }
            }
        }
        if (sb.indexOf(STRING_COMMNA) > 0) {
            sb.deleteCharAt(sb.lastIndexOf(STRING_COMMNA));
        }
        return sb.toString();
    }

    /**
     * An object can be supplied with properties left, center, and right. These properties contain strings with comma/space separated values. Values separated by a comma will be
     * displayed adjacently.
     * Values separated by a space will be displayed with a small gap in between.
     *
     * @return
     */
    public List<IFullCalendarHeaderToolbarButton<?>> getStart() {
        return start;
    }

    /**
     * An object can be supplied with properties left, center, and right. These properties contain strings with comma/space separated values. Values separated by a comma will be
     * displayed adjacently.
     * Values separated by a space will be displayed with a small gap in between.
     *
     * @param start
     *
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setStart(IFullCalendarHeaderToolbarButton<?>... start) {
        List<IFullCalendarHeaderToolbarButton<?>> all = Arrays.asList(start);
        return setLeft(all);
    }

    /**
     * An object can be supplied with properties left, center, and right. These properties contain strings with comma/space separated values. Values separated by a comma will be
     * displayed adjacently.
     * Values separated by a space will be displayed with a small gap in between.
     *
     * @param left
     *
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setLeft(List<IFullCalendarHeaderToolbarButton<?>> left) {
        this.start = left;
        return (J) this;
    }

    @JsonProperty("end")
    protected String getRightJson() {
        StringBuilder sb = new StringBuilder();
        if (getEnd() != null) {
            for (IFullCalendarHeaderToolbarButton<?> leftPart : getEnd()) {

                sb.append(leftPart.toString());
                if (leftPart != FullCalendarHeaderParts.space) {
                    sb.append(STRING_COMMNA);
                }
            }
        }
        if (sb.indexOf(STRING_COMMNA) > 0) {
            sb.deleteCharAt(sb.lastIndexOf(STRING_COMMNA));
        }
        return sb.toString();
    }

    /**
     * An object can be supplied with properties left, center, and right. These properties contain strings with comma/space separated values. Values separated by a comma will be
     * displayed adjacently.
     * Values separated by a space will be displayed with a small gap in between.
     *
     * @return
     */
    public List<IFullCalendarHeaderToolbarButton<?>> getEnd() {
        return end;
    }

    /**
     * An object can be supplied with properties left, center, and right. These properties contain strings with comma/space separated values. Values separated by a comma will be
     * displayed adjacently.
     * Values separated by a space will be displayed with a small gap in between.
     *
     * @param left
     *
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setEnd(IFullCalendarHeaderToolbarButton<?>... left) {
        List<IFullCalendarHeaderToolbarButton<?>> all = Arrays.asList(left);
        return setRight(all);
    }

    /**
     * An object can be supplied with properties left, center, and right. These properties contain strings with comma/space separated values. Values separated by a comma will be
     * displayed adjacently.
     * Values separated by a space will be displayed with a small gap in between.
     *
     * @param right
     *
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setRight(List<IFullCalendarHeaderToolbarButton<?>> right) {
        this.end = right;
        return (J) this;
    }

    @JsonProperty("center")
    protected String getCenterJson() {
        StringBuilder sb = new StringBuilder();
        for (IFullCalendarHeaderToolbarButton<?> leftPart : getCenter()) {

            sb.append(leftPart.toString());
            if (leftPart != FullCalendarHeaderParts.space) {
                sb.append(STRING_COMMNA);
            }
        }
        if (sb.indexOf(STRING_COMMNA) > 0) {
            sb.deleteCharAt(sb.lastIndexOf(STRING_COMMNA));
        }
        return sb.toString();
    }

    /**
     * An object can be supplied with properties left, center, and right. These properties contain strings with comma/space separated values. Values separated by a comma will be
     * displayed adjacently.
     * Values separated by a space will be displayed with a small gap in between.
     *
     * @return
     */
    public List<IFullCalendarHeaderToolbarButton<?>> getCenter() {
        return center;
    }

    /**
     * An object can be supplied with properties left, center, and right. These properties contain strings with comma/space separated values. Values separated by a comma will be
     * displayed adjacently.
     * Values separated by a space will be displayed with a small gap in between.
     *
     * @param left
     *
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setCenter(IFullCalendarHeaderToolbarButton<?>... left) {
        List<IFullCalendarHeaderToolbarButton<?>> all = Arrays.asList(left);
        return setCenter(all);
    }

    /**
     * An object can be supplied with properties left, center, and right. These properties contain strings with comma/space separated values. Values separated by a comma will be
     * displayed adjacently.
     * Values separated by a space will be displayed with a small gap in between.
     *
     * @param center
     *
     * @return
     */
    @SuppressWarnings("unchecked")
    public J setCenter(List<IFullCalendarHeaderToolbarButton<?>> center) {
        this.center = center;
        return (J) this;
    }
}
