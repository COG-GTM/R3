# R3 Reactive Extensions for Java

This is a Java port of the core abstractions from R3 (Reactive Extensions for .NET), a modern reimplementation of reactive programming patterns.

## Phase 1: Core Abstractions

This initial phase implements the foundational reactive abstractions that form the basis of the R3 library.

### Components

#### 1. Result Type

A sealed interface representing completion state as either Success or Failure(Exception). This consolidates the traditional `onError | onCompleted` contract into a single method.

```java
public sealed interface Result permits Result.Success, Result.Failure {
    static Result success();
    static Result failure(Exception exception);
    boolean isSuccess();
    boolean isFailure();
    Exception getException();
    void tryThrow() throws Exception;
}
```

**Key Features:**
- Immutable success/failure state representation
- Type-safe error handling
- Null-safe exception handling

#### 2. Observable<T> Base Class

Abstract base class for all observable sequences. Provides subscription management and automatic cleanup.

```java
public abstract class Observable<T> {
    public AutoCloseable subscribe(Observer<T> observer);
    protected abstract AutoCloseable subscribeCore(Observer<T> observer);
}
```

**Key Features:**
- Subscription tracking with automatic cleanup
- Chain linking - returns the observer to enable subscription chains
- Automatic observer disposal on subscription failure

#### 3. Observer<T> Base Class

Abstract base class for all observers. Implements `AutoCloseable` and provides thread-safe state management.

```java
public abstract class Observer<T> implements AutoCloseable {
    public void onNext(T value);
    public void onErrorResume(Exception error);
    public void onCompleted(Result result);
    public void close();
    protected abstract void onNextCore(T value);
    protected abstract void onErrorResumeCore(Exception error);
    protected abstract void onCompletedCore(Result result);
}
```

**Key Features:**
- **Non-terminating error handling**: `onErrorResume` allows sequences to continue after errors (unlike traditional Rx where `onError` terminates)
- Thread-safe state management using `AtomicInteger`
- Configurable auto-disposal via `autoDisposeOnCompleted()`
- Automatic disposal chain through `SingleAssignmentDisposableCore`

#### 4. ISubject<T> Interface

Interface combining both Observable and Observer capabilities. All subjects call `onCompleted()` upon disposal by default.

```java
public interface ISubject<T> extends AutoCloseable {
    AutoCloseable subscribe(Observer<T> observer);
    void onNext(T value);
    void onErrorResume(Exception error);
    void onCompleted(Result result);
    default void onCompleted();
    default void onCompleted(Exception exception);
}
```

**Key Features:**
- Combines producer (Observable) and consumer (Observer) roles
- Convenience methods for completion with success or failure
- Implements `AutoCloseable` for resource management

### Supporting Classes

#### SingleAssignmentDisposableCore

Thread-safe helper class for managing single-assignment disposables with atomic operations.

**Key Features:**
- Atomic compare-and-swap operations for thread safety
- Sentinel-based disposal tracking
- Automatic disposal of assigned resources on close

#### ObservableSystem

Static configuration class for global exception handling.

**Key Features:**
- Configurable unhandled exception handler
- Default exception handler with stack trace printing
- Thread-safe handler registration

## Architecture Notes

### Key Differences from Traditional Rx

1. **Non-Terminating Errors**: R3 uses `onErrorResume` which does NOT stop the stream, unlike RxJava's `onError`. This is a fundamental architectural difference.

2. **Observer as Subscription**: `Observer<T>` implements `AutoCloseable` and serves as both consumer and subscription, creating an automatic disposal chain.

3. **Result Type**: Consolidates completion state into a single `Result` type instead of separate success/error callbacks.

4. **Disposal Pattern**: Implements a unique disposal pattern where `close()` can optionally call `onCompleted()` by default.

### Thread Safety

- **Observer state management**: Uses `AtomicInteger` for thread-safe state transitions between not-disposed, disposed, and completed states
- **SingleAssignmentDisposableCore**: Uses `AtomicReference` with compare-and-swap operations for thread-safe assignment
- **ObservableSystem**: Uses `volatile` fields for thread-safe handler registration

### Resource Management

All classes properly implement `AutoCloseable` and follow Java conventions for resource management:
- Try-with-resources support
- Automatic cleanup on disposal
- Exception suppression for cleanup failures

## Building

This project uses Maven for build management:

```bash
# Build the project
mvn clean compile

# Run tests (when available)
mvn test

# Package
mvn package
```

## Requirements

- Java 17 or higher (uses sealed interfaces and records)
- Maven 3.6.0 or higher

## Project Structure

```
java/
├── pom.xml                 # Parent POM
└── r3-core/
    ├── pom.xml             # Core module POM
    └── src/main/java/io/r3/core/
        ├── Observable.java
        ├── Observer.java
        ├── ISubject.java
        ├── Result.java
        ├── SingleAssignmentDisposableCore.java
        └── ObservableSystem.java
```

## License

MIT License - See the main repository LICENSE file for details.

## Reference Implementation

This Java port is based on the C# implementation in the R3 library:
- Observable<T>: `src/R3/Observable.cs`
- ISubject<T>: `src/R3/ISubject.cs`
- Result: `src/R3/Result.cs`

## Future Phases

This Phase 1 implementation provides the core abstractions. Future phases will include:
- Concrete subject implementations (Subject, BehaviorSubject, ReplaySubject)
- Reactive properties
- Operators (Select, Where, Merge, etc.)
- Factory methods (Interval, Timer, FromEvent, etc.)
- Platform-specific integrations
