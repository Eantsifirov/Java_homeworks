package dataservice.event;

import java.util.Objects;
import java.util.Optional;

public record DataEvent(DataOperation operation, String key, Optional<String> value) {
    public DataEvent {
        Objects.requireNonNull(operation);
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);

        if (operation == DataOperation.DELETED && value.isPresent()) {
            throw new IllegalArgumentException("Deleted value must be empty");
        }

        if (operation == DataOperation.SAVED && value.isEmpty()) {
            throw new IllegalArgumentException("Present argument can't be empty");
        }
    }
}
