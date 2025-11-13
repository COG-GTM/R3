package io.r3.core;

import java.util.Objects;

public sealed interface Result permits Result.Success, Result.Failure {
    
    static Result success() {
        return Success.INSTANCE;
    }
    
    static Result failure(Exception exception) {
        Objects.requireNonNull(exception, "exception must not be null");
        return new Failure(exception);
    }
    
    boolean isSuccess();
    
    boolean isFailure();
    
    Exception getException();
    
    void tryThrow() throws Exception;
    
    record Success() implements Result {
        static final Success INSTANCE = new Success();
        
        @Override
        public boolean isSuccess() {
            return true;
        }
        
        @Override
        public boolean isFailure() {
            return false;
        }
        
        @Override
        public Exception getException() {
            return null;
        }
        
        @Override
        public void tryThrow() {
        }
        
        @Override
        public String toString() {
            return "Success";
        }
    }
    
    record Failure(Exception exception) implements Result {
        public Failure {
            Objects.requireNonNull(exception, "exception must not be null");
        }
        
        @Override
        public boolean isSuccess() {
            return false;
        }
        
        @Override
        public boolean isFailure() {
            return true;
        }
        
        @Override
        public Exception getException() {
            return exception;
        }
        
        @Override
        public void tryThrow() throws Exception {
            throw exception;
        }
        
        @Override
        public String toString() {
            return "Failure{" + exception.getMessage() + "}";
        }
    }
}
