package com.example.model;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

public class Deck {

    private List<Card>deck = new ArrayList<>(); 

    public void generateDeck(DeckType type) {
        int minRank = type.getMinRank().getValue();
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                if (rank.getValue() >= minRank) {
                  deck.add(new Card(rank, suit));  
                }
                else {
                    return;
                }
            }
        }
    }

    public void shuffleDeck() {
        Collections.shuffle(deck);
    }

    public Card dealCard() {
        if (getSize() == 0) {
            return null;
        }
        return deck.remove(0);
    }

    public Card drawTrump() {
        Card trumpCard = deck.remove(0);
        deck.add(trumpCard);
        return trumpCard;
    }

    public int getSize() {
        return  deck.size();
    }
}
