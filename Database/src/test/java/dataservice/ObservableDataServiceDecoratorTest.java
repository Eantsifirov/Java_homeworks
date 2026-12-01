package dataservice;

import dataservice.event.DataEvent;
import dataservice.event.DataOperation;
import dataservice.event.DataServiceListener;
import dataservice.event.ObservableDataServiceDecorator;
import dataservice.support.RecordingDataService;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ObservableDataServiceDecoratorTest {
    private final RecordingDataService delegate = new RecordingDataService();
    private final ObservableDataServiceDecorator service = new ObservableDataServiceDecorator(delegate);

    @Test
    void registersOnceAndUnsubscribes() {
        List<DataEvent> events = new ArrayList<>();
        DataServiceListener listener = events::add;
        assertTrue(service.addListener(listener));
        assertFalse(service.addListener(listener));
        service.saveData("k", "v");
        assertEquals(1, events.size());
        assertTrue(service.removeListener(listener));
        assertFalse(service.removeListener(listener));
        service.saveData("k", "v2");
        assertEquals(1, events.size());
    }

    @Test
    void publishesOnlySuccessfulMutationsWithCorrectFields() {
        List<DataEvent> events = new ArrayList<>();
        service.addListener(events::add);
        service.saveData("k", "v");
        assertEquals("v", delegate.data.get("k"));
        assertEquals(1, events.size());
        DataEvent saved = events.get(0);
        assertEquals(DataOperation.SAVED, saved.operation());
        assertEquals("k", saved.key());
        assertEquals(Optional.of("v"), saved.value());
        assertEquals(Optional.of("v"), service.findDataByKey("k"));
        assertEquals(1, events.size());
        assertTrue(service.deleteData("k"));
        assertFalse(delegate.data.containsKey("k"));
        assertEquals(2, events.size());
        DataEvent deleted = events.get(1);
        assertEquals(DataOperation.DELETED, deleted.operation());
        assertEquals("k", deleted.key());
        assertEquals(Optional.empty(), deleted.value());
        assertFalse(service.deleteData("k"));
        assertEquals(2, events.size());
    }

    @Test
    void changesToSubscriptionsAffectOnlyNextEventAndOrderIsPreserved() {
        List<String> calls = new ArrayList<>();
        DataServiceListener second = event -> calls.add("second:" + event.key());
        DataServiceListener third = event -> calls.add("third:" + event.key());
        service.addListener(event -> {
            calls.add("first:" + event.key());
            service.removeListener(second);
            service.addListener(third);
        });
        service.addListener(second);
        service.saveData("a", "v");
        assertEquals(List.of("first:a", "second:a"), calls);
        service.saveData("b", "v");
        assertEquals(List.of("first:a", "second:a", "first:b", "third:b"), calls);
    }

}
