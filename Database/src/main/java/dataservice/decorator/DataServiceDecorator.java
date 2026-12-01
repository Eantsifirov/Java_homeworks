package dataservice.decorator;

import dataservice.api.DataService;

import java.util.Objects;

public abstract class DataServiceDecorator implements DataService {
    protected final DataService delegate;

    protected DataServiceDecorator(DataService delegate) {
        Objects.requireNonNull(delegate);
        this.delegate = delegate;
    }
}
