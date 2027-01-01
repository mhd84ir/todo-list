package todo.service.impl;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import todo.repository.DataAccessException;
import todo.service.StorageUnavailableException;

/**
 * Wraps a service so that a {@link DataAccessException} coming from a repository leaves it as a
 * {@link StorageUnavailableException}. The services stay free of this concern and the console does not need to
 * know the repository package.
 */
public final class StorageFailureTranslator {

    private StorageFailureTranslator() {
    }

    public static <T> T wrap(Class<T> serviceType, T service) {
        InvocationHandler handler = (proxy, method, args) -> {
            try {
                return method.invoke(service, args);
            } catch (InvocationTargetException e) {
                if (e.getCause() instanceof DataAccessException) {
                    throw new StorageUnavailableException();
                }
                throw e.getCause();
            }
        };
        return serviceType.cast(Proxy.newProxyInstance(serviceType.getClassLoader(), new Class<?>[] {serviceType}, handler));
    }
}
