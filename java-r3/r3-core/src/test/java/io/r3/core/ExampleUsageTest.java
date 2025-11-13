package io.r3.core;

import io.r3.core.operators.SelectOperator;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ExampleUsageTest {
    
    @Test
    public void testBasicSubjectUsage() {
        Subject<Integer> subject = new Subject<>();
        List<Integer> receivedValues = new ArrayList<>();
        List<Exception> receivedErrors = new ArrayList<>();
        List<Result> receivedCompletions = new ArrayList<>();
        
        Observer<Integer> observer = new Observer<Integer>() {
            @Override
            protected void onNextCore(Integer value) {
                receivedValues.add(value);
            }
            
            @Override
            protected void onErrorResumeCore(Exception error) {
                receivedErrors.add(error);
            }
            
            @Override
            protected void onCompletedCore(Result result) {
                receivedCompletions.add(result);
            }
        };
        
        Disposable subscription = subject.subscribe(observer);
        
        subject.onNext(1);
        subject.onNext(2);
        subject.onNext(3);
        subject.onCompleted();
        
        assertEquals(3, receivedValues.size());
        assertEquals(Integer.valueOf(1), receivedValues.get(0));
        assertEquals(Integer.valueOf(2), receivedValues.get(1));
        assertEquals(Integer.valueOf(3), receivedValues.get(2));
        assertEquals(1, receivedCompletions.size());
        assertTrue(receivedCompletions.get(0).isSuccess());
        
        subscription.dispose();
        subject.close();
    }
    
    @Test
    public void testSelectOperator() {
        Subject<Integer> subject = new Subject<>();
        List<String> receivedValues = new ArrayList<>();
        
        Observable<String> mapped = new SelectOperator<>(subject, value -> "Value: " + value);
        
        Observer<String> observer = new Observer<String>() {
            @Override
            protected void onNextCore(String value) {
                receivedValues.add(value);
            }
            
            @Override
            protected void onErrorResumeCore(Exception error) {
            }
            
            @Override
            protected void onCompletedCore(Result result) {
            }
        };
        
        Disposable subscription = mapped.subscribe(observer);
        
        subject.onNext(1);
        subject.onNext(2);
        subject.onNext(3);
        
        assertEquals(3, receivedValues.size());
        assertEquals("Value: 1", receivedValues.get(0));
        assertEquals("Value: 2", receivedValues.get(1));
        assertEquals("Value: 3", receivedValues.get(2));
        
        subscription.dispose();
        subject.close();
    }
    
    @Test
    public void testOnErrorResume() {
        Subject<Integer> subject = new Subject<>();
        List<Integer> receivedValues = new ArrayList<>();
        List<Exception> receivedErrors = new ArrayList<>();
        
        Observer<Integer> observer = new Observer<Integer>() {
            @Override
            protected void onNextCore(Integer value) {
                receivedValues.add(value);
            }
            
            @Override
            protected void onErrorResumeCore(Exception error) {
                receivedErrors.add(error);
            }
            
            @Override
            protected void onCompletedCore(Result result) {
            }
        };
        
        Disposable subscription = subject.subscribe(observer);
        
        subject.onNext(1);
        subject.onErrorResume(new RuntimeException("Test error"));
        subject.onNext(2);
        
        assertEquals(2, receivedValues.size());
        assertEquals(1, receivedErrors.size());
        assertEquals("Test error", receivedErrors.get(0).getMessage());
        
        subscription.dispose();
        subject.close();
    }
    
    @Test
    public void testCompletionWithFailure() {
        Subject<Integer> subject = new Subject<>();
        List<Result> receivedCompletions = new ArrayList<>();
        
        Observer<Integer> observer = new Observer<Integer>() {
            @Override
            protected void onNextCore(Integer value) {
            }
            
            @Override
            protected void onErrorResumeCore(Exception error) {
            }
            
            @Override
            protected void onCompletedCore(Result result) {
                receivedCompletions.add(result);
            }
        };
        
        Disposable subscription = subject.subscribe(observer);
        
        Exception testException = new RuntimeException("Completion error");
        subject.onCompleted(Result.failure(testException));
        
        assertEquals(1, receivedCompletions.size());
        assertTrue(receivedCompletions.get(0).isFailure());
        assertEquals(testException, receivedCompletions.get(0).getException());
        
        subscription.dispose();
        subject.close();
    }
    
    @Test
    public void testMultipleSubscribers() {
        Subject<Integer> subject = new Subject<>();
        List<Integer> receivedValues1 = new ArrayList<>();
        List<Integer> receivedValues2 = new ArrayList<>();
        
        Observer<Integer> observer1 = new Observer<Integer>() {
            @Override
            protected void onNextCore(Integer value) {
                receivedValues1.add(value);
            }
            
            @Override
            protected void onErrorResumeCore(Exception error) {
            }
            
            @Override
            protected void onCompletedCore(Result result) {
            }
        };
        
        Observer<Integer> observer2 = new Observer<Integer>() {
            @Override
            protected void onNextCore(Integer value) {
                receivedValues2.add(value);
            }
            
            @Override
            protected void onErrorResumeCore(Exception error) {
            }
            
            @Override
            protected void onCompletedCore(Result result) {
            }
        };
        
        Disposable subscription1 = subject.subscribe(observer1);
        Disposable subscription2 = subject.subscribe(observer2);
        
        subject.onNext(1);
        subject.onNext(2);
        
        assertEquals(2, receivedValues1.size());
        assertEquals(2, receivedValues2.size());
        assertEquals(receivedValues1, receivedValues2);
        
        subscription1.dispose();
        subscription2.dispose();
        subject.close();
    }
    
    @Test
    public void testDisposalStopsReceivingValues() {
        Subject<Integer> subject = new Subject<>();
        List<Integer> receivedValues = new ArrayList<>();
        
        Observer<Integer> observer = new Observer<Integer>() {
            @Override
            protected void onNextCore(Integer value) {
                receivedValues.add(value);
            }
            
            @Override
            protected void onErrorResumeCore(Exception error) {
            }
            
            @Override
            protected void onCompletedCore(Result result) {
            }
        };
        
        Disposable subscription = subject.subscribe(observer);
        
        subject.onNext(1);
        subscription.dispose();
        subject.onNext(2);
        
        assertEquals(1, receivedValues.size());
        assertEquals(Integer.valueOf(1), receivedValues.get(0));
        
        subject.close();
    }
}
