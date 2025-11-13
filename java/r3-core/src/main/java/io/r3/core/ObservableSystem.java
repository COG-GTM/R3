package io.r3.core;

import java.util.function.Consumer;

public final class ObservableSystem {
    
    private static volatile Consumer<Exception> unhandledExceptionHandler = ObservableSystem::defaultUnhandledExceptionHandler;
    
    private ObservableSystem() {
    }
    
    public static void registerUnhandledExceptionHandler(Consumer<Exception> handler) {
        if (handler == null) {
            throw new IllegalArgumentException("handler must not be null");
        }
        unhandledExceptionHandler = handler;
    }
    
    public static Consumer<Exception> getUnhandledExceptionHandler() {
        return unhandledExceptionHandler;
    }
    
    private static void defaultUnhandledExceptionHandler(Exception exception) {
        System.err.println("R3 UnhandledException: " + exception);
        exception.printStackTrace(System.err);
    }
}
