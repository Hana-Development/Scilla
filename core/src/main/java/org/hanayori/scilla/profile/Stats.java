package org.hanayori.scilla.profile;

import java.util.Objects;

/**
 * Mutable integer counter representing a single player statistic.
 */
public class Stats {

    private int amount;

    /**
     * Creates a stat counter initialized to {@code 0}.
     */
    public Stats() {
        this(0);
    }

    /**
     * Creates a stat counter initialized to the given value.
     *
     * @param amount initial stat value
     */
    public Stats(int amount) {
        this.amount = amount;
    }

    /**
     * @return the current value of this stat
     */
    public int getAmount() {
        return this.amount;
    }

    /**
     * Sets the value of this stat.
     *
     * @param amount the new value
     */
    public void setAmount(int amount) {
        this.amount = amount;
    }

    /**
     * Increments this stat by {@code 1}.
     */
    public void increase() {
        this.amount++;
    }

    /**
     * Increments this stat by the given amount.
     *
     * @param amount the amount to add
     */
    public void increase(int amount) {
        this.amount = this.amount + amount;
    }

    /**
     * Decrements this stat by {@code 1}.
     */
    public void decrease() {
        this.amount--;
    }

    /**
     * Decrements this stat by the given amount, clamped to a minimum of {@code 0}.
     *
     * @param amount the amount to subtract
     */
    public void decrease(int amount) {
        this.amount = Math.max(this.amount - amount, 0);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Stats stats)) {
            return false;
        }
        return this.amount == stats.amount;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.amount);
    }

    @Override
    public String toString() {
        return "Stats{amount=" + this.amount + '}';
    }
}
