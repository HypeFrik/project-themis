package com.themis.ledger.domain;

import java.util.Objects;
import java.util.UUID;

public record PostingLeg(UUID accountID, Direction direction, long amount) {
    public  PostingLeg{

        Objects.requireNonNull(accountID, "accountID must not be null.");
        Objects.requireNonNull(direction, "direction must not be null.");
        if(amount <= 0)
            throw new IllegalArgumentException("Posting amount must be strictly positive. Found : " + amount);

    }
}
