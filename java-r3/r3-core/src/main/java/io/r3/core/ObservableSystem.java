package io.r3.core;

import java.util.function.Consumer;

public class ObservableSystem {
    private static Consumer<Exception> unhandledExceptionHandler = new Consumer<Exception>() {
        @Override
        public void accept(Exception exception) {
            System.err.println("R3 UnhandledException: " + exception);
            exception.printStackTrace();
        }
    };
    
    public static Consumer<Exception> getUnhandledExceptionHandler() {
        return unhandledExceptionHandler;
    }
    
    public static void setUnhandledExceptionHandler(Consumer<Exception> handler) {
        if (handler == null) {
            throw new IllegalArgumentException("handler cannot be null");
        }
        unhandledExceptionHandler = handler;
    }
}
