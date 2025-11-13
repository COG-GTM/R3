package io.r3.core;

public class ObservableTracker {
    public static boolean enableTracking = false;
    
    public static Disposable trackIfEnabled(Disposable subscription) {
        return subscription;
    }
}
