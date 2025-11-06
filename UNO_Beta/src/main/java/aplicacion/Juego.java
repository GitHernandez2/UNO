package aplicacion;

import control.UNOControl;
import modelo.Carta;
import modelo.Jugador;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class Juego extends Application {
    private UNOControl juego;
    private VBox manoJugadorActual;
    private Button btnRobar;
    private Label lblUltimaCarta;
    private VBox infoJuego;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        //Inicializar el controlador del juego
        List<String> nombres = Arrays.asList("Jugador 1", "Jugador 2");
        juego = new UNOControl(nombres);

        //Configurar la interfaz principal
        BorderPane root = new BorderPane();
        root.setStyle("-fx-padding: 20; -fx-background-color: #f0f0f0;");

        // Área superior: Información del juego (turno, color efectivo)
        infoJuego = new VBox(5);
        infoJuego.setAlignment(Pos.CENTER);
        root.setTop(infoJuego);

        // Área central: Última carta y botones de acción
        VBox centro = new VBox(10);
        centro.setAlignment(Pos.CENTER);

        lblUltimaCarta = new Label();
        lblUltimaCarta.setStyle("-fx-font-size: 24px; -fx-padding: 10px; -fx-border-radius: 5px; -fx-background-color: lightgray;");

        btnRobar = new Button("Robar Carta");
        btnRobar.setOnAction(e -> robarYPasarTurno());

        centro.getChildren().addAll(lblUltimaCarta, btnRobar);
        root.setCenter(centro);

        // Área inferior: Mano del jugador actual
        manoJugadorActual = new VBox(5);
        manoJugadorActual.setAlignment(Pos.CENTER);
        root.setBottom(manoJugadorActual);

        // 3. Mostrar la escena
        Scene scene = new Scene(root, 900, 700);
        primaryStage.setTitle("Juego UNO - JavaFX");
        primaryStage.setScene(scene);
        primaryStage.show();

        //Actualizar la vista inicial
        actualizarVista();
    }

    private void actualizarVista() {
        Jugador jugadorActual = juego.getJugadorActual();

        // Actualizar información superior
        infoJuego.getChildren().clear();
        infoJuego.getChildren().add(new Label("Turno de: " + jugadorActual.getNombre()));

        // 2. Actualizar el color efectivo
        lblUltimaCarta.setText("Última Carta: " + juego.getUltimaCarta().toString() +
                (juego.getColorEfectivo() != Carta.Color.COMODIN ?
                        "\nColor a seguir: " + juego.getColorEfectivo() : ""));
        lblUltimaCarta.setStyle(getCSSStyle(juego.getColorEfectivo()));

        // 3. Actualizar la mano del jugador actual
        manoJugadorActual.getChildren().clear();
        HBox cartas = new HBox(10); // Contenedor horizontal para las cartas
        cartas.setAlignment(Pos.CENTER);

        // Iterar sobre TODA la mano del jugador
        juego.getJugadorActual().getMano().stream()

                .forEach(carta -> {
                    boolean esJugable = juego.cartaValida(carta);
                    Button btnCarta = crearBotonCarta(carta, esJugable);
                    cartas.getChildren().add(btnCarta);
                });

        manoJugadorActual.getChildren().add(cartas);
    }

    /**
     * Crea un botón de carta y adjunta la lógica del juego.
     */
    private Button crearBotonCarta(Carta carta, boolean esJugable) {
        Button btnCarta = new Button(carta.toString());
        btnCarta.setStyle(getCSSStyle(carta.getColor()) + "-fx-font-weight: bold; -fx-font-size: 14px;");
        btnCarta.setDisable(!esJugable);

        if (esJugable) {
            btnCarta.setOnAction(e -> {
                if (carta.getColor() == Carta.Color.COMODIN) {
                    mostrarDialogoColor(carta);
                } else {
                    ejecutarJugada(carta, carta.getColor());
                }
            });
        }
        return btnCarta;
    }

    /**
     * Muestra un diálogo modal para elegir el color del comodín.
     */
    private void mostrarDialogoColor(Carta carta) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Elige un Color");

        HBox root = new HBox(10);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-padding: 20px;");

        // Botones para cada color base
        for (Carta.Color color : Arrays.asList(Carta.Color.ROJO, Carta.Color.AMARILLO, Carta.Color.VERDE, Carta.Color.AZUL)) {
            Button btnColor = new Button(color.toString());
            btnColor.setStyle(getCSSStyle(color) + "-fx-font-weight: bold;");

            // Lambda para manejar la selección
            btnColor.setOnAction(e -> {
                stage.close();
                ejecutarJugada(carta, color);
            });
            root.getChildren().add(btnColor);
        }

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.showAndWait(); // Bloquea la interfaz principal hasta que se elige el color
    }

    private void ejecutarJugada(Carta carta, Carta.Color colorElegido) {
        if (juego.jugarCarta(carta, colorElegido)) {
            mostrarAlertaGanador(juego.getJugadorActual().getNombre());
        } else {
            actualizarVista();
        }
    }

    private void robarYPasarTurno() {
        juego.robarYPasarTurno();
        actualizarVista();
    }

    private void mostrarAlertaGanador(String nombre) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Fin del Juego");
        alert.setHeaderText(null);
        if(nombre=="1"){
            nombre="Jugador 1";
        } else {
            nombre="Jugador 2";
        }
        alert.setContentText(nombre + " ha ganado el juego UNO!");
        alert.showAndWait();

    }

    private String getCSSStyle(Carta.Color color) {
        // Estilos CSS para colorear los botones
        switch (color) {
            case ROJO: return "-fx-background-color: red; -fx-text-fill: white;";
            case AMARILLO: return "-fx-background-color: yellow; -fx-text-fill: black;";
            case VERDE: return "-fx-background-color: green; -fx-text-fill: white;";
            case AZUL: return "-fx-background-color: blue; -fx-text-fill: white;";
            case COMODIN: return "-fx-background-color: black; -fx-text-fill: white;";
            default: return "-fx-background-color: lightgray;";
        }
    }
}