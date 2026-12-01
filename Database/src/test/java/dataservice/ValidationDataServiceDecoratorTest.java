package dataservice;

import dataservice.api.DataService;
import dataservice.decorator.ValidationDataServiceDecorator;
import dataservice.support.RecordingDataService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ValidationDataServiceDecoratorTest {
    private final RecordingDataService delegate = new RecordingDataService();
    private final DataService service = new ValidationDataServiceDecorator(delegate);

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void invalidKeyNeverReachesDelegate(String key) {
        Class<? extends RuntimeException> expected = key == null ? NullPointerException.class : IllegalArgumentException.class;
        assertThrows(expected, () -> service.findDataByKey(key));
        assertThrows(expected, () -> service.saveData(key, "value"));
        assertThrows(expected, () -> service.deleteData(key));
        assertEquals(0, delegate.findCalls);
        assertEquals(0, delegate.saveCalls);
        assertEquals(0, delegate.deleteCalls);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void invalidValueNeverReachesDelegate(String value) {
        Class<? extends RuntimeException> expected = value == null ? NullPointerException.class : IllegalArgumentException.class;
        assertThrows(expected, () -> service.saveData("key", value));
        assertEquals(0, delegate.saveCalls);
    }

    @Test
    void accepts1000CharactersButRejects1001() {
        String valid = "a".repeat(1000);
        service.saveData("key", valid);
        assertEquals(valid, delegate.data.get("key"));
        assertEquals(1, delegate.saveCalls);
        assertThrows(IllegalArgumentException.class, () -> service.saveData("key", "a".repeat(1001)));
        assertEquals(1, delegate.saveCalls);
        assertEquals(valid, delegate.data.get("key"));
    }
}
