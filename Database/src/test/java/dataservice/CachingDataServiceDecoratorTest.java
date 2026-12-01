package dataservice;

import dataservice.api.DataService;
import dataservice.cache.CachePolicies;
import dataservice.cache.CachingDataServiceDecorator;
import dataservice.support.RecordingDataService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class CachingDataServiceDecoratorTest {
    private final RecordingDataService delegate = new RecordingDataService();

    @Test
    void firstFindCallsDelegateAndSecondUsesCache() {
        delegate.saveData("k", "v");
        DataService service = new CachingDataServiceDecorator(delegate, CachePolicies.presentResultsOnly());
        assertEquals(Optional.of("v"), service.findDataByKey("k"));
        assertEquals(1, delegate.findCalls);
        assertEquals(Optional.of("v"), service.findDataByKey("k"));
        assertEquals(1, delegate.findCalls);
    }

    @Test
    void presentResultsOnlyDoesNotCacheMisses() {
        DataService service = new CachingDataServiceDecorator(delegate, CachePolicies.presentResultsOnly());
        assertEquals(Optional.empty(), service.findDataByKey("k"));
        assertEquals(Optional.empty(), service.findDataByKey("k"));
        assertEquals(2, delegate.findCalls);
    }

    @Test
    void allResultsCachesMisses() {
        DataService service = new CachingDataServiceDecorator(delegate, CachePolicies.allResults());
        assertEquals(Optional.empty(), service.findDataByKey("k"));
        assertEquals(Optional.empty(), service.findDataByKey("k"));
        assertEquals(1, delegate.findCalls);
    }

    @Test
    void saveUpdatesCacheAndDeleteInvalidates() {
        delegate.data.put("k", "old");
        DataService service = new CachingDataServiceDecorator(delegate, CachePolicies.presentResultsOnly());
        assertEquals(Optional.of("old"), service.findDataByKey("k"));
        service.saveData("k", "new");
        assertEquals("new", delegate.data.get("k"));
        assertEquals(1, delegate.saveCalls);
        assertEquals(Optional.of("new"), service.findDataByKey("k"));
        assertEquals(1, delegate.findCalls);
        assertTrue(service.deleteData("k"));
        assertFalse(delegate.data.containsKey("k"));
        assertEquals(1, delegate.deleteCalls);
        assertEquals(Optional.empty(), service.findDataByKey("k"));
        assertEquals(2, delegate.findCalls);
    }

    @Test
    void deleteInvalidatesEvenWhenDelegateReturnsFalse() {
        DataService service = new CachingDataServiceDecorator(delegate, CachePolicies.allResults());
        assertEquals(Optional.empty(), service.findDataByKey("k"));
        assertFalse(service.deleteData("k"));
        assertEquals(Optional.empty(), service.findDataByKey("k"));
        assertEquals(2, delegate.findCalls);
        assertEquals(1, delegate.deleteCalls);
    }

    @Test
    void failedMutationsPreserveCachedValueAndOriginalException() {
        delegate.data.put("k", "old");
        DataService service = new CachingDataServiceDecorator(delegate, CachePolicies.allResults());
        assertEquals(Optional.of("old"), service.findDataByKey("k"));
        RuntimeException saveFailure = new IllegalStateException("save failed");
        delegate.saveFailure = saveFailure;
        assertSame(saveFailure, assertThrows(IllegalStateException.class, () -> service.saveData("k", "new")));
        assertEquals(Optional.of("old"), service.findDataByKey("k"));
        assertEquals(1, delegate.saveCalls);
        assertEquals(1, delegate.findCalls);
        RuntimeException deleteFailure = new IllegalStateException("delete failed");
        delegate.deleteFailure = deleteFailure;
        assertSame(deleteFailure, assertThrows(IllegalStateException.class, () -> service.deleteData("k")));
        assertEquals(Optional.of("old"), service.findDataByKey("k"));
        assertEquals(1, delegate.deleteCalls);
        assertEquals(1, delegate.findCalls);
    }
}
