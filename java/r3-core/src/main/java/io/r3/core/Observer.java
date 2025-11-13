package io.r3.core;

import java.util.concurrent.atomic.AtomicInteger;

public abstract class Observer<T> implements AutoCloseable {
    
    private final SingleAssignmentDisposableCore sourceSubscription = new SingleAssignmentDisposableCore();
    
    private final AtomicInteger calledOnCompleted = new AtomicInteger(0);
    private final AtomicInteger disposed = new AtomicInteger(0);
    
    public boolean isDisposed() {
        return disposed.get() != 0;
    }
    
    private boolean isCalledCompleted() {
        return calledOnCompleted.get() != 0;
    }
    
    protected boolean autoDisposeOnCompleted() {
        return true;
    }
    
    SingleAssignmentDisposableCore getSourceSubscription() {
        return sourceSubscription;
    }
    
    public void onNext(T value) {
        if (isDisposed() || isCalledCompleted()) {
            return;
        }
        
        try {
            onNextCore(value);
        } catch (Exception ex) {
            onErrorResume(ex);
        }
    }
    
    protected abstract void onNextCore(T value);
    
    public void onErrorResume(Exception error) {
        if (isDisposed() || isCalledCompleted()) {
            return;
        }
        
        try {
            onErrorResumeCore(error);
        } catch (Exception ex) {
            ObservableSystem.getUnhandledExceptionHandler().accept(ex);
        }
    }
    
    protected abstract void onErrorResumeCore(Exception error);
    
    public void onCompleted(Result result) {
        if (calledOnCompleted.compareAndSet(0, 1)) {
            if (isDisposed()) {
                return;
            }
            
            boolean disposeOnFinally = autoDisposeOnCompleted();
            try {
                onCompletedCore(result);
            } catch (Exception ex) {
                disposeOnFinally = true;
                ObservableSystem.getUnhandledExceptionHandler().accept(ex);
            } finally {
                if (disposeOnFinally) {
                    try {
                        close();
                    } catch (Exception ex) {
                        ObservableSystem.getUnhandledExceptionHandler().accept(ex);
                    }
                }
            }
        }
    }
    
    protected abstract void onCompletedCore(Result result);
    
    @Override
    public void close() {
        if (disposed.compareAndSet(0, 1)) {
            try {
                disposeCore();
            } catch (Exception ex) {
                ObservableSystem.getUnhandledExceptionHandler().accept(ex);
            }
            
            sourceSubscription.close();
        }
    }
    
    public void close(boolean callOnCompleted) {
        if (callOnCompleted) {
            onCompleted(Result.success());
        } else {
            close();
        }
    }
    
    protected void disposeCore() {
    }
}
