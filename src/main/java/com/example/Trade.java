package com.example;

import com.fasterxml.jackson.annotation.JsonProperty;

// Jackson POJO. @JsonProperty makes the field discoverable through the
// public-fields binding strategy without needing a setter; if you prefer
// the bean-style setter pattern that's fine too.
public class Trade {

    @JsonProperty
    public String symbol;

    @JsonProperty
    public int qty;

    @Override
    public String toString() {
        return "Trade[symbol=" + symbol + ", qty=" + qty + "]";
    }
}
