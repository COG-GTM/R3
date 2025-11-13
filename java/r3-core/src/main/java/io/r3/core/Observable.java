package io.r3.core;

public abstract class Observable<T> {
    
    public AutoCloseable subscribe(Observer<T> observer) {
        try {
            AutoCloseable subscription = subscribeCore(observer);
            
            observer.getSourceSubscription().setDisposable(subscription);
            
            return observer;
        } catch (Exception e) {
            try {
                observer.close();
            } catch (Exception closeException) {
                e.addSuppressed(closeException);
            }
            throw new RuntimeException("Subscription failed", e);
        }
    }
    
    protected abstract AutoCloseable subscribeCore(Observer<T> observer);
}
