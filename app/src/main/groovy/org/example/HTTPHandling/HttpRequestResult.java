package org.example.HTTPHandling;

/**
 * Simple value holder for the outcome of an HTTP request.
 */
public record HttpRequestResult(long responseTimeMillis, boolean success, int statusCode) {
}
