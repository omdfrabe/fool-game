package com.example.network;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;

import com.example.model.Card;
import com.example.model.Suit;

public class Protocol {

    public record GameState(
        List<Card>hand,
        Map<Card, Card>table,
        Card trumpCard,
        Suit trumpSuit,
        int deckSize,
        List<Integer> opponentsCardCount,
        String phase
    ) {}

    public static String serializeCards(List<Card>cards) {
        if (cards == null || cards.isEmpty()) {
            return "";
        }
        List<String> serialized = new ArrayList<>();
        for (Card card : cards) {
                serialized.add(card.serialize());
            }
        return String.join(",", serialized);
    }

    public static List<Card> deserializeCards(String data) {
        List<Card>cards = new ArrayList<>();
        if (data == null || data.isBlank()) {
            return cards; 
        }
        String[] dataSplited = data.split(",");
        for (String cardStr : dataSplited) {
            cards.add(Card.deserialize(cardStr));
        }
        return cards;
    }

    public static String serializeTable(Map<Card, Card>tableCards) {
        if (tableCards == null || tableCards.isEmpty()) {
            return "";
        }
        List<String>pairs = new ArrayList<>();
        for (Map.Entry<Card, Card>entry: tableCards.entrySet()) {
            String attack = entry.getKey().serialize();
            String defense = entry.getValue() != null ? entry.getValue().serialize() : "null";
            pairs.add(attack + "->" + defense);
        }
        return String.join(",", pairs);
    }

    public static Map<Card, Card> deserializeTable(String data) {
        Map<Card, Card> tableCards = new LinkedHashMap<>();
        if (data == null || data.isBlank()) {
            return tableCards;
        }
        String[]pairs = data.split(",");
        for (String pair : pairs) {
            String[] parts = pair.split("->");
            Card attack = Card.deserialize(parts[0]);
            Card defense = parts[1].equals("null") ? null  : Card.deserialize(parts[1]);
            tableCards.put(attack, defense); 
        }   
        return tableCards;
    }

    public String serializeState(GameState state) {
        String trumpStr = state.trumpCard() != null ? state.trumpCard().serialize() : null;

        List<String> counts = new ArrayList<>();
        for (Integer count : state.opponentsCardCount) {
            counts.add(String.valueOf(count));
        }
        
        return String.join(
            "|", 
            "STATE", 
            serializeCards(state.hand), 
            serializeTable(state.table), 
            trumpStr, 
            state.trumpSuit.name(), 
            String.valueOf(state.deckSize()), 
            String.join(",", counts), 
            state.phase());
        }

    public GameState deserializeState(String data) {
        String[]state = data.split("\\|", -1);

        List<Card>hand = deserializeCards(state[1]);
        Map<Card,Card>table = deserializeTable(state[2]);
        Card trumpCard = state[3].equals("null") ? null : Card.deserialize(state[3]);
        Suit trumpSuit = Suit.valueOf(state[4]);
        int deckSize = Integer.parseInt(state[5]);
        List<Integer>opponentsCardCount = new ArrayList<>();
        if (!state[6].isBlank()) {
            for (String count : state[6].split(",")) {
                opponentsCardCount.add(Integer.parseInt(count));
            }
        }
        String phase = state[7];

        return new GameState(hand, table, trumpCard, trumpSuit, deckSize, opponentsCardCount, phase);
    }
}
