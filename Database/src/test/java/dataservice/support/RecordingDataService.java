package dataservice.support;

import dataservice.api.DataService;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class RecordingDataService implements DataService {
    public final Map<String, String> data = new HashMap<>();
    public int findCalls;
    public int saveCalls;
    public int deleteCalls;
    public RuntimeException findFailure;
    public RuntimeException saveFailure;
    public RuntimeException deleteFailure;

    @Override
    public Optional<String> findDataByKey(String key) {
        findCalls++;
        if (findFailure != null) throw findFailure;
        return Optional.ofNullable(data.get(key));
    }

    @Override
    public void saveData(String key, String value) {
        saveCalls++;
        if (saveFailure != null) throw saveFailure;
        data.put(key, value);
    }

    @Override
    public boolean deleteData(String key) {
        deleteCalls++;
        if (deleteFailure != null) throw deleteFailure;
        return data.remove(key) != null;
    }
}
