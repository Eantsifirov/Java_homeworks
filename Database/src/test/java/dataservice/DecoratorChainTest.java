package dataservice;

import dataservice.api.DataService;
import dataservice.cache.CachePolicies;
import dataservice.cache.CachingDataServiceDecorator;
import dataservice.core.InMemoryDataService;
import dataservice.decorator.LoggingDataServiceDecorator;
import dataservice.decorator.MetricsDataServiceDecorator;
import dataservice.decorator.ValidationDataServiceDecorator;
import dataservice.event.DataEvent;
import dataservice.event.DataOperation;
import dataservice.event.ObservableDataServiceDecorator;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

class DecoratorChainTest {
    private record Metric(String operation, long nanos) {
    }

    private final DataService storage = new InMemoryDataService();
    private final List<String> logs = new ArrayList<>();
    private final List<Metric> metrics = new ArrayList<>();
    private final List<DataEvent> events = new ArrayList<>();
    private final AtomicLong clock = new AtomicLong();
    private final DataService service;

    DecoratorChainTest() {
        DataService cached = new CachingDataServiceDecorator(storage, CachePolicies.presentResultsOnly());
        ObservableDataServiceDecorator observable = new ObservableDataServiceDecorator(cached);
        observable.addListener(events::add);
        service = new ValidationDataServiceDecorator(
                new LoggingDataServiceDecorator(
                        new MetricsDataServiceDecorator(observable, () -> clock.getAndAdd(10),
                                (operation, nanos) -> metrics.add(new Metric(operation, nanos))),
                        logs::add));
    }

    @Test
    void validSaveReachesStorageAndProducesOneLogMetricAndEvent() {
        service.saveData("k", "v");
        assertEquals(Optional.of("v"), storage.findDataByKey("k"));
        assertEquals(List.of("save key=k"), logs);
        assertEquals(List.of(new Metric("save", 10)), metrics);
        assertEquals(List.of(new DataEvent(DataOperation.SAVED, "k", Optional.of("v"))), events);
    }

    @Test
    void invalidCallIsRejectedBeforeOtherDecorators() {
        assertThrows(IllegalArgumentException.class, () -> service.saveData("k", " "));
        assertEquals(Optional.empty(), storage.findDataByKey("k"));
        assertTrue(logs.isEmpty());
        assertTrue(metrics.isEmpty());
        assertTrue(events.isEmpty());
        assertEquals(0L, clock.get());
    }

    @Test
    void successfulDeleteInvalidatesCacheAndPublishesEvent() {
        service.saveData("k", "v");
        assertEquals(Optional.of("v"), service.findDataByKey("k"));
        logs.clear();
        metrics.clear();
        events.clear();
        assertTrue(service.deleteData("k"));
        assertEquals(Optional.empty(), storage.findDataByKey("k"));
        assertEquals(List.of(new DataEvent(DataOperation.DELETED, "k", Optional.empty())), events);
        assertEquals(Optional.empty(), service.findDataByKey("k"));
        assertEquals(1, events.size());
        assertEquals(List.of("delete key=k deleted=true", "find key=k found=false"), logs);
        assertEquals(List.of(new Metric("delete", 10), new Metric("find", 10)), metrics);
    }
}
