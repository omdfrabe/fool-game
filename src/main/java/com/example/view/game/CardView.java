package com.example.view.game;

import com.example.model.Card;
import com.example.model.Suit;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class CardView extends StackPane {
    private final Card card;

    public CardView(Card card) {
        this.card = card;

        Rectangle cardview = new Rectangle(80, 120);
        cardview.setFill(Color.WHITE);
        cardview.setStroke(Color.BLACK);
        cardview.setArcWidth(12);
        cardview.setArcHeight(12);

        Label cardTop = createCornerLabel();
        Label cardCenter = new Label(card.getSuit().getSymbol());
        cardCenter.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        cardCenter.setTextFill(isRedSuit(card.getSuit()) ? Color.CRIMSON : Color.BLACK);
        Label cardBottom = createCornerLabel();

        cardBottom.setRotate(180);
        
        StackPane.setAlignment(cardTop, Pos.TOP_LEFT);
        StackPane.setAlignment(cardCenter, Pos.CENTER);
        StackPane.setAlignment(cardBottom, Pos.BOTTOM_RIGHT);

        StackPane.setMargin(cardTop, new Insets(6, 0, 0, 8));
        StackPane.setMargin(cardBottom, new Insets(0, 8, 6, 0));

        getChildren().addAll(cardview, cardTop, cardCenter, cardBottom);

        setOnMouseEntered(event -> setTranslateY(-15));
        setOnMouseExited(event -> setTranslateY(0));
    }

    public Card getCard() {
        return card;
    }

    public String formatCardText(Card card) {
        return card.getRankSymbol() + card.getSuit().getSymbol();
    }

    public boolean isRedSuit(Suit suit) {
        return suit == Suit.DIAMONDS || suit == Suit.HEARTS;
    }

    private Label createCornerLabel() {
        Label label = new Label(formatCardText(card));
        label.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        label.setTextFill(isRedSuit(card.getSuit()) ? Color.CRIMSON : Color.BLACK);
    return label;
}
}
