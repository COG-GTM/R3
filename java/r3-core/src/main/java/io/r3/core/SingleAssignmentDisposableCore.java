package io.r3.core;

import java.util.concurrent.atomic.AtomicReference;

public final class SingleAssignmentDisposableCore {
    
    private static final AutoCloseable DISPOSED_SENTINEL = () -> {};
    
    private final AtomicReference<AutoCloseable> current = new AtomicReference<>(null);
    
    public boolean isDisposed() {
        return current.get() == DISPOSED_SENTINEL;
    }
    
    public AutoCloseable getDisposable() {
        AutoCloseable field = current.get();
        if (field == DISPOSED_SENTINEL) {
            return () -> {};
        }
        return field;
    }
    
    public void setDisposable(AutoCloseable value) {
        AutoCloseable field = current.compareAndExchange(null, value);
        if (field == null) {
            return;
        }
        
        if (field == DISPOSED_SENTINEL) {
            if (value != null) {
                try {
                    value.close();
                } catch (Exception e) {
                    ObservableSystem.getUnhandledExceptionHandler().accept(e);
                }
            }
            return;
        }
        
        throw new IllegalStateException("Disposable is already assigned.");
    }
    
    public void close() {
        AutoCloseable field = current.getAndSet(DISPOSED_SENTINEL);
        if (field != DISPOSED_SENTINEL && field != null) {
            try {
                field.close();
            } catch (Exception e) {
                ObservableSystem.getUnhandledExceptionHandler().accept(e);
            }
        }
    }
}
