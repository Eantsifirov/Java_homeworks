package dataservice;

import dataservice.api.DataService;
import dataservice.cache.CachingDataServiceDecorator;
import dataservice.decorator.LoggingDataServiceDecorator;
import dataservice.decorator.MetricsDataServiceDecorator;
import dataservice.decorator.ValidationDataServiceDecorator;
import dataservice.event.ObservableDataServiceDecorator;
import dataservice.support.RecordingDataService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DecoratorDependenciesTest {
    @Test
    void rejectsNullDependenciesInConstructors() {
        DataService delegate = new RecordingDataService();
        assertThrows(NullPointerException.class, () -> new ValidationDataServiceDecorator(null));
        assertThrows(NullPointerException.class, () -> new CachingDataServiceDecorator(null, (k, r) -> true));
        assertThrows(NullPointerException.class, () -> new CachingDataServiceDecorator(delegate, null));
        assertThrows(NullPointerException.class, () -> new LoggingDataServiceDecorator(null, m -> {
        }));
        assertThrows(NullPointerException.class, () -> new LoggingDataServiceDecorator(delegate, null));
        assertThrows(NullPointerException.class, () -> new MetricsDataServiceDecorator(null, () -> 0L, (o, n) -> {
        }));
        assertThrows(NullPointerException.class, () -> new MetricsDataServiceDecorator(delegate, null, (o, n) -> {
        }));
        assertThrows(NullPointerException.class, () -> new MetricsDataServiceDecorator(delegate, () -> 0L, null));
        assertThrows(NullPointerException.class, () -> new ObservableDataServiceDecorator(null));
    }
}
