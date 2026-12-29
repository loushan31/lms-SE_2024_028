package lms.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

public class Repository<T> {

    private final LinkedHashMap<String, T> data = new LinkedHashMap<>();
    private final Function<T, String> idOf;

    public Repository(Function<T, String> idOf) {
        this.idOf = idOf;
    }

    public void add(T item) {
        String id = idOf.apply(item);

        if (data.containsKey(id)) {
            throw new IllegalArgumentException(
                    "ID already exists: " + id);
        }

        data.put(id, item);
    }

    public Optional<T> findById(String id) {
        return Optional.ofNullable(data.get(id));
    }

    public boolean exists(String id) {
        return data.containsKey(id);
    }

    public List<T> findAll() {
        return new ArrayList<>(data.values());
    }

    public List<T> search(Predicate<T> condition) {
        return data.values()
                .stream()
                .filter(condition)
                .toList();
    }

    public int size() {
        return data.size();
    }
}

