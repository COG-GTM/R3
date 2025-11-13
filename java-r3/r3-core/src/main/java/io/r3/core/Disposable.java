package io.r3.core;

public interface Disposable {
    void dispose();
    boolean isDisposed();
    
    Disposable EMPTY = new Disposable() {
        @Override
        public void dispose() {
        }
        
        @Override
        public boolean isDisposed() {
            return true;
        }
    };
}
