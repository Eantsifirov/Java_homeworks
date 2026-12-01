package dataservice;

import dataservice.api.DataService;
import dataservice.core.InMemoryDataService;
import dataservice.decorator.DataServiceDecorator;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryDataServiceTest {
    @Test
    void savesReplacesFindsAndDeletes() {
        DataService service = new InMemoryDataService();
        assertEquals(Optional.empty(), service.findDataByKey("k"));
        service.saveData("k", "first");
        assertEquals(Optional.of("first"), service.findDataByKey("k"));
        service.saveData("k", "second");
        assertEquals(Optional.of("second"), service.findDataByKey("k"));
        assertTrue(service.deleteData("k"));
        assertEquals(Optional.empty(), service.findDataByKey("k"));
        assertFalse(service.deleteData("k"));
    }

    @Test
    void rejectsNullKeysAndValues() {
        DataService service = new InMemoryDataService();
        assertThrows(NullPointerException.class, () -> service.findDataByKey(null));
        assertThrows(NullPointerException.class, () -> service.saveData(null, "v"));
        assertThrows(NullPointerException.class, () -> service.saveData("k", null));
        assertThrows(NullPointerException.class, () -> service.deleteData(null));
    }

    @Test
    void baseDecoratorRejectsNullDelegate() {
        assertThrows(NullPointerException.class, () -> new DataServiceDecorator(null) {
            public Optional<String> findDataByKey(String key) {
                return Optional.empty();
            }

            public void saveData(String key, String value) {
            }

            public boolean deleteData(String key) {
                return false;
            }
        });
    }
}
