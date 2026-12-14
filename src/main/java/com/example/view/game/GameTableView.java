package com.example.view.game;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

public class GameTableView extends BorderPane {
    private final Runnable onExit;

    public GameTableView(Runnable onExit) {
        this.onExit = onExit;
        initLayout();
    }

    private void initLayout() {
        setPadding(new Insets(15));

        Button exitBtn = new Button("Exit");
        exitBtn.setOnAction(e -> onExit.run());
        HBox topBar = new HBox(20, new Label("Enemy"), exitBtn);
        topBar.setAlignment(Pos.CENTER);
        setTop(topBar);

        HBox tableCenter = new HBox(10, new Label("Table"));
        tableCenter.setAlignment(Pos.CENTER);
        setCenter(tableCenter);

        HBox playerHand = new HBox(10, new Label("Your Cards"), new HandView());
        playerHand.setAlignment(Pos.CENTER);
        setBottom(playerHand);
    }
}
