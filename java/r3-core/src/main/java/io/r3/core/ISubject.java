package io.r3.core;

public interface ISubject<T> extends AutoCloseable {
    
    AutoCloseable subscribe(Observer<T> observer);
    
    void onNext(T value);
    
    void onErrorResume(Exception error);
    
    void onCompleted(Result result);
    
    default void onCompleted() {
        onCompleted(Result.success());
    }
    
    default void onCompleted(Exception exception) {
        onCompleted(Result.failure(exception));
    }
}
