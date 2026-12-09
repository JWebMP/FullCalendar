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

import com.guicedee.client.IGuiceContext;
import com.guicedee.client.services.websocket.IGuicedWebSocket;
import com.jwebmp.core.base.ajax.AjaxCall;
import com.jwebmp.core.base.ajax.AjaxResponse;
import com.jwebmp.core.base.angular.client.DynamicData;
import com.jwebmp.core.base.angular.client.annotations.constructors.NgConstructorBody;
import com.jwebmp.core.base.angular.client.annotations.functions.NgAfterViewInit;
import com.jwebmp.core.base.angular.client.annotations.functions.NgOnDestroy;
import com.jwebmp.core.base.angular.client.annotations.references.NgComponentReference;
import com.jwebmp.core.base.angular.client.annotations.references.NgDataTypeReference;
import com.jwebmp.core.base.angular.client.annotations.references.NgImportModule;
import com.jwebmp.core.base.angular.client.annotations.references.NgImportReference;
import com.jwebmp.core.base.angular.client.annotations.structures.NgField;
import com.jwebmp.core.base.angular.client.annotations.structures.NgInterface;
import com.jwebmp.core.base.angular.client.annotations.structures.NgMethod;
import com.jwebmp.core.base.angular.client.services.EventBusService;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.core.base.angular.implementations.WebSocketAbstractCallReceiver;
import com.jwebmp.core.base.html.Div;
import com.jwebmp.core.plugins.ComponentInformation;
import com.jwebmp.plugins.fullcalendar.events.*;
import com.jwebmp.plugins.fullcalendar.options.FullCalendarEventsList;
import com.jwebmp.plugins.fullcalendar.options.FullCalendarOptions;
import com.jwebmp.plugins.fullcalendar.options.resources.FullCalendarResourceItem;
import com.jwebmp.plugins.fullcalendar.options.resources.FullCalendarResourceItemsList;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * The abstract base of a FullCalendar calendar: a generated Angular component that renders the
 * {@code <full-calendar>} element of {@code @fullcalendar/angular}, a custom element in the sense of the
 * <a href="https://html.spec.whatwg.org/multipage/custom-elements.html">WHATWG HTML custom elements</a>, bound to the
 * {@link FullCalendarOptions} of {@link #getOptions()}.
 * <p>
 * The events, the options and, in the Pro plugin, the resources are served over websocket listeners named after the id
 * of the calendar; override {@link #getInitialEvents()} to provide the events. A server side handler that is set,
 * for example {@link #setSelectEvent}, is bound to the matching FullCalendar callback when the calendar is rendered,
 * unless the options already carry their own script for that callback.
 *
 * @param <J> the concrete type, for fluent chaining
 * @author GedMarc
 * @see <a href="https://fullcalendar.io/docs/angular">FullCalendar for Angular</a>
 * @since 17 Jan 2017
 */
@ComponentInformation(
        name = "Full Calendar",
        description = "Display a full-size drag-n-drop event calendar",
        url = "https://fullcalendar.io/")
@NgImportReference(
        value = "CalendarOptions, DateSelectArg, EventClickArg, EventApi, EventDropArg,EventInput,CalendarApi",
        reference = "@fullcalendar/core")
@NgImportReference(value = "FullCalendarComponent", reference = "@fullcalendar/angular")
@NgImportReference(
        value = "DateClickArg, DropArg, EventReceiveArg, EventResizeDoneArg",
        reference = "@fullcalendar/interaction")
@NgImportReference(value = "FullCalendarModule ", reference = "@fullcalendar/angular")
@NgImportReference(value = "dayGridPlugin", reference = "@fullcalendar/daygrid", wrapValueInBraces = false)
@NgImportReference(value = "scrollGridPlugin", reference = "@fullcalendar/scrollgrid", wrapValueInBraces = false)
@NgImportReference(value = "timeGridPlugin", reference = "@fullcalendar/timegrid", wrapValueInBraces = false)
@NgImportReference(value = "listPlugin", reference = "@fullcalendar/list", wrapValueInBraces = false)
@NgImportReference(value = "interactionPlugin", reference = "@fullcalendar/interaction", wrapValueInBraces = false)
@NgImportReference(value = "bootstrap5Plugin", reference = "@fullcalendar/bootstrap5", wrapValueInBraces = false)
@NgImportReference(
        value = "momentTimezonePlugin",
        reference = "@fullcalendar/moment-timezone",
        wrapValueInBraces = false)
@NgImportReference(value = "luxon2Plugin", reference = "@fullcalendar/luxon2", wrapValueInBraces = false)
@NgImportReference(value = "ViewChild", reference = "@angular/core")
@NgImportReference(value = "CommonModule", reference = "@angular/common")
@NgDataTypeReference(FullCalendarEventsList.class)
// @NgDataTypeReference(FullCalendarEvent.class)
@NgDataTypeReference(FullCalendarResourceItemsList.class)
@NgDataTypeReference(FullCalendarResourceItem.class)
@NgInterface("OnDestroy")
@NgImportReference(value = "bufferTime, Subscription", reference = "rxjs")
@NgField("currentEvents: EventApi[] = [];")
@NgField("@ViewChild('calendar')\n" + "    calendarComponent?: FullCalendarComponent;")
@NgField("private calendarApi? : CalendarApi;")
@NgField("""
        \tprivate handlerGeneralId : string;
            private handlerAddId : string;
            private handlerEditId : string;
            private handlerDeleteId : string;
            private handlerOptionsId : string;
        """)
@NgConstructorBody("""
        \tthis.handlerGeneralId = this.generateHandlerId();
                  this.handlerAddId = this.generateHandlerId();
                  this.handlerEditId = this.generateHandlerId();
                  this.handlerDeleteId = this.generateHandlerId();
                  this.handlerOptionsId = this.generateHandlerId();
        """)

// @NgAfterViewInit("this.calendarApi = this.calendarComponent?.getApi();")
// @NgAfterViewInit("let currentDate = this.calendarApi?.view.currentStart;")
// @NgAfterViewInit("this.fetchData();")

@NgAfterViewInit("""
        \t\tthis.initializeEventListeners();
                this.initializeCalendarApi();
                this.fetchData();
        """)
@NgImportReference(value = "v4 as uuidv4", reference = "uuid")
@NgMethod("""
        private generateHandlerId(): string {
            return `${this.listenerName}-${uuidv4()}`;
        }
        """)
@NgMethod("""
        \t
            /**
             * Initialize FullCalendar API
             */
            private initializeCalendarApi(): void {
                this.calendarApi = this.calendarComponent?.getApi();
                if (this.calendarApi) {
                    console.log('[FullCalendar] Calendar API initialized');
                } else {
                    console.error('[FullCalendar] Calendar API could not be initialized.');
                }
            }
        """)
@NgMethod("""
        \t/**
               * Initialize EventBus listeners
               */
              private initializeEventListeners(): void {
                  // General listener
                  const generalObserver = {
                      next: (data: any) => this.handleSessionEvents(data),
                      error: (err: any) =>
                          console.error(`[FullCalendar] Error in general listener:`, err),
                      complete: () =>
                          console.log('[FullCalendar] General listener completed'),
                  };
                  this.subscriptionGeneral = this.eventBusService
                      .listen(this.listenerName, this.handlerGeneralId)
                      .subscribe(generalObserver);

                  // Add events listener
                  const addObserver = {
                      next: (data: any) => this.handleAddEvent(data),
                      error: (err: any) =>
                          console.error(`[FullCalendar] Error in add listener:`, err),
                      complete: () =>
                          console.log('[FullCalendar] Add listener completed'),
                  };
                  this.subscriptionAdd = this.eventBusService
                      .listen(`${this.listenerName}Add`, this.handlerAddId)
                      .subscribe(addObserver);

                  // Edit events listener
                  const editObserver = {
                      next: (data: any) => this.handleEditEvent(data),
                      error: (err: any) =>
                          console.error(`[FullCalendar] Error in edit listener:`, err),
                      complete: () =>
                          console.log('[FullCalendar] Edit listener completed'),
                  };
                  this.subscriptionEdit = this.eventBusService
                      .listen(`${this.listenerName}Edit`, this.handlerEditId)
                      .subscribe(editObserver);

                  // Delete events listener
                  const deleteObserver = {
                      next: (data: any) => this.handleDeleteEvent(data),
                      error: (err: any) =>
                          console.error(`[FullCalendar] Error in delete listener:`, err),
                      complete: () =>
                          console.log('[FullCalendar] Delete listener completed'),
                  };
                  this.subscriptionDelete = this.eventBusService
                      .listen(`${this.listenerName}Delete`, this.handlerDeleteId)
                      .subscribe(deleteObserver);

                  // Options listener
                  const optionsObserver = {
                      next: (options: CalendarOptions) =>
                          this.updateCalendarOptions(options),
                      error: (err: any) =>
                          console.error(`[FullCalendar] Error in options listener:`, err),
                      complete: () =>
                          console.log('[FullCalendar] Options listener completed'),
                  };
                  this.subscriptionOptions = this.eventBusService
                      .listen(`${this.listenerName}Options`, this.handlerOptionsId)
                      .subscribe(optionsObserver);
              }

        """)
@NgMethod("\thandleWeekendsToggle() {\n" + "    const { calendarOptions } = this;\n"
        + "    calendarOptions.weekends = !calendarOptions.weekends;\n"
        + "  }")
@NgMethod("""
            /**
             * Update calendar options dynamically.
             */
            private updateCalendarOptions(options: CalendarOptions): void {
                if(typeof options === 'string')
                {
                    try {
                        options = JSON.parse(options);
                    } catch (e) {
                        console.error('[FullCalendar] Ignoring options that are not valid JSON', e);
                        return;
                    }
                }
                if(options === null || typeof options !== 'object' || Array.isArray(options))
                {
                    console.error('[FullCalendar] Ignoring options that are not an object', options);
                    return;
                }
                this.calendarOptions = {
                    ...this.calendarOptions,
                    ...options
                };
                console.log('[FullCalendar] Updating calendar options:', this.calendarOptions);
            }
        """)
@NgMethod("handleDateClick(selectInfo: DateClickArg) {\n" +
        //   "\t\tconst calendarApi = selectInfo.view.calendar;\n" +
        "\t\tthis.calendarApi?.unselect(); // clear date selection\n"
        + "\t\tif(this.dateClickEvent)\n"
        + "\t\tthis.eventBusService.send('ajax',{infoObj : selectInfo,eventClass : this.dateClickEvent},'onClick',selectInfo.jsEvent,undefined);\n"
        + "\t}")
@NgMethod("handleDateSelect(selectInfo: DateSelectArg) {\n" +
        //  "\t\tconst calendarApi = selectInfo.view.calendar;\n" +
        "\t\tthis.calendarApi?.unselect(); // clear date selection\n"
        + "\t\tif(this.selectEvent)\n"
        + "\t\tthis.eventBusService.send('ajax',{infoObj : selectInfo,eventClass : this.selectEvent},'onClick',selectInfo.jsEvent,undefined);\n"
        + "\t}")
@NgMethod("handleEventClick(selectInfo: EventClickArg) {\n" +
        //     "\t\tconst calendarApi = selectInfo.view.calendar;\n" +
        "\t\tthis.calendarApi?.unselect(); // clear date selection\n"
        + "\t\tif(this.eventClickEvent)\n"
        + "\t\tthis.eventBusService.send('ajax',{infoObj : {...selectInfo, event : this.eventInfo(selectInfo.event)},eventClass : this.eventClickEvent},'onClick',selectInfo.jsEvent,undefined);\n"
        + "  }")
@NgMethod("handleDropEvent(selectInfo: DropArg) {\n" +
        //    "\t\tconst calendarApi = selectInfo.view.calendar;\n" +
        "\t\tthis.calendarApi?.unselect(); // clear date selection\n"
        + "\t\tif(this.dropEvent)\n"
        + "\t\tthis.eventBusService.send('ajax',{infoObj : selectInfo,eventClass : this.dropEvent},'onClick',selectInfo.jsEvent,undefined);\n"
        + "  }")
@NgMethod("handleEventDrop(selectInfo: EventDropArg) {\n" +
        //     "\t\tconst calendarApi = selectInfo.view.calendar;\n" +
        "\t\tthis.calendarApi?.unselect(); // clear date selection\n"
        + "\t\tif(this.eventDropEvent)\n"
        + "\t\tthis.eventBusService.send('ajax',{infoObj : {...selectInfo, event : this.eventInfo(selectInfo.event), oldEvent : this.eventInfo(selectInfo.oldEvent)},eventClass : this.eventDropEvent},'onClick',selectInfo.jsEvent,undefined);\n"
        + "  }")
@NgMethod("handleEventReceive(selectInfo: EventReceiveArg) {\n" +
        //         "\t\tconst calendarApi = selectInfo.view.calendar;\n" +
        "\t\tthis.calendarApi?.unselect(); // clear date selection\n"
        + "\t\tif(this.receiveEvent)\n"
        + "\t\tthis.eventBusService.send('ajax',{infoObj : {...selectInfo, event : this.eventInfo(selectInfo.event)},eventClass : this.receiveEvent},'onClick',undefined,undefined);\n"
        + "  }")
@NgMethod("handleEventResize(selectInfo: EventResizeDoneArg) {\n" +
        //     "\t\tconst calendarApi = selectInfo.view.calendar;\n" +
        "\t\tthis.calendarApi?.unselect(); // clear date selection\n"
        + "\t\tif(this.eventResizeEvent)\n"
        + "\t\tthis.eventBusService.send('ajax',{infoObj : {...selectInfo, event : this.eventInfo(selectInfo.event), oldEvent : this.eventInfo(selectInfo.oldEvent)},eventClass : this.eventResizeEvent},'onClick',selectInfo.jsEvent,undefined);\n"
        + "  }")
@NgMethod("handleEvents(events: EventApi[]) {\n" + "    this.currentEvents = events;\n" + "  }")
@NgMethod("""
        \t/**
               * The part of an event that is sent to the server. The start and end are sent as text in the time zone of the
               * calendar, a Date would arrive as the UTC instant and lose the time that the calendar shows.
               */
              private eventInfo(event?: EventApi): any {
                  if (!event) {
                      return event;
                  }
                  return {
                      id: event.id,
                      title: event.title,
                      allDay: event.allDay,
                      start: event.start,
                      end: event.end,
                      startStr: event.startStr,
                      endStr: event.endStr
                  };
              }
        """)
@NgMethod("""
        \t/**
               * Reads a payload of events, or of one event, that came from the server, as JSON text or as the parsed value.
               * A payload that is not usable is reported and ignored, so that it can not wipe the events on show.
               */
              private parseEventPayload(data: any, single: boolean): any {
                  try {
                      const parsed = typeof data === 'string' ? JSON.parse(data) : data;
                      if (parsed !== null && typeof parsed === 'object' && !(single && Array.isArray(parsed))) {
                          return parsed;
                      }
                  } catch (e) {
                      console.error('[FullCalendar] Ignoring events that are not valid JSON', e);
                      return undefined;
                  }
                  console.error('[FullCalendar] Ignoring events that are not usable', data);
                  return undefined;
              }
        """)
@NgMethod("""
        \t/**
               * Handle general session events.
               */
              private handleSessionEvents(data: any): void {
                  console.log('[FullCalendar] Received general session events data:', data);
                  const events = this.parseEventPayload(data, false);
                  if (events === undefined) {
                      return;
                  }
                  this.calendarApi?.removeAllEventSources();
                  this.calendarApi?.addEventSource(events);
              }
        """)
@NgMethod("""
        \t/**
               * Handle "add" events.
               */
              private handleAddEvent(data: any): void {
                  console.log('[FullCalendar] Received add event data:', data);
                  const ev : EventInput | undefined = this.parseEventPayload(data, true);
                  if (ev === undefined) {
                      return;
                  }
                  this.calendarApi?.addEvent(ev);
              }
        """)
@NgMethod("""
        \t/**
               * Handle "edit" events.
               */
              private handleEditEvent(data: any): void {
                  console.log('[FullCalendar] Received edit event data:', data);
                  const ev : EventInput | undefined = this.parseEventPayload(data, true);
                  if (ev === undefined || ev.id === undefined || ev.id === null) {
                      return;
                  }
                  this.calendarApi?.getEventById(ev.id)?.remove();
                  this.calendarApi?.addEvent(ev);
              }
        """)
@NgMethod("""
        \t/**
               * Handle "delete" events.
               */
              private handleDeleteEvent(data: any): void {
                  console.log('[FullCalendar] Received delete event data:', data);
                  const ev : EventInput | undefined = this.parseEventPayload(data, true);
                  if (ev === undefined || ev.id === undefined || ev.id === null) {
                      return;
                  }
                  this.calendarApi?.getEventById(ev.id)?.remove();
              }
        """)
@NgComponentReference(EventBusService.class)
// @NgImportReference(value = "inject", reference = "@angular/core")
// @NgField(value = "private readonly eventBusService = inject(EventBusService); // Injected EventBus service.")

@NgComponentReference(DynamicData.class)
@NgOnDestroy("""
                console.log('Cleaning up all event listeners and subscriptions.');

                // Unsubscribe to avoid memory leaks
                if (this.subscriptionGeneral) this.subscriptionGeneral.unsubscribe();
                if (this.subscriptionAdd) this.subscriptionAdd.unsubscribe();
                if (this.subscriptionEdit) this.subscriptionEdit.unsubscribe();
                if (this.subscriptionDelete) this.subscriptionDelete.unsubscribe();
                if (this.subscriptionOptions) this.subscriptionOptions.unsubscribe();

                // Unregister each listener
                this.eventBusService.unregisterListener(this.listenerName,this.handlerGeneralId);
                this.eventBusService.unregisterListener(`${this.listenerName}Add`,this.handlerAddId);
                this.eventBusService.unregisterListener(`${this.listenerName}Edit`,this.handlerEditId);
                this.eventBusService.unregisterListener(`${this.listenerName}Delete`,this.handlerDeleteId);
                this.eventBusService.unregisterListener(`${this.listenerName}Options`,this.handlerOptionsId);
        """)
@NgImportModule("FullCalendarModule")
@NgImportModule("CommonModule")
public abstract class FullCalendar<J extends FullCalendar<J>>
        extends Div<FullCalendarChildren, FullCalendarAttributes, FullCalendarFeatures, FullCalendarEvents, J>
        implements INgComponent<J> {
    /**
     * The full calendar options list
     */
    private FullCalendarOptions<?> options;

    private String eventSource;
    private String externalEventContainerId;

    private FullCalendarDateClickEvent dateClickEvent;
    private FullCalendarEventClickEvent eventClickEvent;
    private FullCalendarEventReceiveEvent receiveEvent;
    private FullCalendarEventResizeEvent eventResizeEvent;
    private FullCalendarEventDropEvent eventDropEvent;
    private FullCalendarDropEvent dropEvent;
    private FullCalendarSelectEvent selectEvent;

    // Template flags (opt-in). All default to false so no ng-template markup is emitted unless enabled explicitly.
    private boolean enableEventContentTemplate;
    private boolean enableDayHeaderTemplate;
    private boolean enableDayCellTemplate;
    private boolean enableWeekNumberTemplate;
    private boolean enableMoreLinkTemplate;
    private boolean enableNoEventsTemplate;
    private boolean enableSlotLabelTemplate;
    private boolean enableListDayHeaderTemplate;

    /**
     * Returns whether the enable event content template setting is on.
     *
     * @return true if the enable event content template setting is on
     */
    public boolean isEnableEventContentTemplate() {
        return enableEventContentTemplate;
    }

    /**
     * Returns whether the enable day header template setting is on.
     *
     * @return true if the enable day header template setting is on
     */
    public boolean isEnableDayHeaderTemplate() {
        return enableDayHeaderTemplate;
    }

    /**
     * Returns whether the enable day cell template setting is on.
     *
     * @return true if the enable day cell template setting is on
     */
    public boolean isEnableDayCellTemplate() {
        return enableDayCellTemplate;
    }

    /**
     * Returns whether the enable week number template setting is on.
     *
     * @return true if the enable week number template setting is on
     */
    public boolean isEnableWeekNumberTemplate() {
        return enableWeekNumberTemplate;
    }

    /**
     * Returns whether the enable more link template setting is on.
     *
     * @return true if the enable more link template setting is on
     */
    public boolean isEnableMoreLinkTemplate() {
        return enableMoreLinkTemplate;
    }

    /**
     * Returns whether the enable no events template setting is on.
     *
     * @return true if the enable no events template setting is on
     */
    public boolean isEnableNoEventsTemplate() {
        return enableNoEventsTemplate;
    }

    /**
     * Returns whether the enable slot label template setting is on.
     *
     * @return true if the enable slot label template setting is on
     */
    public boolean isEnableSlotLabelTemplate() {
        return enableSlotLabelTemplate;
    }

    /**
     * Returns whether the enable list day header template setting is on.
     *
     * @return true if the enable list day header template setting is on
     */
    public boolean isEnableListDayHeaderTemplate() {
        return enableListDayHeaderTemplate;
    }

    /**
     * Sets the enable event content template.
     *
     * @param enable the new enable event content template
     * @return this
     */
    @SuppressWarnings("unchecked")
    public @org.jspecify.annotations.NonNull J setEnableEventContentTemplate(boolean enable) {
        this.enableEventContentTemplate = enable;
        return (J) this;
    }

    /**
     * Sets the enable day header template.
     *
     * @param enable the new enable day header template
     * @return this
     */
    @SuppressWarnings("unchecked")
    public @org.jspecify.annotations.NonNull J setEnableDayHeaderTemplate(boolean enable) {
        this.enableDayHeaderTemplate = enable;
        return (J) this;
    }

    /**
     * Sets the enable day cell template.
     *
     * @param enable the new enable day cell template
     * @return this
     */
    @SuppressWarnings("unchecked")
    public @org.jspecify.annotations.NonNull J setEnableDayCellTemplate(boolean enable) {
        this.enableDayCellTemplate = enable;
        return (J) this;
    }

    /**
     * Sets the enable week number template.
     *
     * @param enable the new enable week number template
     * @return this
     */
    @SuppressWarnings("unchecked")
    public @org.jspecify.annotations.NonNull J setEnableWeekNumberTemplate(boolean enable) {
        this.enableWeekNumberTemplate = enable;
        return (J) this;
    }

    /**
     * Sets the enable more link template.
     *
     * @param enable the new enable more link template
     * @return this
     */
    @SuppressWarnings("unchecked")
    public @org.jspecify.annotations.NonNull J setEnableMoreLinkTemplate(boolean enable) {
        this.enableMoreLinkTemplate = enable;
        return (J) this;
    }

    /**
     * Sets the enable no events template.
     *
     * @param enable the new enable no events template
     * @return this
     */
    @SuppressWarnings("unchecked")
    public @org.jspecify.annotations.NonNull J setEnableNoEventsTemplate(boolean enable) {
        this.enableNoEventsTemplate = enable;
        return (J) this;
    }

    /**
     * Sets the enable slot label template.
     *
     * @param enable the new enable slot label template
     * @return this
     */
    @SuppressWarnings("unchecked")
    public @org.jspecify.annotations.NonNull J setEnableSlotLabelTemplate(boolean enable) {
        this.enableSlotLabelTemplate = enable;
        return (J) this;
    }

    /**
     * Sets the enable list day header template.
     *
     * @param enable the new enable list day header template
     * @return this
     */
    @SuppressWarnings("unchecked")
    public @org.jspecify.annotations.NonNull J setEnableListDayHeaderTemplate(boolean enable) {
        this.enableListDayHeaderTemplate = enable;
        return (J) this;
    }

    /**
     * Convenience to enable all base templates (restores previous default behavior).
     */
    @SuppressWarnings("unchecked")
    public J enableAllBaseTemplates() {
        this.enableEventContentTemplate = true;
        this.enableDayHeaderTemplate = true;
        this.enableDayCellTemplate = true;
        this.enableWeekNumberTemplate = true;
        this.enableMoreLinkTemplate = true;
        this.enableNoEventsTemplate = true;
        this.enableSlotLabelTemplate = true;
        this.enableListDayHeaderTemplate = true;
        return (J) this;
    }

    protected FullCalendar() {}

    /**
     * Constructs a new instance
     */
    public FullCalendar(String id) {
        setID(id);
        setTag("full-calendar");
        addAttribute("#calendar", "");
    }

    @Override
    public List<String> constructorBody() {
        List<String> bodies = INgComponent.super.constructorBody();
        /* bodies.add("this.subscription = this.eventBusService.listen(this.listenerName).subscribe((message: any) => {\n" +

                "            if(message)" +
                "            try {\n" +
                "                 this.calendarApi?.removeAllEvents();\n" +
                "//                alert('events message - ' + JSON.stringify(message));\n" +
                "                let workable = false;\n" +
                "                if (Array.isArray(message)) {\n" +
                "                    workable = true;\n" +
                "                } else {\n" +
                "                    if (message.out && message.out[0]) {\n" +
                "                        message = message.out[0];\n" +
                "                        workable = true;\n" +
                "                    }\n" +
                "                }\n" +
                "                if(workable) {\n" +
                " //                   alert('working on events message - ' + JSON.stringify(message));\n" +
                "                    this.calendarApi?.addEventSource(message);\n" +
                "                }\n" +
                "            } catch (e) {\n" +
                "                console.log(\"error in events\", e);\n" +
                "            }\n" +
                "        });\n");

        bodies.add("this.subscriptionAdd = this.eventBusService.listen(this.listenerName + 'Add')\n" +
                "            .subscribe((message: DynamicData) => {\n" +
                "                if(message && message.out && message.out[0])\n" +
                "                {\n" +
                "                    let ev : EventInput = message.out[0];\n" +
                "                    this.calendarApi?.addEvent(ev);\n" +
                "                }\n" +
                "            });\n");

        bodies.add("this.subscriptionEdit = this.eventBusService.listen(this.listenerName + 'Edit')\n" +
                "            .subscribe((message: DynamicData) => {\n" +
                "                if(message && message.out && message.out[0])\n" +
                "                {\n" +
                "                    let ev : EventInput = message.out[0];\n" +
                "                    this.calendarApi?.getEventById(ev.id!)?.remove();\n" +
                "                    this.calendarApi?.addEvent(ev);\n" +
                "                }\n" +
                "                \n" +
                "            });\n");

        bodies.add("this.subscriptionDelete = this.eventBusService.listen(this.listenerName + 'Delete')\n" +
                "            .subscribe((message: DynamicData) => {\n" +
                "                if(message && message.out && message.out[0])\n" +
                "                {\n" +
                "                    let ev : EventInput = message.out[0];\n" +
                "                    this.calendarApi?.getEventById(ev.id!)?.remove();\n" +
                "                }\n" +
                "            });\n");

        bodies.add("this.subscriptionOptions = this.eventBusService.listen(this.listenerName + 'Options')\n" +
                "            .subscribe((message: any) => {\n" +
                "                //alert('incoming message ' + JSON.stringify(message));\n" +
                "                if (message && message.out && message.out[0]) {\n" +
                "                  //  alert('options message - ' + JSON.stringify(message.out[0]));\n" +
                "                  //  this.calendarOptions = {...this.calendarOptionsOriginal,...message.out[0]}\n" +
                "                 //    alert('options message - ' + JSON.stringify(this.calendarOptions));\n" +
                "                }\n" +
                "            });\n");*/
        return bodies;
    }

    /**
     * Returns the TypeScript methods of the generated Angular component: the base methods and a {@code fetchData()} that asks the server for the options and the events of this calendar.
     *
     * @return the TypeScript method sources
     */
    public List<String> methods() {
        List<String> methods = INgComponent.super.methods();
        methods.add("fetchData(){\n" + "this.eventBusService.send(this.listenerName + 'Options', {\n"
                + "            className: this.clazzName,\n"
                + "            listenerName: this.listenerName + 'Options'\n"
                + "        }, this.listenerName + 'Options');"
                + ""
                + ""
                + ""
                + "   this.eventBusService.send(this.listenerName,{\n"
                + "           className :  this.clazzName,\n"
                + "            listenerName: this.listenerName},this.listenerName);\n"
                + "}\n");

        /*        methods.add(" ngAfterContentChecked(): void {\n" +
        "    }\n" +
        "\n" +
        "    ngAfterContentInit(): void {\n" +
        "    }\n" +
        "\n" +
        "    ngAfterViewChecked(): void {\n" +
        "    }\n" +
        "\n" +
        "    ngAfterViewInit(): void {\n" +
        "       this.calendarApi = this.calendarComponent?.getApi();" +
        "       this.fetchData();" +
        "    }\n" +
        "\n" +
        "    ngOnDestroy(): void {\n" +
        "    }\n" +
        "\n" +
        "    ngOnInit(): void {\n" +
        "    }");*/
        return methods;
    }

    @Override
    public List<String> fields() {
        List<String> out = INgComponent.super.fields();
        out.add(" private listenerName = '" + getID() + "';");
        out.add(" private clazzName = '" + getClass().getCanonicalName() + "';");
        out.add(" private subscriptionGeneral? : Subscription;\n");
        out.add(" private subscriptionAdd? : Subscription;\n");
        out.add(" private subscriptionEdit? : Subscription;\n");
        out.add(" private subscriptionDelete? : Subscription;\n");
        out.add(" private subscriptionOptions? : Subscription;\n");

        out.add("calendarOptionsOriginal: CalendarOptions = " + getOptions().toJson() + ";");

        out.add("calendarOptions: CalendarOptions = {...this.calendarOptionsOriginal};");

        if (dateClickEvent != null) {
            out.add("dateClickEvent : string = '" + dateClickEvent.getClassCanonicalName() + "';");
        } else {
            out.add("dateClickEvent? : string;");
        }
        if (eventClickEvent != null) {
            out.add("eventClickEvent : string = '" + eventClickEvent.getClassCanonicalName() + "';");
        } else {
            out.add("eventClickEvent? : string;");
        }
        if (receiveEvent != null) {
            out.add("receiveEvent : string = '" + receiveEvent.getClassCanonicalName() + "';");
        } else {
            out.add("receiveEvent? : string;");
        }
        if (eventResizeEvent != null) {
            out.add("eventResizeEvent : string = '" + eventResizeEvent.getClassCanonicalName() + "';");
        } else {
            out.add("eventResizeEvent? : string;");
        }
        if (eventDropEvent != null) {
            out.add("eventDropEvent : string = '" + eventDropEvent.getClassCanonicalName() + "';");
        } else {
            out.add("eventDropEvent? : string;");
        }
        if (dropEvent != null) {
            out.add("dropEvent : string = '" + dropEvent.getClassCanonicalName() + "';");
        } else {
            out.add("dropEvent? : string;");
        }
        if (selectEvent != null) {
            out.add("selectEvent : string = '" + selectEvent.getClassCanonicalName() + "';");
        } else {
            out.add("selectEvent? : string;");
        }
        return out;
    }

    @Override
    protected void init() {
        addAttribute("[options]", "calendarOptions");
        setInvertColonRender(true);
        if (dateClickEvent != null && getOptions().getDateClick() == null) {
            // \t\taddAttribute("date-click", dateClickEvent.getClassCanonicalName());
            if (getOptions().getEditable() == null) {
                getOptions().setEditable(true);
            }
            if (getOptions().getSelectable() == null) {
                getOptions().setSelectable(true);
            }
            getOptions().setDateClick("this.handleDateClick.bind(this)");
        }
        if (eventClickEvent != null && getOptions().getEventClick() == null) {
            // \t\taddAttribute("event-click", eventClickEvent.getClassCanonicalName());
            if (getOptions().getEditable() == null) {
                getOptions().setEditable(true);
            }
            getOptions().setEventClick("this.handleEventClick.bind(this)");
        }
        if (receiveEvent != null && getOptions().getEventReceive() == null) {
            // \t\taddAttribute("event-receive", receiveEvent.getClassCanonicalName());
            if (getOptions().getEditable() == null) {
                getOptions().setEditable(true);
            }
            getOptions().setEventReceive("this.handleEventReceive.bind(this)");
        }
        if (eventResizeEvent != null && getOptions().getEventResize() == null) {
            // \taddAttribute("event-resize", eventResizeEvent.getClassCanonicalName());
            if (getOptions().getEditable() == null) {
                getOptions().setEditable(true);
            }
            getOptions().setEventResize("this.handleEventResize.bind(this)");
        }
        if (eventDropEvent != null && getOptions().getEventDrop() == null) {
            // \taddAttribute("event-drop-event", eventDropEvent.getClassCanonicalName());
            if (getOptions().getEditable() == null) {
                getOptions().setEditable(true);
            }
            getOptions().setEventDrop("this.handleEventDrop.bind(this)");
        }
        if (dropEvent != null && getOptions().getDrop() == null) {
            // \taddAttribute("event-drop", eventDropEvent.getClassCanonicalName());
            if (getOptions().getEditable() == null) {
                getOptions().setEditable(true);
            }
            getOptions().setDrop("this.handleDropEvent.bind(this)");
        }
        if (selectEvent != null && getOptions().getSelect() == null) {
            // \taddAttribute("select", selectEvent.getClassCanonicalName());
            if (getOptions().getEditable() == null) {
                getOptions().setEditable(true);
            }
            if (getOptions().getSelectable() == null) {
                getOptions().setSelectable(true);
            }
            getOptions().setSelect("this.handleDateSelect.bind(this)");
        }

        if (eventSource != null) {
            addAttribute("event-source", eventSource);
        }
        if (externalEventContainerId != null) {
            addAttribute("externalEvents", externalEventContainerId);
        }

        // Note: Angular template slots are only added if explicitly specified by the user.
        // The enable flags merely allow template support but do not auto-generate defaults.
        // Users must explicitly create and add NgTemplateElement instances to customize rendering.

        registerWebSocketListeners();

        super.init();
    }

    @Override
    public List<String> interfaces() {
        return List.of("AfterViewInit");
    }

    /**
     * Returns the options if any is required
     *
     * @return
     */
    @Override
    public FullCalendarOptions<?> getOptions() {
        if (options == null) {
            options = new FullCalendarOptions<>();
        }
        return options;
    }

    /**
     * Returns the date click event.
     *
     * @return the date click event, null when it was not set
     */
    public FullCalendarDateClickEvent getDateClickEvent() {
        return dateClickEvent;
    }

    /**
     * Sets the date click event.
     *
     * @param dateClickEvent the new date click event
     * @return this
     */
    public @org.jspecify.annotations.NonNull J setDateClickEvent(FullCalendarDateClickEvent dateClickEvent) {
        this.dateClickEvent = dateClickEvent;
        return (J) this;
    }

    /**
     * Sets the options.
     *
     * @param options the new options
     * @return this
     */
    public @org.jspecify.annotations.NonNull J setOptions(FullCalendarOptions<?> options) {
        this.options = options;
        return (J) this;
    }

    /**
     * Returns the event source.
     *
     * @return the event source, null when it was not set
     */
    public String getEventSource() {
        return eventSource;
    }

    /**
     * Sets the event source.
     *
     * @param eventSource the new event source
     * @return this
     */
    public @org.jspecify.annotations.NonNull J setEventSource(String eventSource) {
        this.eventSource = eventSource;
        return (J) this;
    }

    /**
     * Returns the external event container id.
     *
     * @return the external event container id, null when it was not set
     */
    public String getExternalEventContainerId() {
        return externalEventContainerId;
    }

    /**
     * Sets the external event container id.
     *
     * @param externalEventContainerId the new external event container id
     * @return this
     */
    public @org.jspecify.annotations.NonNull J setExternalEventContainerId(String externalEventContainerId) {
        this.externalEventContainerId = externalEventContainerId;
        return (J) this;
    }

    /**
     * Returns the event click event.
     *
     * @return the event click event, null when it was not set
     */
    public FullCalendarEventClickEvent getEventClickEvent() {
        return eventClickEvent;
    }

    /**
     * Sets the event click event.
     *
     * @param eventClickEvent the new event click event
     * @return this
     */
    public @org.jspecify.annotations.NonNull J setEventClickEvent(FullCalendarEventClickEvent eventClickEvent) {
        this.eventClickEvent = eventClickEvent;
        return (J) this;
    }

    /**
     * Returns the receive event.
     *
     * @return the receive event, null when it was not set
     */
    public FullCalendarEventReceiveEvent getReceiveEvent() {
        return receiveEvent;
    }

    /**
     * Sets the receive event.
     *
     * @param receiveEvent the new receive event
     * @return this
     */
    public @org.jspecify.annotations.NonNull J setReceiveEvent(FullCalendarEventReceiveEvent receiveEvent) {
        this.receiveEvent = receiveEvent;
        return (J) this;
    }

    /**
     * Returns the event resize event.
     *
     * @return the event resize event, null when it was not set
     */
    public FullCalendarEventResizeEvent getEventResizeEvent() {
        return eventResizeEvent;
    }

    /**
     * Sets the event resize event.
     *
     * @param eventResizeEvent the new event resize event
     * @return this
     */
    public @org.jspecify.annotations.NonNull J setEventResizeEvent(FullCalendarEventResizeEvent eventResizeEvent) {
        this.eventResizeEvent = eventResizeEvent;
        return (J) this;
    }

    /**
     * Returns the event drop event.
     *
     * @return the event drop event, null when it was not set
     */
    public FullCalendarEventDropEvent getEventDropEvent() {
        return eventDropEvent;
    }

    /**
     * Sets the event drop event.
     *
     * @param eventDropEvent the new event drop event
     * @return this
     */
    public @org.jspecify.annotations.NonNull J setEventDropEvent(FullCalendarEventDropEvent eventDropEvent) {
        this.eventDropEvent = eventDropEvent;
        return (J) this;
    }

    /**
     * Returns the select event.
     *
     * @return the select event, null when it was not set
     */
    public FullCalendarSelectEvent getSelectEvent() {
        return selectEvent;
    }

    /**
     * Sets the select event.
     *
     * @param selectEvent the new select event
     * @return this
     */
    public @org.jspecify.annotations.NonNull J setSelectEvent(FullCalendarSelectEvent selectEvent) {
        this.selectEvent = selectEvent;
        return (J) this;
    }

    /**
     * Returns the drop event.
     *
     * @return the drop event, null when it was not set
     */
    public FullCalendarDropEvent getDropEvent() {
        return dropEvent;
    }

    /**
     * Sets the drop event.
     *
     * @param dropEvent the new drop event
     * @return this
     */
    public @org.jspecify.annotations.NonNull J setDropEvent(FullCalendarDropEvent dropEvent) {
        this.dropEvent = dropEvent;
        return (J) this;
    }

    /**
     * Two calendars are equal when they are of compatible classes and have the same component id.
     *
     * @param o the object to compare with
     * @return true if the other object is a calendar with the same id
     */
    public boolean equals(Object o) {
        if (o == null) {
            return false;
        }
        if (getClass().isAssignableFrom(o.getClass())) {
            return getID().equals(((FullCalendar<?>) o).getID());
        }
        return false;
    }

    /**
     * Returns the hash code of the component id.
     *
     * @return the hash code
     */
    public int hashCode() {
        return getID().hashCode();
    }

    protected String getListenerName() {
        return getID();
    }

    protected String getListenerNameResources() {
        return getID() + "Resources";
    }

    protected String getListenerNameOnLoadOptions() {
        return getID() + "Options";
    }

    protected String getListenerNameAdd() {
        return getID() + "Add";
    }

    protected String getListenerNameEdit() {
        return getID() + "Edit";
    }

    protected String getListenerNameDelete() {
        return getID() + "Delete";
    }

    /**
     * Override to provide the initial events
     *
     * @return
     */
    public @NotNull FullCalendarEventsList getInitialEvents() {
        return new FullCalendarEventsList();
    }

    /**
     * Returns the options the server pushes to the client when the calendar has loaded, and that the client merges into
     * its current options.
     * <p>
     * The options of {@link #getOptions()} are already compiled into the generated component, and they carry members
     * that only exist as client script, such as {@code plugins} and the handler bindings. They are not valid JSON on the
     * wire, so they are not pushed by default. Override this method to return a fresh options object that holds
     * data-only settings, for example the {@code timeZone}, the locale or the {@code firstDay} of the current session.
     *
     * @return the options to push, null (the default) when the options of the component are enough
     */
    public FullCalendarOptions<?> getOnLoadOptions() {
        return null;
    }

    protected void registerWebSocketListeners() {
        if (!IGuicedWebSocket.isWebSocketReceiverRegistered(getListenerName())) {
            IGuicedWebSocket.addWebSocketMessageReceiver(new InitialEventsReceiver(getListenerName(), getClass()));
        }
        if (!IGuicedWebSocket.isWebSocketReceiverRegistered(getListenerNameOnLoadOptions())) {
            IGuicedWebSocket.addWebSocketMessageReceiver(
                    new OnLoadOptionsReceiver(getListenerNameOnLoadOptions(), getClass()));
        }
    }

    protected static class InitialEventsReceiver extends WebSocketAbstractCallReceiver<InitialEventsReceiver> {
        private String listenerName;
        private Class<? extends FullCalendar> actionClass;

        public InitialEventsReceiver() {}

        public InitialEventsReceiver(String listenerName, Class<? extends FullCalendar> actionClass) {
            this.listenerName = listenerName;
            this.actionClass = actionClass;
        }

        @Override
        public String getMessageDirector() {
            return listenerName;
        }

        @Override
        public io.smallrye.mutiny.Uni<AjaxResponse<?>> action(AjaxCall<?> call, AjaxResponse<?> response) {
            return io.smallrye.mutiny.Uni.createFrom().item(() -> {
                try {
                    actionClass = (Class<? extends FullCalendar>) Class.forName(call.getClassName());
                    listenerName = call.getUnknownFields().get("listenerName").toString();
                } catch (ClassNotFoundException e) {
                    e.printStackTrace();
                }
                FullCalendarEventsList initialEvents =
                        IGuiceContext.get(actionClass).getInitialEvents();
                if (initialEvents == null) {
                    return null;
                }
                response.addDataResponse(listenerName, initialEvents);
                return response;
            });
        }
    }

    protected static class OnLoadOptionsReceiver extends WebSocketAbstractCallReceiver<OnLoadOptionsReceiver> {
        private String listenerName;
        private Class<? extends FullCalendar> actionClass;

        public OnLoadOptionsReceiver() {}

        public OnLoadOptionsReceiver(String listenerName, Class<? extends FullCalendar> actionClass) {
            this.listenerName = listenerName;
            this.actionClass = actionClass;
        }

        @Override
        public String getMessageDirector() {
            return listenerName;
        }

        @Override
        public io.smallrye.mutiny.Uni<AjaxResponse<?>> action(AjaxCall<?> call, AjaxResponse<?> response) {
            return io.smallrye.mutiny.Uni.createFrom().item(() -> {
                try {
                    actionClass = (Class<? extends FullCalendar>) Class.forName(call.getClassName());
                    listenerName = call.getUnknownFields().get("listenerName").toString();
                } catch (ClassNotFoundException e) {
                    e.printStackTrace();
                }
                FullCalendarOptions<?> initialEvents =
                        IGuiceContext.get(actionClass).getOnLoadOptions();
                if (initialEvents == null) {
                    return null;
                }
                response.addDataResponse(listenerName, initialEvents);
                return response;
            });
        }
    }
}
