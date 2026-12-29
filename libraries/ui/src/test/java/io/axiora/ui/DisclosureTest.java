package io.axiora.ui;

import io.axiora.ui.AxAccordion.AxAccordion;
import io.axiora.ui.AxCollapse.AxCollapse;
import io.axiora.ui.AxDropdown.AxDropdown;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DisclosureTest
{
    @Test
    void collapsedStateAndEventsStayInSync()
    {
        var collapse = new AxCollapse();
        var events = new ArrayList<Boolean>();
        collapse.expandedChange.subscribe(events::add);
        collapse.toggle();
        collapse.disabled.set(true);
        collapse.toggle();
        assertTrue(collapse.expanded.get());
        collapse.disabled.set(false);
        collapse.toggle();
        assertEquals(List.of(true, false), events);
        assertNotEquals(collapse.panelId, new AxCollapse().panelId);
    }

    @Test
    void accordionHasOneActiveSectionAndStablePanelIds()
    {
        var accordion = new AxAccordion();
        accordion.items.set(List.of(new AxAccordion.Item("One", "A"),
                new AxAccordion.Item("Locked", "B", true), new AxAccordion.Item("Three", "C")));
        var events = new ArrayList<Integer>();
        accordion.activeChange.subscribe(events::add);
        accordion.toggle(-1);
        accordion.toggle(0);
        accordion.toggle(1);
        accordion.toggle(3);
        assertEquals(0, accordion.active.get());
        accordion.toggle(2);
        accordion.toggle(2);
        assertEquals(List.of(0, 2, -1), events);
        var first = accordion.panels.get().getFirst();
        assertNotEquals(first.panelId(), accordion.panels.get().getLast().panelId());
        accordion.items.set(List.of(new AxAccordion.Item("First", "Updated")));
        assertEquals(first.panelId(), accordion.panels.get().getFirst().panelId());
    }

    @Test
    void dropdownOnlyEmitsChangedEnabledValues()
    {
        var menu = new AxDropdown();
        var events = new ArrayList<String>();
        menu.selectedChange.subscribe(events::add);
        menu.toggle();
        assertFalse(menu.open.get());
        menu.options.set(List.of(new AxDropdown.Option("a", "Alpha", true), new AxDropdown.Option("b", "Beta")));
        menu.choose(1);
        menu.toggle();
        menu.choose(0);
        menu.choose(2);
        assertTrue(menu.open.get());
        assertTrue(events.isEmpty());
        menu.choose(1);
        assertFalse(menu.open.get());
        assertEquals("b", menu.selected.get());
        menu.toggle();
        menu.choose(1);
        assertEquals(List.of("b"), events);
        menu.toggle();
        menu.disabled.set(true);
        menu.onChanges();
        assertFalse(menu.open.get());
        menu.toggle();
        assertFalse(menu.open.get());
    }
}
