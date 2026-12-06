package com.angusreader.util;

import com.angusreader.exception.ApiException;
import org.bson.types.ObjectId;

public final class IdUtil {

    private IdUtil() {}

    public static boolean isObjectId(String value) {
        return value != null && ObjectId.isValid(value);
    }

    public static ObjectId toObjectId(String value, String errorMessage) {
        if (!isObjectId(value)) throw ApiException.badRequest(errorMessage);
        return new ObjectId(value);
    }
}
