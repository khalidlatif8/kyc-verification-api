package com.khalidlatif.kyc.exception;
public final class ApiExceptions {
    private ApiExceptions() {}
    public static class NotFound extends RuntimeException { public NotFound(String m) { super(m); } }
    public static class Conflict extends RuntimeException { public Conflict(String m) { super(m); } }
    public static class IllegalTransition extends RuntimeException { public IllegalTransition(String m) { super(m); } }
}
