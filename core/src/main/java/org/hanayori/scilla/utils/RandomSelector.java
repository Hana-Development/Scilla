package org.hanayori.scilla.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class RandomSelector<T> {

    private final List<T> list;
    private final Random random;

    public RandomSelector(Set<T> set) {
        this(set, ThreadLocalRandom.current());
    }

    public RandomSelector(Set<T> set, Random random) {
        this.list = new ArrayList<>(set);
        this.random = random;
    }

    public T getRandomElement() {
        return list.get(random.nextInt(list.size()));
    }
}
