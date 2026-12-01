package dataservice;

import dataservice.api.DataService;
import dataservice.decorator.LoggingDataServiceDecorator;
import dataservice.support.RecordingDataService;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class LoggingDataServiceDecoratorTest {
    private final RecordingDataService delegate = new RecordingDataService();
    private final List<String> logs = new ArrayList<>();
    private final DataService service = new LoggingDataServiceDecorator(delegate, logs::add);

    @Test
    void logsExactMessagesAndPreservesResults() {
        assertEquals(Optional.empty(), service.findDataByKey("k"));
        service.saveData("k", "v");
        assertEquals("v", delegate.data.get("k"));
        assertEquals(Optional.of("v"), service.findDataByKey("k"));
        assertTrue(service.deleteData("k"));
        assertFalse(service.deleteData("k"));
        assertEquals(List.of("find key=k found=false", "save key=k", "find key=k found=true",
                "delete key=k deleted=true", "delete key=k deleted=false"), logs);
        assertEquals(2, delegate.findCalls);
        assertEquals(1, delegate.saveCalls);
        assertEquals(2, delegate.deleteCalls);
    }

    @Test
    void failedCallsDoNotLogAndPreserveException() {
        IllegalStateException failure = new IllegalStateException("failed");
        delegate.findFailure = failure;
        delegate.saveFailure = failure;
        delegate.deleteFailure = failure;
        assertSame(failure, assertThrows(IllegalStateException.class, () -> service.findDataByKey("k")));
        assertSame(failure, assertThrows(IllegalStateException.class, () -> service.saveData("k", "v")));
        assertSame(failure, assertThrows(IllegalStateException.class, () -> service.deleteData("k")));
        assertTrue(logs.isEmpty());
        assertEquals(1, delegate.findCalls);
        assertEquals(1, delegate.saveCalls);
        assertEquals(1, delegate.deleteCalls);
    }
}
