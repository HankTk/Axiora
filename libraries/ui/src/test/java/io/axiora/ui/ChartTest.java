package io.axiora.ui;

import io.axiora.ui.AxChart.AxChart;
import io.axiora.ui.AxChart.AxChart.Item;
import io.axiora.ui.AxChart.AxChart.Series;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ChartTest
{
    @Test
    void barsShareZeroAndRescaleWhenDataChanges()
    {
        var chart = new AxChart();
        chart.items.set(List.of(new Item("A", -10), new Item("B", 30)));
        assertEquals("left:0.0%;width:25.0%", chart.bars.get().getFirst().style());
        assertEquals("left:25.0%;width:75.0%", chart.bars.get().getLast().style());
        chart.items.set(List.of(new Item("A", Long.MIN_VALUE), new Item("B", -1)));
        assertEquals("left:0.0%;width:100.0%", chart.bars.get().getFirst().style());
        chart.items.set(List.of(new Item("A", 10)));
        assertEquals("left:0.0%;width:100.0%", chart.bars.get().getFirst().style());
    }

    @Test
    void emptyAndZeroValuesAreSafe()
    {
        var chart = new AxChart();
        assertTrue(chart.bars.get().isEmpty());
        chart.items.set(List.of(new Item("A", 0)));
        assertEquals("left:0.0%;width:0.0%", chart.bars.get().getFirst().style());
        chart.items.set(List.of());
        assertTrue(chart.bars.get().isEmpty());
    }

    @Test
    void verticalBarsAndLineUseTheSameScale()
    {
        var chart = new AxChart();
        chart.type.set("vertical");
        chart.items.set(List.of(new Item("A", -1), new Item("B", 3)));
        assertEquals("bottom:0.0%;height:25.0%", chart.bars.get().getFirst().style());
        assertEquals("bottom:25.0%;height:75.0%", chart.bars.get().getLast().style());
        chart.type.set("line");
        assertEquals("25.0,100.0 75.0,0.0", chart.lines.get().getFirst().points());
        chart.items.set(List.of(new Item("A", 0)));
        assertEquals("50.0,100.0", chart.lines.get().getFirst().points());
    }

    @Test
    void pieRequiresNonNegativeValuesAndAPositiveTotal()
    {
        var chart = new AxChart();
        chart.type.set("pie");
        chart.items.set(List.of(new Item("A", -1), new Item("B", 3)));
        assertTrue(chart.slices.get().isEmpty());
        chart.items.set(List.of(new Item("A", 0)));
        assertTrue(chart.slices.get().isEmpty());
        chart.items.set(List.of(new Item("A", 1), new Item("B", 3)));
        assertTrue(chart.slices.get().getFirst().path().endsWith("100.0 50.0 Z"));
        assertTrue(chart.slices.get().getLast().path().startsWith("M50 50 L100.0 50.0 "));
        chart.items.set(List.of(new Item("A", 0), new Item("B", 5)));
        assertTrue(chart.slices.get().getFirst().path().isEmpty());
        assertEquals(2, chart.slices.get().getLast().path().chars().filter(c -> c == 'A').count());
    }

    @Test
    void lineSeriesShareAnAxisAndUpdateTogether()
    {
        var chart = new AxChart();
        chart.type.set("line");
        var first = new Series("A", List.of(new Item("Jan", -1), new Item("Feb", 1)));
        var second = new Series("B", List.of(new Item("Jan", 3), new Item("Feb", 0)));
        chart.series.set(List.of(first, second));
        assertFalse(chart.empty.get());
        var lines = chart.lines.get();
        assertEquals("25.0,100.0 75.0,50.0", lines.getFirst().points());
        assertEquals("25.0,0.0 75.0,75.0", lines.getLast().points());
        assertNotEquals(lines.getFirst().style(), lines.getLast().style());
        chart.series.set(List.of(first));
        assertEquals("25.0,100.0 75.0,0.0", chart.lines.get().getFirst().points());
        chart.series.set(List.of());
        assertTrue(chart.empty.get());
    }

    @Test
    void mismatchedCategoryLabelsAreRejected()
    {
        var chart = new AxChart();
        chart.type.set("line");
        chart.series.set(List.of(new Series("A", List.of(new Item("Jan", 1))),
                new Series("B", List.of(new Item("Feb", 2)))));
        assertThrows(IllegalArgumentException.class, chart.lines::get);
    }

    @Test
    void groupedBarsShareZeroAndColorsAcrossOrientations()
    {
        var chart = new AxChart();
        chart.series.set(List.of(
                new Series("A", List.of(new Item("Jan", -10), new Item("Feb", 0))),
                new Series("B", List.of(new Item("Jan", 30), new Item("Feb", 10)))));
        assertFalse(chart.empty.get());
        var january = chart.groups.get().getFirst().entries();
        assertEquals("left:25.0%", january.getFirst().bar().axis());
        assertEquals("left:0.0%;width:25.0%", january.getFirst().bar().style());
        assertEquals("left:25.0%;width:75.0%", january.getLast().bar().style());
        assertNotEquals(january.getFirst().key().style(), january.getLast().key().style());
        chart.type.set("vertical");
        var february = chart.groups.get().getLast().entries();
        assertEquals("bottom:25.0%;height:0.0%", february.getFirst().bar().style());
        assertEquals("bottom:25.0%;height:25.0%", february.getLast().bar().style());
        assertEquals(january.getLast().key(), february.getLast().key());
        chart.series.set(List.of());
        assertTrue(chart.empty.get());
        assertTrue(chart.groups.get().isEmpty());
    }
}
