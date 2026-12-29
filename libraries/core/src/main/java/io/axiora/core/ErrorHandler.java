/*
 * Axiora | ErrorHandler.java
 * Receives failures with their component and operation.
 */

package io.axiora.core;

@FunctionalInterface
public interface ErrorHandler
{
    record Failure(Class<?> component, String operation, Throwable cause, String location)
    {
        public Failure(Class<?> component, String operation, Throwable cause)
        {
            this(component, operation, cause, "");
        }

        public Failure
        {
            if (location == null || location.isBlank())
            {
                Component metadata = component.getAnnotation(Component.class);
                String path = metadata == null ? "" : metadata.templateUrl();
                location = path.isEmpty() || path.startsWith("/") ? path
                        : "/" + component.getPackageName().replace('.', '/') + "/" + path;
            }
        }

        public String template()
        {
            Component metadata = component.getAnnotation(Component.class);
            return metadata == null ? "" : metadata.templateUrl();
        }
    }

    void handle(Failure failure);

    static void log(Failure failure)
    {
        System.err.println(failure.component().getName() + " [" + failure.location() + "] " + failure.operation());
        failure.cause().printStackTrace();
    }
}
