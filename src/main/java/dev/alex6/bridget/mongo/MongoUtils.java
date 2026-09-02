package dev.alex6.bridget.mongo;

import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.mongodb.core.query.UpdateDefinition;

public class MongoUtils {
    @Contract("_, _ -> new")
    public static @NonNull Query eq(String key, Object value) {
        return Query.query(Criteria.where(key).is(value));
    }

    public static @NonNull UpdateDefinition set(String  key, Object value) {
        return Update.update(key, value);
    }
}
