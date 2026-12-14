package com.example.game;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

import com.example.model.*;
import com.example.network.Protocol;

public class Game {
    private final Random random = new Random();
    private final Consumer<String>broadcaster;

    private List<Player>players;
    private Table table;
    private Deck deck;
    private Card trumpCard;
    private int attackerIndex, defenderIndex;
    private Player fool;   

    public Game(List<Player>players, Consumer<String>broadcaster) {
        this.players = new ArrayList<>(players);
        this.broadcaster = broadcaster;
        this.deck = new Deck();
        this.table = new Table();
    }  

    private void findAttacker() {
        Card lowestTrumpCard = null;
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            for (Card card : player.getHand().getCards()) {
                if (card.getSuit() == trumpCard.getSuit()) {
                    if (lowestTrumpCard == null || card.getRank() < lowestTrumpCard.getRank()) {
                        lowestTrumpCard = card;
                        this.attackerIndex = i;
                    }
                }
            }
        }
        if (lowestTrumpCard == null) {
            this.attackerIndex = random.nextInt(players.size());
        }
        updateDefender();
    }

    private void updateDefender() {
        this.defenderIndex = (attackerIndex + 1) % players.size();
    }

    public void startGame() {
        prepareGame();
        while (fool == null) {
            playRound();
        }
        broadcaster.accept(String.format("The fool is %s!\n", fool.getName()));
    }

    private void prepareGame() {
        deck.generateDeck(DeckType.STANDARD);
        deck.shuffleDeck();
        for (int i = 0; i < 6; i++) {
            for (Player player : players) {
                if (deck.getSize() > 0) {
                    player.takeCard(deck.dealCard());
                }
            }
        }
        this.trumpCard = deck.drawTrump();
        findAttacker();
        broadcastState("ATTACK");
    }

    private void playRound() {
        boolean isDefending = true;
        Player attacker = players.get(attackerIndex);
        Player defender = players.get(defenderIndex);
        List<Player>throwers = getThrowers();
        final int maxCards = Math.min(table.MAX_CARDS, defender.getHand().getSize());

        broadcaster.accept(String.format("%s begins round!\n", attacker.getName()));
        while (true) {
            int passedInRow = 0;
            int indexThrowers = 0;
            Player lastPlayed = null;
            while (passedInRow < throwers.size() && table.getSize() < maxCards) {
                Player currentThrower = throwers.get(indexThrowers);
                if (currentThrower.getHand().getSize() == 0) {
                    checkFool();
                    broadcaster.accept(String.format("%s has no cards, he passed!\n", currentThrower.getName()));    
                    passedInRow++;
                    indexThrowers = (indexThrowers + 1) % throwers.size();
                    continue;
                }
                if (currentThrower != lastPlayed && currentThrower != attacker) {
                  broadcaster.accept(String.format("%s's turn!\n", currentThrower.getName()));
                  lastPlayed = currentThrower;   
                }
                Card attackCard = requestAttackCard(currentThrower, defender, table.getSize() > 0);
                if (attackCard == null) {
                    broadcaster.accept(String.format("%s passed!\n", currentThrower.getName()));
                    passedInRow++;
                    indexThrowers = (indexThrowers + 1) % throwers.size();
                }
                else {
                    if (checkFool()) {
                        return;
                    }
                    passedInRow = 0;
                }
            }
            if (table.isAllDefended()) {
                break;
            }
            while (!table.isAllDefended()) {
                if (!requestDefenseCard(defender, table.getFirstCard())) {
                    isDefending = false;
                    break;
                }
                if (checkFool()) {
                    return;
                }
            }
            if (!isDefending) {
                break;
            }    
        }
        if (!isDefending) {
                broadcaster.accept(String.format("%s takes" + (table.getSize() > 1 ? " cards" :  " card") + ".\n", defender.getName()));
                defender.takeCards(table.takeCards());
        }
        else {
            broadcaster.accept("Beated!");
            table.clearTable();
        }      
        if (deck.getSize() > 0) {
            refilHands();
        }
        int startOffset = isDefending ? 1 : 2;
        Player nextAttacker = null;
        for (int i = 0; i < players.size(); i++) {
            Player candidate = players.get((attackerIndex + startOffset + i) % players.size());
            if (candidate.hasCards()) {
                nextAttacker = candidate;
                break;
            }
        }
        if (checkFool()) {
            return;
        }
        attackerIndex = players.indexOf(nextAttacker);
        updateDefender();
        broadcastState("ATTACK");    
    }

    private void refilHands() {
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get((attackerIndex + i) % players.size());
            int cardTakeQuantity = 0;
            while (player.getHand().getCards().size() < 6 && deck.getSize() > 0) {
                player.takeCard(deck.dealCard());
                cardTakeQuantity++;
            }
            if (cardTakeQuantity > 0) {
                broadcaster.accept(String.format("%s took %d" + (cardTakeQuantity > 1 ? " cards" : " card") + ".\n", player.getName(), cardTakeQuantity));
            } 
        }
    }

    private boolean canAttack(Card attackCard) {
        if (attackCard == null) {
            return false;          
        }
        return table.getSize() == 0 || table.getRanks().contains(attackCard.getRank());
    }

    private boolean canBeat(Card attackCard, Card defenseCard) {
        if (defenseCard != null) {
            if (attackCard.getSuit() == defenseCard.getSuit()) {
                    return attackCard.getRank() < defenseCard.getRank();
            }
            if (defenseCard.getSuit() == trumpCard.getSuit()) {
                return true;
            }
        }
        return false;
    }

    private boolean checkFool() {
        if (deck.getSize() == 0) {
            for (Player player : players) {
                if (!player.hasCards()) {
                    broadcaster.accept(String.format("%s run out of cards, he left!", player.getName()));
                }
            }
            players.removeIf(player -> !player.hasCards()); 
            if (players.size() == 1) {
                this.fool = players.get(0);
                return true;
            } 
        }
        return fool != null;
    }

    private List<Player> getThrowers() {
        List<Player>throwers = new ArrayList<>();
        for (int i = 0; i < players.size(); i++) {
            int index = (attackerIndex + i) % players.size();
            if (index != defenderIndex) {
                throwers.add(players.get(index));
            }
        }
        return throwers;
    }

    private Card requestAttackCard(Player attacker, Player defender, boolean allowPass) {
        while (true) {
            Card attackCard = attacker.attack(trumpCard, deck, table);
            if (attackCard == null) {
                if (allowPass) {
                    return null;
                }
                broadcaster.accept("You can not pass on first turn!");
                continue;
            }
            if (canAttack(attackCard)) {
                attacker.playCard(attacker.getHand().getCards().indexOf(attackCard));
                table.addAttackCard(attackCard);
                broadcastState("DEFEND");
                broadcaster.accept(String.format("%s attacks %s with %s.\n",attacker.getName(), defender.getName(), attackCard));
                checkFool();
                return attackCard;
            }
            broadcaster.accept("You can only attack with rank already on the table!");
        }
    }
    
    private boolean requestDefenseCard(Player defender, Card attackCard) {
        while (true) {
            Card defenseCard = defender.defend(attackCard, trumpCard, deck, table);
            if (defenseCard == null) {
                return false;
            }
            if (canBeat(attackCard, defenseCard)) {
                defender.playCard(defender.getHand().getCards().indexOf(defenseCard));
                table.addDefenseCard(attackCard, defenseCard);
                broadcastState(table.isAllDefended() ? "THROW_IN" : "DEFEND");
                broadcaster.accept(String.format("%s defends %s with %s.\n", defender.getName(), attackCard, defenseCard));
                checkFool();
                return true;
            }
            broadcaster.accept("The card can not beat attacker card!");
        }    
    }

    private void broadcastState(String activePhase) {
        for (int i = 0; i < players.size(); i++) {
            Player target = players.get(i);

            List<Integer>opponentsCounts = new ArrayList<>();
            for (int offset = 1; offset < players.size(); offset++) {
                Player opponent = players.get((i + offset) % players.size());
                opponentsCounts.add(opponent.getHand().getSize());
            }
            String playerPhase = "WAIT";
            if (i == defenderIndex && activePhase.equals("DEFEND")) {
                playerPhase = "DEFEND";
            }
            else if (i == attackerIndex && activePhase.equals("ATTACK")) {
                playerPhase = "ATTACK";
            }
            else if (i != defenderIndex && activePhase.equals("THROW_IN")) {
                playerPhase = "THROW_IN";
            }

            Card visibleTrump = (deck.getSize() > 0) ? trumpCard : null;

            Protocol.GameState state = new Protocol.GameState(
                new ArrayList<>(target.getHand().getCards()),
                new LinkedHashMap<>(table.getCards()),
                visibleTrump,
                trumpCard.getSuit(),
                deck.getSize(),
                opponentsCounts,
                playerPhase
            );

            target.onGameStatusUpdate(state);
        }
    }
}
