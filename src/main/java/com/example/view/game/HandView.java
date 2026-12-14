package com.example.view.game;

import java.util.List;
import java.util.function.Consumer;

import com.example.model.Card;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;

public class HandView extends HBox {
    private Consumer<Card>onCardClick;

    public HandView() {
        super(-25);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(20, 10, 10, 10));
    }

    public void setOnCardClick(Consumer<Card> onCardClick) {
        this.onCardClick = onCardClick;
    }

    public void setCards(List<Card>cards) {
        getChildren().clear();
        for (Card card : cards) {
            CardView cardView = new CardView(card);
            cardView.setOnMouseClicked(event -> {
                if (onCardClick != null) {
                    onCardClick.accept(card);
                }
            });
            getChildren().add(cardView);
        }
    }
}
