package io.axiora.ui;

import io.axiora.ui.AxAlert.AxAlert;
import io.axiora.ui.AxCloseButton.AxCloseButton;
import io.axiora.ui.AxProgress.AxProgress;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FeedbackTest
{
    @Test
    void progressKeepsVisualAndAccessibleValuesInRange()
    {
        var progress = new AxProgress();
        progress.max.set(10);
        progress.value.set(-1);
        assertEquals(0, progress.current.get());
        progress.value.set(3);
        assertEquals("width: 30.0%", progress.width.get());
        progress.value.set(Integer.MAX_VALUE);
        assertEquals(10, progress.current.get());
        assertEquals("width: 100.0%", progress.width.get());
        progress.max.set(0);
        assertEquals(1, progress.limit.get());
        assertEquals(1, progress.current.get());
    }

    @Test
    void dismissalOnlyEmitsOncePerOpening()
    {
        var alert = new AxAlert();
        var events = new ArrayList<Boolean>();
        alert.openChange.subscribe(events::add);
        alert.dismiss();
        assertTrue(alert.open.get());
        assertTrue(events.isEmpty());
        alert.dismissible.set(true);
        alert.dismiss();
        alert.dismiss();
        assertFalse(alert.open.get());
        assertEquals(java.util.List.of(false), events);
        alert.open.set(true);
        alert.dismiss();
        assertEquals(java.util.List.of(false, false), events);
    }

    @Test
    void disabledCloseButtonSuppressesActions()
    {
        var button = new AxCloseButton();
        var clicks = new AtomicInteger();
        button.action.subscribe(ignored -> clicks.incrementAndGet());
        button.disabled.set(true);
        button.close();
        button.disabled.set(false);
        button.close();
        assertEquals(1, clicks.get());
    }
}
