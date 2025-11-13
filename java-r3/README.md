# R3 Java Implementation

This is a Java implementation of the core reactive abstractions from the R3 library (originally written in C#).

## Overview

R3 is a Reactive Extensions library that differs from standard Rx by using `OnErrorResume` instead of `OnError` (which doesn't stop the pipeline) and consolidating completion into `OnCompleted(Result result)`.

## Core Components

### Result Type

Represents completion state (success or failure):

```java
Result success = Result.success();
Result failure = Result.failure(new Exception("Error"));
```

### Observer Abstract Class

The `Observer<T>` abstract class implements the core reactive pattern with three methods:

- `onNext(T value)` - Receives the next value in the sequence
- `onErrorResume(Exception error)` - Handles errors without terminating the sequence
- `onCompleted(Result result)` - Handles completion (success or failure)

Key design points:
- `onErrorResume` does NOT terminate the subscription (unlike RxJava's `onError`)
- `onCompleted` takes a `Result` parameter instead of having separate `onError`/`onComplete` methods
- Thread-safety is ensured using `AtomicBoolean` and `AtomicReference`

### Observable Abstract Class

The `Observable<T>` abstract class provides the `subscribe(Observer<T>)` method for subscribing observers to the stream.

### Subject

A basic hot observable that acts as both source and sink. Supports multiple subscribers using a linked list structure.

```java
Subject<Integer> subject = new Subject<>();

Observer<Integer> observer = new Observer<Integer>() {
    @Override
    protected void onNextCore(Integer value) {
        System.out.println("Received: " + value);
    }
    
    @Override
    protected void onErrorResumeCore(Exception error) {
        System.err.println("Error: " + error.getMessage());
    }
    
    @Override
    protected void onCompletedCore(Result result) {
        System.out.println("Completed: " + result);
    }
};

Disposable subscription = subject.subscribe(observer);

subject.onNext(1);
subject.onNext(2);
subject.onCompleted();

subscription.dispose();
subject.close();
```

### SelectOperator (Map)

Transforms values in the stream using a function:

```java
Subject<Integer> subject = new Subject<>();
Observable<String> mapped = new SelectOperator<>(subject, value -> "Value: " + value);

Observer<String> observer = ...;
Disposable subscription = mapped.subscribe(observer);

subject.onNext(1); // Observer receives "Value: 1"
```

## Building

```bash
mvn clean install
```

## Running Tests

```bash
mvn test
```

## Key Design Principles

1. **Non-terminating errors**: `onErrorResume` allows the stream to continue after errors, unlike RxJava's `onError` which terminates
2. **Unified completion**: `onCompleted(Result)` consolidates success/failure into one method
3. **Subscription tracking**: The abstract class design ensures all subscriptions are tracked and can be monitored for leaks
4. **Thread-safety**: All core components use atomic operations for thread-safe state management

## License

This implementation follows the same license as the original R3 library.
