package dataservice.core;

import dataservice.api.DataService;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class InMemoryDataService implements DataService {
    private final Map<String, String> map = new HashMap<>();

    @Override
    public Optional<String> findDataByKey(String key) {
        Objects.requireNonNull(key);
        return Optional.ofNullable(map.get(key));
    }

    @Override
    public void saveData(String key, String data) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(data);
        map.put(key, data);
    }

    @Override
    public boolean deleteData(String key) {
        Objects.requireNonNull(key);
        return map.remove(key) != null;
    }
}