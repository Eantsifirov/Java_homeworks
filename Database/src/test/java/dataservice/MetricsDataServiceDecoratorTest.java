package dataservice;

import dataservice.api.DataService;
import dataservice.decorator.MetricsDataServiceDecorator;
import dataservice.support.RecordingDataService;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class MetricsDataServiceDecoratorTest {
    private record Metric(String operation, long elapsedNanos) {
    }

    private final RecordingDataService delegate = new RecordingDataService();
    private final List<Metric> metrics = new ArrayList<>();

    @Test
    void recordsDurationForAllSuccessfulOperations() {
        long[] times = {10, 17, 20, 32, 40, 55};
        int[] index = {0};
        DataService service = new MetricsDataServiceDecorator(delegate,
                () -> times[index[0]++], (op, nanos) -> metrics.add(new Metric(op, nanos)));
        service.saveData("k", "v");
        assertEquals("v", delegate.data.get("k"));
        assertEquals(Optional.of("v"), service.findDataByKey("k"));
        assertTrue(service.deleteData("k"));
        assertEquals(List.of(new Metric("save", 7), new Metric("find", 12), new Metric("delete", 15)), metrics);
        assertEquals(6, index[0]);
        assertEquals(1, delegate.saveCalls);
        assertEquals(1, delegate.findCalls);
        assertEquals(1, delegate.deleteCalls);
    }

    @Test
    void recordsDurationForFailedOperationsAndPreservesException() {
        long[] times = {1, 4, 10, 15, 20, 28};
        int[] index = {0};
        DataService service = new MetricsDataServiceDecorator(delegate,
                () -> times[index[0]++], (op, nanos) -> metrics.add(new Metric(op, nanos)));
        IllegalStateException failure = new IllegalStateException("failed");
        delegate.findFailure = failure;
        delegate.saveFailure = failure;
        delegate.deleteFailure = failure;
        assertSame(failure, assertThrows(IllegalStateException.class, () -> service.findDataByKey("k")));
        assertSame(failure, assertThrows(IllegalStateException.class, () -> service.saveData("k", "v")));
        assertSame(failure, assertThrows(IllegalStateException.class, () -> service.deleteData("k")));
        assertEquals(List.of(new Metric("find", 3), new Metric("save", 5), new Metric("delete", 8)), metrics);
        assertEquals(6, index[0]);
        assertEquals(1, delegate.findCalls);
        assertEquals(1, delegate.saveCalls);
        assertEquals(1, delegate.deleteCalls);
    }
}
