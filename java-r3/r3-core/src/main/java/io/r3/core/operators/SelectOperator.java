package io.r3.core.operators;

import io.r3.core.Disposable;
import io.r3.core.Observable;
import io.r3.core.Observer;
import io.r3.core.Result;
import java.util.function.Function;

public class SelectOperator<T, R> extends Observable<R> {
    private final Observable<T> source;
    private final Function<T, R> selector;
    
    public SelectOperator(Observable<T> source, Function<T, R> selector) {
        this.source = source;
        this.selector = selector;
    }
    
    @Override
    protected Disposable subscribeCore(Observer<R> observer) {
        return source.subscribe(new SelectObserver(observer, selector));
    }
    
    private class SelectObserver extends Observer<T> {
        private final Observer<R> downstream;
        private final Function<T, R> selector;
        
        SelectObserver(Observer<R> downstream, Function<T, R> selector) {
            this.downstream = downstream;
            this.selector = selector;
        }
        
        @Override
        protected void onNextCore(T value) {
            downstream.onNext(selector.apply(value));
        }
        
        @Override
        protected void onErrorResumeCore(Exception error) {
            downstream.onErrorResume(error);
        }
        
        @Override
        protected void onCompletedCore(Result result) {
            downstream.onCompleted(result);
        }
    }
}
