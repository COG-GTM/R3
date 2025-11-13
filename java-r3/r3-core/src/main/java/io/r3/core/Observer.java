package io.r3.core;

import java.util.concurrent.atomic.AtomicBoolean;

public abstract class Observer<T> implements Disposable, AutoCloseable {
    final SingleAssignmentDisposable sourceSubscription = new SingleAssignmentDisposable();
    private final AtomicBoolean calledOnCompleted = new AtomicBoolean(false);
    private final AtomicBoolean disposed = new AtomicBoolean(false);
    
    @Override
    public boolean isDisposed() {
        return disposed.get();
    }
    
    boolean isCalledCompleted() {
        return calledOnCompleted.get();
    }
    
    protected boolean autoDisposeOnCompleted() {
        return true;
    }
    
    public final void onNext(T value) {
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
    
    public final void onErrorResume(Exception error) {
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
    
    public final void onCompleted(Result result) {
        if (!calledOnCompleted.compareAndSet(false, true)) {
            return;
        }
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
                close();
            }
        }
    }
    
    public final void onCompleted() {
        onCompleted(Result.success());
    }
    
    protected abstract void onCompletedCore(Result result);
    
    @Override
    public final void dispose() {
        if (!disposed.compareAndSet(false, true)) {
            return;
        }
        
        disposeCore();
        sourceSubscription.dispose();
    }
    
    @Override
    public final void close() {
        dispose();
    }
    
    protected void disposeCore() {
    }
    
    void setSourceSubscription(Disposable disposable) {
        sourceSubscription.setDisposable(disposable);
    }
}
