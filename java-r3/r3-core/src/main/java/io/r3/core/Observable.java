package io.r3.core;

public abstract class Observable<T> {
    
    public final Disposable subscribe(Observer<T> observer) {
        try {
            Disposable subscription = subscribeCore(observer);
            
            subscription = ObservableTracker.trackIfEnabled(subscription);
            
            observer.setSourceSubscription(subscription);
            return observer;
        } catch (Exception ex) {
            observer.close();
            throw ex;
        }
    }
    
    protected abstract Disposable subscribeCore(Observer<T> observer);
}
