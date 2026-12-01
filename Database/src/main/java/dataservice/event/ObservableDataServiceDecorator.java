package dataservice.event;

import dataservice.api.DataService;
import dataservice.decorator.DataServiceDecorator;

import java.net.http.WebSocket;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class ObservableDataServiceDecorator extends DataServiceDecorator {
    private final List<DataServiceListener> listenerList = new ArrayList<>();

    private void notifyListeners(DataEvent thisEvent) {
        List<DataServiceListener> copy = List.copyOf(listenerList);
        for (DataServiceListener listener : copy) {
            listener.onDataChanged(thisEvent);
        }
    }

    public ObservableDataServiceDecorator(DataService delegate) {
        super(delegate);
    }

    @Override
    public Optional<String> findDataByKey(String key) {
        return delegate.findDataByKey(key);
    }

    @Override
    public void saveData(String key, String data) {
        delegate.saveData(key, data);

        DataEvent thisEvent = new DataEvent(DataOperation.SAVED, key, Optional.of(data));

        notifyListeners(thisEvent);
    }

    @Override
    public boolean deleteData(String key) {
        boolean res = delegate.deleteData(key);
        DataEvent thisEvent = new DataEvent(DataOperation.DELETED, key, Optional.empty());

        if (res) {
            notifyListeners(thisEvent);
        }

        return res;
    }

    public boolean addListener(DataServiceListener listener) {
        Objects.requireNonNull(listener);

        if (listenerList.contains(listener)) {
            return false;
        }

        return listenerList.add(listener);
    }

    public boolean removeListener(DataServiceListener listener) {
        Objects.requireNonNull(listener);
        return listenerList.remove(listener);
    }
}
