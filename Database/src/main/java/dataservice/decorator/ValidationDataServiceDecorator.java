package dataservice.decorator;

import dataservice.api.DataService;

import java.util.Objects;
import java.util.Optional;

public final class ValidationDataServiceDecorator extends DataServiceDecorator {

    public ValidationDataServiceDecorator(DataService delegate) {
        super(delegate);
    }

    @Override
    public Optional<String> findDataByKey(String key) {
        Objects.requireNonNull(key);

        if (key.isBlank()) {
            throw new IllegalArgumentException("Got empty key");
        }

        return delegate.findDataByKey(key);
    }

    @Override
    public void saveData(String key, String data) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(data);

        if (key.isBlank() || data.isBlank()) {
            throw new IllegalArgumentException("Got empty argument");
        }

        if (data.length() > 1000) {
            throw new IllegalArgumentException("Too long data");
        }

        delegate.saveData(key, data);
    }

    @Override
    public boolean deleteData(String key) {
        Objects.requireNonNull(key);

        if (key.isBlank()) {
            throw new IllegalArgumentException("Got empty key");
        }

        return delegate.deleteData(key);
    }
}
