package ru.isis.customeranalytics.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import ru.isis.customeranalytics.dto.NumberStats;

class StatisticsCalculatorTest {
    @Test
    void calculatesAverageMedianAndMode() {
        NumberStats stats = StatisticsCalculator.calculate("orders", List.of(1D, 2D, 2D, 7D));

        assertThat(stats.getCount()).isEqualTo(4);
        assertThat(stats.getAverage()).isEqualTo(3D);
        assertThat(stats.getMedian()).isEqualTo(2D);
        assertThat(stats.getMode()).isEqualTo(2D);
        assertThat(stats.getMin()).isEqualTo(1D);
        assertThat(stats.getMax()).isEqualTo(7D);
    }
}
