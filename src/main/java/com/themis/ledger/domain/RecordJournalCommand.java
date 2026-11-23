package com.themis.ledger.domain;

import com.themis.ledger.domain.exception.UnbalancedJournalException;

import java.util.List;
import java.util.Objects;

public record RecordJournalCommand(String idempotencyKey,
                                   String description,
                                   String currency,
                                   List<PostingLeg> legs) {
    public  RecordJournalCommand{
        if(idempotencyKey == null || idempotencyKey.isBlank()){
            throw new IllegalArgumentException("idempotencyKey must not be blank.");
        }
        if(currency == null || currency.length() != 3){
            throw new IllegalArgumentException("currency needs to be a 3-letter ISO-4217 code.");
        }
        Objects.requireNonNull(legs, "legs must not be null.");
        // ask
        legs = List.copyOf(legs);
        if(legs.size() < 2){
            throw new UnbalancedJournalException("A journal entry requires at least 2 posting legs.");
        }

        long totalDebit = 0;
        long totalCredit = 0;
        for(PostingLeg leg : legs){
            if(leg.direction() == Direction.DEBIT){
                totalDebit = Math.addExact(totalDebit, leg.amount());
            }else{
                totalCredit = Math.addExact(totalCredit, leg.amount());
            }
        }

        if(totalDebit != totalCredit){
            throw new UnbalancedJournalException("Journal entry is unbalanced. Found debit : %d, credit : %d".
                                                 formatted(totalDebit, totalCredit));
        }
    }
}
