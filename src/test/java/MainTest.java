import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.model.*;
import com.example.network.Protocol;


public class MainTest {
    List<Card>hand = new ArrayList<>();
    Deck deck = new Deck();

    @Test
    public void seDeserealizationSimulation() {
        deck.generateDeck(DeckType.STANDARD);
        deck.shuffleDeck();
        for(int i = 0; i < 6; i++) {
            hand.add(deck.dealCard());
        }
        String serealized = Protocol.serializeCards(hand);
        System.out.println(serealized);
        List<Card>deserealized = Protocol.deserializeCards(serealized);
        System.out.println(deserealized.toString());
    }
}
