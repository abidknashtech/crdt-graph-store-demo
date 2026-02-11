package com.nashtech.crdt;

import java.util.*;
import java.util.stream.Collectors;

// ---------------- OR-Set CRDT ----------------
public class ORSet<T> {

        private final Map<T, Set<UUID>> adds = new HashMap<>();
        private final Map<T, Set<UUID>> removes = new HashMap<>();

        public void add(T element) {
            UUID tag = UUID.randomUUID();
            adds.computeIfAbsent(element, k -> new HashSet<>()).add(tag);
        }

        public void remove(T element) {
            Set<UUID> existing = adds.getOrDefault(element, Set.of());
            removes.computeIfAbsent(element, k -> new HashSet<>()).addAll(existing);
        }

        public Set<T> elements() {
            return adds.entrySet().stream()
                    .filter(e -> {
                        Set<UUID> removedTags =
                                removes.getOrDefault(e.getKey(), Set.of());
                        return !removedTags.containsAll(e.getValue());
                    })
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toSet());
        }

        public void merge(ORSet<T> other) {
            other.adds.forEach((k, v) ->
                    adds.merge(k, v, (s1, s2) -> { s1.addAll(s2); return s1; })
            );
            other.removes.forEach((k, v) ->
                    removes.merge(k, v, (s1, s2) -> { s1.addAll(s2); return s1; })
            );
        }
    }