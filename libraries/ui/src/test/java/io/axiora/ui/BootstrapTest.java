package io.axiora.ui;

import io.axiora.ui.AxButton.AxButton;
import io.axiora.ui.AxModal.AxModal;
import io.axiora.ui.AxNav.AxNav;
import io.axiora.ui.AxTabs.AxTabs;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BootstrapTest
{
    @Test
    void contextualStylesAndLink()
    {
        var button = new AxButton();
        for (var color : List.of("primary", "secondary", "success", "danger", "warning", "info", "light", "dark"))
        {
            button.variant.set(color);
            button.outline.set(false);
            assertEquals("btn btn-" + color, button.classes.get());
            button.outline.set(true);
            assertEquals("btn btn-outline-" + color, button.classes.get());
        }
        button.variant.set("link");
        button.size.set("sm");
        button.block.set(true);
        assertEquals("btn btn-link btn-sm w-100", button.classes.get());
    }

    @Test
    void modalBreakpoints()
    {
        var modal = new AxModal();
        for (var breakpoint : List.of("sm", "md", "lg", "xl", "xxl"))
        {
            modal.fullscreen.set(breakpoint);
            assertEquals("modal-dialog modal-fullscreen-" + breakpoint + "-down", modal.classes.get());
        }
        modal.fullscreen.set("always");
        assertEquals("modal-dialog modal-fullscreen", modal.classes.get());
    }

    @Test
    void disabledTabsAndNavigationLayout()
    {
        assertEquals("nav nav-pills nav-justified justify-content-center", AxNav.styles("pills", "center", false, true, false));
        var tabs = new AxTabs();
        tabs.items.set(List.of("A", "B"));
        tabs.disabled.set(List.of(0));
        assertEquals(1, tabs.current.get());
        tabs.select(1);
        tabs.select(0);
        assertEquals(1, tabs.selected.get());
        tabs.disabled.set(List.of(0, 1));
        assertEquals(-1, tabs.current.get());
    }
}
