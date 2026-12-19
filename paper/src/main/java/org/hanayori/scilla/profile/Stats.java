package org.hanayori.scilla.profile;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Mutable integer counter representing a single player statistic.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Stats {

    private int amount;

    /**
     * Increments this stat by {@code 1}.
     */
    public synchronized void increase() {
        this.amount++;
    }

    /**
     * Increments this stat by the given amount.
     *
     * @param amount the amount to add
     */
    public synchronized void increase(int amount) {
        this.amount = this.amount + amount;
    }

    /**
     * Decrements this stat by {@code 1}.
     */
    public synchronized void decrease() {
        this.amount--;
    }

    /**
     * Decrements this stat by the given amount, clamped to a minimum of {@code 0}.
     *
     * @param amount the amount to subtract
     */
    public synchronized void decrease(int amount) {
        this.amount = Math.max(this.amount - amount, 0);
    }
}
