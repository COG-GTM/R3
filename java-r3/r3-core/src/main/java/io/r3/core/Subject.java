package io.r3.core;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

public class Subject<T> extends Observable<T> implements AutoCloseable {
    private final AtomicReference<ObserverNode<T>> root = new AtomicReference<>();
    private final AtomicLong version = new AtomicLong(1);
    private volatile boolean completed = false;
    private volatile boolean disposed = false;
    private volatile Result completedResult = null;
    
    public boolean isDisposed() {
        return disposed;
    }
    
    boolean isCompletedOrDisposed() {
        return completed || disposed;
    }
    
    public void onNext(T value) {
        if (completed) {
            return;
        }
        
        long currentVersion = version.get();
        ObserverNode<T> node = root.get();
        while (node != null) {
            if (node.version > currentVersion) {
                break;
            }
            node.observer.onNext(value);
            node = node.next;
        }
    }
    
    public void onErrorResume(Exception error) {
        if (completed) {
            return;
        }
        
        long currentVersion = version.get();
        ObserverNode<T> node = root.get();
        while (node != null) {
            if (node.version > currentVersion) {
                break;
            }
            node.observer.onErrorResume(error);
            node = node.next;
        }
    }
    
    public void onCompleted(Result result) {
        if (completed) {
            return;
        }
        
        synchronized (this) {
            if (completed) {
                return;
            }
            completed = true;
            completedResult = result;
        }
        
        long currentVersion = version.get();
        ObserverNode<T> node = root.get();
        while (node != null) {
            if (node.version > currentVersion) {
                break;
            }
            node.observer.onCompleted(result);
            node = node.next;
        }
    }
    
    public void onCompleted() {
        onCompleted(Result.success());
    }
    
    @Override
    protected Disposable subscribeCore(Observer<T> observer) {
        if (completedResult != null) {
            observer.onCompleted(completedResult);
            return Disposable.EMPTY;
        }
        
        ObserverNode<T> subscription = new ObserverNode<>(this, observer, version.get());
        
        if (completedResult != null) {
            observer.onCompleted(completedResult);
            subscription.dispose();
            return Disposable.EMPTY;
        }
        
        return subscription;
    }
    
    @Override
    public void close() {
        close(true);
    }
    
    public void close(boolean callOnCompleted) {
        if (disposed) {
            return;
        }
        
        synchronized (this) {
            if (disposed) {
                return;
            }
            disposed = true;
            
            if (!completed && callOnCompleted) {
                completed = true;
                completedResult = Result.success();
                
                long currentVersion = version.get();
                ObserverNode<T> node = root.get();
                root.set(null);
                
                while (node != null) {
                    if (node.version > currentVersion) {
                        break;
                    }
                    node.observer.onCompleted();
                    node = node.next;
                }
            } else {
                root.set(null);
            }
        }
    }
    
    private static class ObserverNode<T> implements Disposable {
        final Observer<T> observer;
        long version;
        ObserverNode<T> next;
        ObserverNode<T> previous;
        
        private Subject<T> parent;
        
        ObserverNode(Subject<T> parent, Observer<T> observer, long version) {
            this.parent = parent;
            this.observer = observer;
            this.version = version;
            
            synchronized (parent) {
                if (parent.root.get() == null) {
                    parent.root.set(this);
                } else {
                    ObserverNode<T> rootNode = parent.root.get();
                    ObserverNode<T> lastNode = rootNode.previous != null ? rootNode.previous : rootNode;
                    
                    lastNode.next = this;
                    this.previous = lastNode;
                    rootNode.previous = this;
                }
            }
        }
        
        @Override
        public void dispose() {
            Subject<T> p = parent;
            if (p == null) {
                return;
            }
            
            synchronized (p) {
                if (p.isCompletedOrDisposed()) {
                    parent = null;
                    return;
                }
                
                if (this == p.root.get()) {
                    if (this.previous == null || this.next == null) {
                        p.root.set(null);
                    } else {
                        ObserverNode<T> rootNode = this.next;
                        
                        if (rootNode.next == null) {
                            rootNode.previous = null;
                        } else {
                            rootNode.previous = this.previous;
                        }
                        
                        p.root.set(rootNode);
                    }
                } else {
                    if (this.previous != null) {
                        this.previous.next = this.next;
                    }
                    if (this.next != null) {
                        this.next.previous = this.previous;
                    } else {
                        ObserverNode<T> rootNode = p.root.get();
                        if (rootNode != null) {
                            rootNode.previous = this.previous;
                        }
                    }
                }
                
                parent = null;
            }
        }
        
        @Override
        public boolean isDisposed() {
            return parent == null;
        }
    }
}
