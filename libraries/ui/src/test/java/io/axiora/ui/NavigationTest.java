package io.axiora.ui;

import io.axiora.ui.AxNavbar.AxNavbar;
import io.axiora.ui.AxPagination.AxPagination;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NavigationTest
{
    @Test
    void onlyValidPageChangesEmit()
    {
        var pager = new AxPagination();
        var events = new ArrayList<Integer>();
        pager.pageChange.subscribe(events::add);
        pager.pageCount.set(2);
        pager.previous();
        pager.select(1);
        pager.next();
        pager.next();
        pager.disabled.set(true);
        pager.previous();
        assertEquals(2, pager.current.get());
        pager.disabled.set(false);
        pager.previous();
        assertEquals(List.of(2, 1), events);
        pager.pageCount.set(0);
        pager.next();
        assertTrue(pager.pages.get().isEmpty());
        assertEquals(0, pager.current.get());
        assertEquals(2, events.size());
    }

    @Test
    void clampsAndWindowsLargePageRanges()
    {
        var pager = new AxPagination();
        pager.pageCount.set(Integer.MAX_VALUE);
        pager.page.set(-1);
        assertEquals(1, pager.current.get());
        pager.page.set(42);
        assertEquals(List.of(40, 41, 42, 43, 44),
                pager.pages.get().stream().map(AxPagination.Page::number).toList());
        assertEquals("page", pager.pages.get().get(2).current());
        pager.page.set(Integer.MAX_VALUE);
        pager.next();
        assertEquals(Integer.MAX_VALUE, pager.pages.get().getLast().number());
        pager.pageCount.set(3);
        assertEquals(3, pager.current.get());
        assertEquals(3, pager.pages.get().size());
    }

    @Test
    void togglingNavbarPublishesExpandedState()
    {
        var navbar = new AxNavbar();
        var events = new ArrayList<Boolean>();
        navbar.expandedChange.subscribe(events::add);
        navbar.toggle();
        navbar.toggle();
        assertEquals(List.of(true, false), events);
    }
}
