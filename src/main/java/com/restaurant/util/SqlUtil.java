package com.restaurant.util;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

/**
 * Small helpers for JDBC error handling (MySQL-focused).
 */
public final class SqlUtil {

    private SqlUtil() {}

    /**
     * Detects common foreign-key / constraint conflicts when deleting/updating rows.
     */
    public static boolean isForeignKeyViolation(SQLException e) {
        if (e instanceof SQLIntegrityConstraintViolationException) {
            return true;
        }
        // MySQL: ER_ROW_IS_REFERENCED_2 (Cannot delete or update a parent row...)
        if (e.getErrorCode() == 1451) {
            return true;
        }
        return "23000".equals(e.getSQLState());
    }
}
