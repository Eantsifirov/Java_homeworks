package dataservice.decorator;

import dataservice.api.DataService;
import dataservice.sink.MetricSink;

import java.util.Objects;
import java.util.function.LongSupplier;
import java.util.Optional;

public final class MetricsDataServiceDecorator extends DataServiceDecorator {
    private final LongSupplier nanoTime;
    private final MetricSink metricSink;

    public MetricsDataServiceDecorator(DataService delegate, LongSupplier nanoTime, MetricSink metricSink) {
        super(delegate);

        Objects.requireNonNull(nanoTime);
        Objects.requireNonNull(metricSink);

        this.nanoTime = nanoTime;
        this.metricSink = metricSink;
    }

    @Override
    public Optional<String> findDataByKey(String key) {
        long start = nanoTime.getAsLong();

        try {
            return delegate.findDataByKey(key);
        } finally {
            long finish = nanoTime.getAsLong();
            metricSink.record("find", finish - start);
        }
    }

    @Override
    public void saveData(String key, String data) {
        long start = nanoTime.getAsLong();

        try {
            delegate.saveData(key, data);
        } finally {
            long finish = nanoTime.getAsLong();
            metricSink.record("save", finish - start);
        }
    }

    @Override
    public boolean deleteData(String key) {
        long start = nanoTime.getAsLong();

        try {
            return delegate.deleteData(key);
        } finally {
            long finish = nanoTime.getAsLong();
            metricSink.record("delete", finish - start);
        }
    }
}
