package com.example.view.menu;

import java.util.ArrayDeque;
import java.util.Deque;

import com.example.view.game.GameTableView;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class GraphicalView extends Application {
    private Stage mainStage;
    private Scene mainScene;

    private final Deque<Parent>navigationHistory = new ArrayDeque<Parent>();

    @Override
    public void start(Stage stage) {
        this.mainStage = stage;   
        this.mainScene = new Scene(new VBox(), 600, 480);
        
        mainStage.setTitle("Fool Game");
        mainStage.setScene(mainScene);

        mainStage.setOnCloseRequest(e -> exit());
        
        showMainMenu();
        mainStage.show();
    } 

    public void showMainMenu() {
        navigationHistory.clear();      
        mainScene.setRoot(screen("Fool Game", false, false,
            btn("Singleplayer", this::showOfflineMenu),
            btn("Multiplayer", this::showOnlineMenu),
            btn("Configuration", this::showConfigurations),
            btn("Exit", this::exit)
        ));
    }

    public void showOfflineMenu() {
        goNext(screen("Singleplayer", true, true,
            btn("Play", () -> goNext(new GameTableView(this::showMainMenu)))
        ));
    }

    public void showOnlineMenu() {
        goNext(screen("Multiplayer", true, true,
            btn("Host Game", this::hostGame),
            btn("Join Game", this::joinGame)
        ));
    }

    public void hostGame() {
        TextField portField = input("8998", 100);
        goNext(screen("Host Game", true, true,
            portField,
            btn("Start Game", null)
        ));
    }

    public void joinGame() {
        TextField ipField = input("", 200);
        TextField portField = input("8998", 100);
        goNext(screen("Join Game", true, true,
            ipField,
            portField,
            btn("Join Game", null)
        ));
    }

    public void showConfigurations() {
        goNext(screen("Configurations", false, true,
            btn("Damn", null)
        ));
    }

    public void exit() {
        Platform.exit();
        System.exit(0);
    }

    private void goNext(Parent nextScreen) {
        if (mainScene.getRoot() != null) {
            navigationHistory.push(mainScene.getRoot());
        }
        mainScene.setRoot(nextScreen);
    }

    private void goBack() {
        if (!navigationHistory.isEmpty()) {
            mainScene.setRoot(navigationHistory.pop());
        }
    }

    private Button btn(String title, Runnable action) {
        Button button = new Button(title);
        if (action != null) {
          button.setOnAction(event -> action.run());  
        }
        return button;
    }

    private TextField input(String title, double maxWidth) {
        TextField textField = new TextField(title);
        textField.setMaxWidth(maxWidth);
        return textField;
    }

    private VBox screen(String titleText, boolean withConfiguration, boolean withReturn, Node... nodes) {
        VBox root = new VBox(15, new Label(titleText));
        root.getChildren().addAll(nodes);
        if (withConfiguration) {
            root.getChildren().add(btn("Configuration", this::showConfigurations));
        }
        if (withReturn) {
            root.getChildren().add(btn("Return", this::goBack));
        }
        root.setAlignment(Pos.CENTER);
        return root;
    }
}