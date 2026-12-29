package io.axiora.ui;

import io.axiora.ui.AxDataGrid.AxDataGrid;
import io.axiora.ui.AxDatePicker.AxDatePicker;
import java.time.YearMonth;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ControlsTest
{
    @Test
    void editUsesOriginalPositionEvenForDuplicateRows()
    {
        var grid = new AxDataGrid();
        var before = List.of(List.of("Z"), List.of("A"), List.of("A"));
        grid.columns.set(List.of("Name"));
        grid.rows.set(before);
        var emitted = new AtomicReference<List<List<String>>>();
        grid.rowsChange.subscribe(emitted::set);
        grid.sortBy(0);
        grid.edit(grid.displayed.get().get(1).source(), 0);
        grid.draft.set("B");
        grid.save();
        assertEquals(List.of(List.of("Z"), List.of("A"), List.of("B")), emitted.get());
        assertEquals("A", before.get(2).getFirst());
        grid.sortBy(0);
        assertEquals("Z", grid.displayed.get().getFirst().cells().getFirst());
    }

    @Test
    void refreshCancelsPendingEdit()
    {
        var grid = new AxDataGrid();
        grid.columns.set(List.of("Name"));
        grid.rows.set(List.of(List.of("A")));
        grid.edit(0, 0);
        grid.draft.set("B");
        grid.rows.set(List.of(List.of("C")));
        grid.onChanges();
        grid.save();
        assertEquals(-1, grid.editingRow.get());
        assertEquals("C", grid.rows.get().getFirst().getFirst());
    }

    @Test
    void leapDayAndYearBoundary()
    {
        var picker = new AxDatePicker();
        picker.value.set("2024-02-29");
        picker.toggle();
        assertEquals("2024-02-29", picker.days.get().getLast().iso());
        picker.previous();
        picker.previous();
        assertEquals(YearMonth.of(2023, 12), picker.month.get());
        picker.next();
        assertEquals(YearMonth.of(2024, 1), picker.month.get());
    }
}
