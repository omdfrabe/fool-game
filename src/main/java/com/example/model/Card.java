package com.example.model;

public class Card {
    private static final String RESET = "\u001B[0m";

    private final Suit suit;
    private final Rank rank;

    public Card(Rank rank, Suit suit) {
        this.rank = rank;
        this.suit = suit;
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(suit, rank);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            Card card = (Card) obj;
            return suit == card.suit && rank == card.rank;
    }

    @Override 
    public String toString() {
        return suit.getColor() + rank.getSymbol() + suit.getSymbol() + RESET; 
    }

    public Suit getSuit() {
        return this.suit;
    }

    public int getRank() {
        return this.rank.getValue();
    }

    public String getRankSymbol() {
        return this.rank.getSymbol();
    }

    public String serialize() {
        return this.rank.name() + ":" + this.suit.name();
    }

    public static Card deserialize(String data) {
        if (data == null || data.isBlank()) {
            throw new IllegalArgumentException("Card data cannot be null or blank");
        }
        String[] dataSplited = data.split(":");
        if (dataSplited.length != 2) {
            throw new IllegalArgumentException("Invalid card format: " + data);
        }
        return new Card(Rank.valueOf(dataSplited[0].trim()), Suit.valueOf(dataSplited[1].trim()));
    }
}
