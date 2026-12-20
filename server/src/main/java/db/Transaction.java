package db;

import java.sql.Connection;

public interface Transaction<T> {
    public T execute() throws Exception;
}
