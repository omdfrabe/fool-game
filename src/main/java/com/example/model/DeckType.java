package com.example.model;

public enum DeckType {
    STANDARD(Rank.SIX),
    FULL(Rank.ONE);

    private final Rank minRank;

    DeckType(Rank minRank) {
        this.minRank = minRank;
    }

    public Rank getMinRank() {
        return minRank;
    }
}
