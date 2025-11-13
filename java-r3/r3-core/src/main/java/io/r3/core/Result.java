package io.r3.core;

public final class Result {
    private static final Result SUCCESS = new Result(true, null);
    
    private final boolean isSuccess;
    private final Exception exception;
    
    private Result(boolean isSuccess, Exception exception) {
        this.isSuccess = isSuccess;
        this.exception = exception;
    }
    
    public static Result success() {
        return SUCCESS;
    }
    
    public static Result failure(Exception exception) {
        if (exception == null) {
            throw new IllegalArgumentException("exception cannot be null");
        }
        return new Result(false, exception);
    }
    
    public boolean isSuccess() {
        return isSuccess;
    }
    
    public boolean isFailure() {
        return !isSuccess;
    }
    
    public Exception getException() {
        return exception;
    }
    
    public void tryThrow() throws Exception {
        if (isFailure()) {
            throw exception;
        }
    }
    
    @Override
    public String toString() {
        if (isSuccess) {
            return "Success";
        } else {
            return "Failure{" + exception.getMessage() + "}";
        }
    }
}
