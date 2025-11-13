package io.r3.core;

import java.util.concurrent.atomic.AtomicReference;

public final class SingleAssignmentDisposable implements Disposable {
    private static final Disposable DISPOSED_SENTINEL = new Disposable() {
        @Override
        public void dispose() {
        }
        
        @Override
        public boolean isDisposed() {
            return true;
        }
    };
    
    private final AtomicReference<Disposable> current = new AtomicReference<>(null);
    
    @Override
    public boolean isDisposed() {
        return current.get() == DISPOSED_SENTINEL;
    }
    
    public Disposable getDisposable() {
        Disposable field = current.get();
        if (field == DISPOSED_SENTINEL) {
            return Disposable.EMPTY;
        }
        return field;
    }
    
    public void setDisposable(Disposable disposable) {
        Disposable field = current.compareAndExchange(null, disposable);
        if (field == null) {
            return;
        }
        
        if (field == DISPOSED_SENTINEL) {
            if (disposable != null) {
                disposable.dispose();
            }
            return;
        }
        
        throw new IllegalStateException("Disposable is already assigned.");
    }
    
    @Override
    public void dispose() {
        Disposable field = current.getAndSet(DISPOSED_SENTINEL);
        if (field != DISPOSED_SENTINEL && field != null) {
            field.dispose();
        }
    }
}
