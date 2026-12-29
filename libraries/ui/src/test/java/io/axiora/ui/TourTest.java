package io.axiora.ui;

import io.axiora.ui.AxCarousel.AxCarousel;
import io.axiora.ui.AxOffcanvas.AxOffcanvas;
import io.axiora.ui.AxScrollspy.AxScrollspy;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TourTest
{
    @Test
    void drawerEmitsOnlyWhenActuallyClosed()
    {
        var drawer = new AxOffcanvas();
        var changes = new ArrayList<Boolean>();
        drawer.openChange.subscribe(changes::add);
        drawer.dismiss();
        drawer.open.set(true);
        drawer.dismiss();
        drawer.dismiss();
        assertFalse(drawer.open.get());
        assertEquals(List.of(false), changes);
        assertNotEquals(drawer.titleId, new AxOffcanvas().titleId);
    }

    @Test
    void carouselWrapsOnlyWhenEnabled()
    {
        var carousel = new AxCarousel();
        var changes = new ArrayList<Integer>();
        carousel.activeChange.subscribe(changes::add);
        carousel.previous();
        carousel.next();
        assertEquals(-1, carousel.current.get());
        var first = new AxCarousel.Slide("First", "A");
        carousel.items.set(List.of(first));
        carousel.next();
        assertTrue(changes.isEmpty());
        carousel.items.set(List.of(first, new AxCarousel.Slide("Second", "B")));
        carousel.previous();
        carousel.next();
        carousel.wrap.set(false);
        carousel.previous();
        carousel.next();
        carousel.next();
        assertEquals(List.of(1, 0, 1), changes);
        carousel.items.set(List.of(first));
        assertEquals(0, carousel.current.get());
    }

    @Test
    void scrollspyIgnoresInvalidAndRepeatedActivations()
    {
        var spy = new AxScrollspy();
        var changes = new ArrayList<Integer>();
        spy.activeChange.subscribe(changes::add);
        spy.select(0);
        assertEquals(-1, spy.current.get());
        var first = new AxScrollspy.Section("First", "A");
        spy.items.set(List.of(first, new AxScrollspy.Section("Second", "B")));
        spy.select(-1);
        spy.select(2);
        spy.select(1);
        spy.select(1);
        assertEquals(List.of(1), changes);
        spy.items.set(List.of(first));
        assertEquals(0, spy.current.get());
        assertNotEquals(spy.prefix, new AxScrollspy().prefix);
    }
}
