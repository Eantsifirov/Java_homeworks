package dataservice.cache;

public final class CachePolicies {
    private CachePolicies() {}

    public static CachePolicy allResults() {
        return (a, b) -> true;
    }

    public static CachePolicy presentResultsOnly() {
        return (a, b) -> b.isPresent();
    }
}
