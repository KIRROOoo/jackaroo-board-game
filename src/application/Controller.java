package application;

import engine.Game;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.util.Duration;

public class Controller {
    @FXML private TextField PlayerNametf;
    @FXML private Button startButton;
    @FXML private Label warn;
    @FXML private AnchorPane rootPane;

    @FXML private ImageView logoView;

    private Stage stage;
    private Scene scene;

    @FXML
    public void initialize() {

        PlayerNametf.setOnAction(e -> switchtoScene2(new ActionEvent(startButton, null)));

        PauseTransition focusDelay = new PauseTransition(Duration.millis(100));
        focusDelay.setOnFinished(e -> PlayerNametf.requestFocus());
        focusDelay.play();
        
        logoView.fitHeightProperty().bind(rootPane.heightProperty().multiply(0.25));
        logoView.fitWidthProperty().bind(logoView.fitHeightProperty());

        // Responsive button/input width
        startButton.prefWidthProperty().bind(rootPane.widthProperty().multiply(0.13).add(60));
        PlayerNametf.prefWidthProperty().bind(rootPane.widthProperty().multiply(0.13).add(80));
        
        startButton.setOnMouseEntered(e -> startButton.setStyle("-fx-background-color: #ffe100; -fx-text-fill: #421e03; -fx-scale-x:1.07; -fx-scale-y:1.07;"));
        startButton.setOnMouseExited(e -> startButton.setStyle(""));
        
        rulesPopup.setOnMouseClicked(ev -> hideRulesPopup(null)); // allow click outside button to close
        startButton.setDisable(true); // initial state
        PlayerNametf.textProperty().addListener((obs, oldv, newv) -> startButton.setDisable(newv.trim().isEmpty()));
        warn.setVisible(false);
        rulesPopup.setVisible(false);
        rulesPopup.setOpacity(0);
    }

    /** Called when the user clicks “Start” in Scene 1. */
    @FXML
    public void switchtoScene2(ActionEvent event) {
        String username = PlayerNametf.getText() != null ? PlayerNametf.getText().trim() : "";

        if (username.isEmpty()) {
            showWarning("Name cannot be empty!");
            return;
        }

        Game gameModel;
        try {
            gameModel = new Game(username);
        } catch (Exception e) {
            showWarning("Failed to start game: " + e.getMessage());
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("JAKXML2.fxml"));
            Parent root = loader.load();
            Controller2 ctrl2 = loader.getController();

            // Defensive null check (for debugging, safe remove after launch is stable)
            if (ctrl2 == null) throw new IllegalStateException("Controller2 not injected!");

            ctrl2.initGame(gameModel, username);

            stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());
            stage.setScene(scene);
            stage.show();
        } catch (Exception ioe) {
            ioe.printStackTrace();
            showWarning("Could not load game scene.\n" + ioe.getClass().getName() + ": " + ioe.getMessage());
        }
    }

    /** Show a beautiful, animated warning message. */
    private void showWarning(String message) {
        warn.setText(message);
        warn.setVisible(true);
        warn.setOpacity(0);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(330), warn);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();

        PauseTransition pause = new PauseTransition(Duration.seconds(1.8));
        pause.setOnFinished(e -> {
            FadeTransition fadeOut = new FadeTransition(Duration.millis(400), warn);
            fadeOut.setFromValue(1);
            fadeOut.setToValue(0);
            fadeOut.setOnFinished(ev -> warn.setVisible(false));
            fadeOut.play();
        });
        pause.play();
    }

    @FXML private VBox rulesPopup;
    @FXML private Label rulesText;

    @FXML
    public void showRules(ActionEvent event) {
        String rules =
              "Each player gets 4 marbles and draws 4 cards per turn.\n\n"
            + "Play cards to move, swap, or field marbles—special cards do cool stuff! "
            + "Ace and King can bring marbles out, 7 lets you split moves, and more.\n\n"
            + "Get all your marbles to your safe zone to win.\n\n"
            + "Tap anywhere or hit Close!";
        rulesText.setText(rules);
        rulesPopup.setVisible(true);
        FadeTransition fadeIn = new FadeTransition(Duration.millis(340), rulesPopup);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }
    @FXML public void hideRulesPopup(ActionEvent e) {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(320), rulesPopup);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        fadeOut.setOnFinished(evt -> rulesPopup.setVisible(false));
        fadeOut.play();
    }
    
}