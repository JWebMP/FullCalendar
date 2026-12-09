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
package com.jwebmp.plugins.fullcalendar;

import com.jwebmp.core.base.angular.client.annotations.boot.NgBootConstructorBody;
import com.jwebmp.core.base.angular.client.annotations.boot.NgBootImportReference;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.plugins.PluginInformation;
import com.jwebmp.core.plugins.PluginStatus;
import com.jwebmp.core.services.IPage;
import com.jwebmp.core.services.IPageConfigurator;
import jakarta.validation.constraints.NotNull;

/**
 * @author GedMarc
 * @since 23 Feb 2017
 */
@PluginInformation(
        pluginName = "Full Calendar",
        pluginUniqueName = "full-calendar",
        pluginDescription =
                "Full Calendar is a free, open-source project that enables you to design full calendar-like features and functions that is fully interactive, ajax controlled and mobile friendly. ",
        pluginVersion = "6.1.22",
        pluginDependancyUniqueIDs = "jquery,moment",
        pluginCategories = "jquery, calendar, schedular, event planner, events, ui, web",
        pluginSubtitle = "Display a full-size drag-n-drop event calendar, leveraging jQuery. ",
        pluginGitUrl = "https://github.com/GedMarc/JWebMP-FullCalendarPlugin",
        pluginSourceUrl = "https://github.com/fullcalendar",
        pluginWikiUrl = "https://github.com/GedMarc/JWebMP-FullCalendarPlugin/wiki",
        pluginOriginalHomepage = "https://fullcalendar.io/",
        pluginSourceDonateUrl = "https://fullcalendar.io/donate/",
        pluginDownloadUrl = "https://mvnrepository.com/artifact/com.jwebmp.plugins.jquery/jwebmp-full-calendar",
        pluginIconUrl = "",
        pluginIconImageUrl = "",
        pluginLastUpdatedDate = "2025/10/29",
        pluginGroupId = "com.jwebmp.plugins.jquery",
        pluginArtifactId = "jwebmp-full-calendar",
        pluginModuleName = "com.jwebmp.plugins.fullcalendar",
        pluginStatus = PluginStatus.Released)
@TsDependency(value = "@fullcalendar/angular", version = "^6.1.22")
@TsDependency(value = "@fullcalendar/core", version = "^6.1.22")
@TsDependency(value = "@fullcalendar/adaptive", version = "^6.1.22")
@TsDependency(value = "@fullcalendar/daygrid", version = "^6.1.22")
@TsDependency(value = "@fullcalendar/timegrid", version = "^6.1.22")
@TsDependency(value = "@fullcalendar/list", version = "^6.1.22")
@TsDependency(value = "@fullcalendar/interaction", version = "^6.1.22")
@TsDependency(value = "@fullcalendar/scrollgrid", version = "^6.1.22")
// TODO only when the selected theme is bootstrap 5
@TsDependency(value = "@fullcalendar/bootstrap5", version = "^6.1.22")
@TsDependency(value = "@fullcalendar/luxon2", version = "^6.1.22")
@TsDependency(value = "@fullcalendar/moment", version = "^6.1.22")
@TsDependency(value = "@fullcalendar/moment-timezone", version = "^6.1.22")
public class FullCalendarPageConfigurator implements IPageConfigurator<FullCalendarPageConfigurator> {

    public FullCalendarPageConfigurator() {
        // Nothing Needed
    }

    @NotNull
    @Override
    public IPage<?> configure(IPage<?> page) {
        return page;
    }

    @Override
    public boolean enabled() {
        return true;
    }
}
