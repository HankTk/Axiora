package io.axiora.ui;

import io.axiora.ui.AxPopover.AxPopover;
import io.axiora.ui.AxToast.AxToast;
import io.axiora.ui.AxTooltip.AxTooltip;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OverlayTest
{
    @Test
    void tooltipsHaveDistinctDescriptionIds()
    {
        assertNotEquals(new AxTooltip().tipId, new AxTooltip().tipId);
    }

    @Test
    void popoverDescribesTriggerOnlyWhileOpen()
    {
        var help = new AxPopover();
        var events = new ArrayList<Boolean>();
        help.openChange.subscribe(events::add);
        assertNull(help.description.get());
        help.toggle();
        assertEquals(help.panelId, help.description.get());
        help.toggle();
        assertNull(help.description.get());
        assertEquals(List.of(true, false), events);
    }

    @Test
    void toastEmitsOneClosePerOpening()
    {
        var toast = new AxToast();
        var events = new ArrayList<Boolean>();
        toast.openChange.subscribe(events::add);
        toast.dismiss();
        toast.open.set(true);
        toast.dismiss();
        toast.dismiss();
        assertFalse(toast.open.get());
        assertEquals(List.of(false), events);
    }
}
