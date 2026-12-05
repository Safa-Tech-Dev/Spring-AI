package com.dolphoai.yttranscriber.util;

public final class Errors {

    private Errors() {
    }

    /** Returns "ExceptionType: message" for the deepest cause, so errors are readable in the UI. */
    public static String rootMessage(Throwable error) {
        Throwable root = error;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        String message = root.getMessage();
        return root.getClass().getSimpleName() + (message == null || message.isBlank() ? "" : ": " + message);
    }
}
