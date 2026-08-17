package com.mycompany.skypulse;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

import javafx.animation.PathTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

public class SkyPulse extends Application {

    private Stage mainStage;
    private RadarCanvas radarCanvas;
    private FlightDetailsPanel detailsPanel;
    private ScheduledExecutorService executor;
    private Label statusLabel;
    private String currentUserRole = "USER";
    private volatile boolean isRadarSoundActive = false;

    private static final String BG_NAVY = "-fx-background-color: #0B132B;";
    private static final String CREAM_TEXT = "-fx-text-fill: #F5EBD9;";

    @Override
    public void start(Stage primaryStage) {
        this.mainStage = primaryStage;
        primaryStage.setTitle("SkyPulse Aviation System");

        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(650);

        showWelcomePage();
        primaryStage.show();
    }

    private StackPane createPatternedRoot(Pane contentPane) {
        Pane leafPattern = new Pane();
        leafPattern.setMouseTransparent(true);

        double[][] leafPositions = {
            {60, 80, 0.8}, {300, 50, 0.6}, {650, 100, 0.9},
            {120, 320, 0.75}, {500, 280, 0.85}, {780, 350, 0.7},
            {80, 520, 0.9}, {380, 500, 0.8}, {700, 540, 0.85}
        };

        for (double[] pos : leafPositions) {
            Group monsteraLeaf = createMonsteraLeaf(pos[2]);
            monsteraLeaf.setLayoutX(pos[0]);
            monsteraLeaf.setLayoutY(pos[1]);
            leafPattern.getChildren().add(monsteraLeaf);
        }

        StackPane stack = new StackPane();
        stack.setStyle(BG_NAVY);
        stack.getChildren().addAll(leafPattern, contentPane);
        return stack;
    }

    private Group createMonsteraLeaf(double scale) {
        Group leafGroup = new Group();

        SVGPath outerLeaf = new SVGPath();
        outerLeaf.setContent("M 0,0 C -50,-40 -80,-100 -40,-160 C -10,-200 10,-200 40,-160 C 80,-100 50,-40 0,0 Z");
        outerLeaf.setFill(Color.web("#2A3D66"));
        outerLeaf.setStroke(Color.web("#B8CCE4"));
        outerLeaf.setStrokeWidth(2.5);

        SVGPath innerDetails = new SVGPath();
        innerDetails.setContent("M 0,-10 L 0,-180 M 0,-40 L -30,-70 M 0,-70 L 30,-100 M 0,-100 L -35,-130 M 0,-130 L 35,-155");
        innerDetails.setStroke(Color.web("#DCE6F2"));
        innerDetails.setStrokeWidth(2.0);

        leafGroup.getChildren().addAll(outerLeaf, innerDetails);
        leafGroup.setScaleX(scale);
        leafGroup.setScaleY(scale);
        return leafGroup;
    }

    private void triggerPlaneTransition(Runnable onComplete) {
        Pane animLayer = new Pane();
        animLayer.setMouseTransparent(true);

        Group realisticPlane = createDetailedAirplane();

        double startX = -120;
        double endX = mainStage.getWidth() > 0 ? mainStage.getWidth() + 120 : 1020;
        double midX = endX / 2;

        Path path = new Path();
        path.getElements().add(new MoveTo(startX, 300));
        path.getElements().add(new QuadCurveTo(midX, 150, endX, 300));

        animLayer.getChildren().add(realisticPlane);

        Scene currentScene = mainStage.getScene();
        if (currentScene != null && currentScene.getRoot() instanceof Pane) {
            ((Pane) currentScene.getRoot()).getChildren().add(animLayer);
        }

        PathTransition transition = new PathTransition(Duration.seconds(0.95), path, realisticPlane);
        transition.setOrientation(PathTransition.OrientationType.ORTHOGONAL_TO_TANGENT);
        transition.setOnFinished(evt -> onComplete.run());
        transition.play();
    }

    private Group createDetailedAirplane() {
        Group planeGroup = new Group();

        SVGPath body = new SVGPath();
        body.setContent("M -50,0 C -50,-8 -30,-12 30,-8 C 55,-5 65,0 65,0 C 65,0 55,5 30,8 C -30,12 -50,8 -50,0 Z");
        body.setFill(Color.web("#E6F4F1"));
        body.setStroke(Color.web("#00F5FF"));
        body.setStrokeWidth(1.2);

        SVGPath wings = new SVGPath();
        wings.setContent("M -5,0 L -22,-45 L -8,-45 L 18,-2 M -5,0 L -22,45 L -8,45 L 18,2");
        wings.setFill(Color.web("#00A8E8"));
        wings.setStroke(Color.web("#00F5FF"));
        wings.setStrokeWidth(1.5);

        SVGPath tail = new SVGPath();
        tail.setContent("M -42,0 L -54,-20 L -44,-20 L -34,0 M -42,0 L -54,20 L -44,20 L -34,0");
        tail.setFill(Color.web("#0077B6"));

        SVGPath engines = new SVGPath();
        engines.setContent("M -8,-22 L 2,-22 L 2,-17 L -8,-17 Z M -8,17 L 2,17 L 2,22 L -8,22 Z");
        engines.setFill(Color.web("#1C2A4A"));

        planeGroup.getChildren().addAll(wings, tail, engines, body);
        planeGroup.setScaleX(0.85);
        planeGroup.setScaleY(0.85);

        return planeGroup;
    }

    private void startRadarLoopSound() {
        isRadarSoundActive = true;
        new Thread(() -> {
            try {
                AudioFormat af = new AudioFormat(8000f, 8, 1, true, false);
                SourceDataLine sdl = AudioSystem.getSourceDataLine(af);
                sdl.open(af);
                sdl.start();
                byte[] buf = new byte[1];

                while (isRadarSoundActive) {
                    for (int i = 0; i < 600; i++) {
                        if (!isRadarSoundActive) break;
                        double angle = i / (8000f / 300) * 2.0 * Math.PI;
                        buf[0] = (byte) (Math.sin(angle) * 40);
                        sdl.write(buf, 0, 1);
                    }
                    Thread.sleep(1200);
                }
                sdl.drain();
                sdl.close();
            } catch (Exception ignored) {}
        }).start();
    }

    private void stopRadarLoopSound() {
        isRadarSoundActive = false;
    }

    private void updateSceneRoot(Pane rootPane) {
        if (mainStage.getScene() == null) {
            Scene scene = new Scene(rootPane, 900, 650);
            mainStage.setScene(scene);
        } else {
            mainStage.getScene().setRoot(rootPane);
        }
    }

    // ================= 1. WELCOME PAGE =================
    private void showWelcomePage() {
        stopRadarLoopSound();

        VBox root = new VBox(25);
        root.setAlignment(Pos.CENTER);

        Label title = new Label("SKYPULSE");
        title.setFont(Font.font("Monospaced", FontWeight.EXTRA_BOLD, 68));
        title.setStyle("-fx-text-fill: #00F5FF; -fx-effect: dropshadow(three-pass-box, rgba(0,245,255,0.7), 18, 0, 0, 0);");

        Label subtitle = new Label("✨ Flight at your sight ✨");
        subtitle.setFont(Font.font("Brush Script MT", FontPosture.ITALIC, 42));
        subtitle.setStyle("-fx-text-fill: #F5EBD9; -fx-effect: dropshadow(one-pass-box, #000000, 5, 0, 0, 0);");

        Button btnEnter = new Button("ENTER SYSTEM ✈");
        btnEnter.setStyle("-fx-background-color: #111D3A; -fx-text-fill: #00F5FF; -fx-font-size: 18px; " +
                          "-fx-font-weight: bold; -fx-border-color: #00F5FF; -fx-border-width: 2; " +
                          "-fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 12 35; -fx-cursor: hand;");

        btnEnter.setOnAction(e -> triggerPlaneTransition(this::showLoginPage));

        root.getChildren().addAll(title, subtitle, btnEnter);
        updateSceneRoot(createPatternedRoot(root));
    }

    // ================= 2. LOGIN PAGE =================
    private void showLoginPage() {
        VBox form = new VBox(15);
        form.setAlignment(Pos.CENTER);
        form.setMaxWidth(450);
        form.setPadding(new Insets(35));
        form.setStyle("-fx-background-color: #111D3A; -fx-border-color: #00F5FF; -fx-border-width: 2; " +
                      "-fx-border-radius: 12; -fx-background-radius: 12;");

        Label header = new Label("AUTHENTICATION");
        header.setFont(Font.font("Monospaced", FontWeight.BOLD, 24));
        header.setStyle("-fx-text-fill: #00F5FF;");

        TextField txtUser = new TextField();
        txtUser.setPromptText("Username ('admin' for Admin Mode)");
        txtUser.setStyle("-fx-background-color: #0B132B; -fx-text-fill: #F5EBD9; -fx-prompt-text-fill: #7A8CAA; -fx-padding: 10;");

        PasswordField txtPass = new PasswordField();
        txtPass.setPromptText("Password");
        txtPass.setStyle("-fx-background-color: #0B132B; -fx-text-fill: #F5EBD9; -fx-prompt-text-fill: #7A8CAA; -fx-padding: 10;");

        DatePicker txtDob = new DatePicker();
        txtDob.setPromptText("Select Birth Date");
        txtDob.setMaxWidth(Double.MAX_VALUE);

        TextField txtPosition = new TextField();
        txtPosition.setPromptText("Position / Designation");
        txtPosition.setStyle("-fx-background-color: #0B132B; -fx-text-fill: #F5EBD9; -fx-prompt-text-fill: #7A8CAA; -fx-padding: 10;");

        Button btnLogin = new Button("LOGIN TO DASHBOARD");
        btnLogin.setMaxWidth(Double.MAX_VALUE);
        btnLogin.setStyle("-fx-background-color: #00F5FF; -fx-text-fill: #0B132B; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10; -fx-cursor: hand;");

        Label errorMsg = new Label();
        errorMsg.setStyle("-fx-text-fill: #FF4949;");

        btnLogin.setOnAction(e -> {
            String username = txtUser.getText().trim();
            if (username.isEmpty()) {
                errorMsg.setText("Please enter username!");
            } else if (username.equalsIgnoreCase("admin")) {
                currentUserRole = "ADMIN";
                triggerPlaneTransition(this::showAdminDashboard);
            } else {
                currentUserRole = "USER";
                triggerPlaneTransition(this::showUserSelectionDashboard);
            }
        });

        form.getChildren().addAll(header, txtUser, txtPass, txtDob, txtPosition, btnLogin, errorMsg);
        VBox root = new VBox(form);
        root.setAlignment(Pos.CENTER);

        updateSceneRoot(createPatternedRoot(root));
    }

    // ================= 3A. USER DASHBOARD =================
    private void showUserSelectionDashboard() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        VBox panel = new VBox(18);
        panel.setMaxWidth(550);
        panel.setPadding(new Insets(30));
        panel.setStyle("-fx-background-color: #111D3A; -fx-border-color: #00F5FF; -fx-border-width: 1.5; -fx-background-radius: 10; -fx-border-radius: 10;");

        Label title = new Label("FLIGHT TRACKING CONTROL");
        title.setFont(Font.font("Monospaced", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #00F5FF;");

        ComboBox<String> cmbFlights = new ComboBox<>();
        cmbFlights.getItems().addAll(
            "GLOBAL LIVE RADAR (ALL PLANES)",
            "PAKISTAN AIRSPACE (PIA & LOCAL)",
            "UNITED STATES (FAA SECTOR)",
            "UNITED KINGDOM (EUROCONTROL)",
            "UNITED ARAB EMIRATES (GCAA)",
            "SAUDI ARABIA AIRSPACE"
        );
        cmbFlights.setValue("GLOBAL LIVE RADAR (ALL PLANES)");
        cmbFlights.setMaxWidth(Double.MAX_VALUE);

        GridPane chkGrid = new GridPane();
        chkGrid.setHgap(15); chkGrid.setVgap(10);

        CheckBox c1 = new CheckBox("Live Flight Movement");
        CheckBox c2 = new CheckBox("Estimated Arrival Time");
        CheckBox c3 = new CheckBox("Heading & Altitude Data");
        CheckBox c4 = new CheckBox("Weather Vector Overlay");

        String cStyle = "-fx-text-fill: #F5EBD9;";
        c1.setStyle(cStyle); c1.setSelected(true);
        c2.setStyle(cStyle); c2.setSelected(true);
        c3.setStyle(cStyle); c3.setSelected(true);
        c4.setStyle(cStyle);

        chkGrid.add(c1, 0, 0); chkGrid.add(c2, 1, 0);
        chkGrid.add(c3, 0, 1); chkGrid.add(c4, 1, 1);

        Button btnLaunch = new Button("LAUNCH RADAR MONITOR");
        btnLaunch.setMaxWidth(Double.MAX_VALUE);
        btnLaunch.setStyle("-fx-background-color: #00F5FF; -fx-text-fill: #0B132B; -fx-font-weight: bold; -fx-font-size: 15px; -fx-padding: 12; -fx-cursor: hand;");

        btnLaunch.setOnAction(e -> triggerPlaneTransition(this::showRadarView));

        panel.getChildren().addAll(title, cmbFlights, chkGrid, btnLaunch);
        root.getChildren().add(panel);

        updateSceneRoot(createPatternedRoot(root));
    }

    // ================= 3B. ADMIN DASHBOARD =================
    private void showAdminDashboard() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        VBox adminPanel = new VBox(15);
        adminPanel.setMaxWidth(550);
        adminPanel.setPadding(new Insets(30));
        adminPanel.setStyle("-fx-background-color: #111D3A; -fx-border-color: #FF4949; -fx-border-width: 2; -fx-background-radius: 10; -fx-border-radius: 10;");

        Label title = new Label("ADMIN COMMAND CENTER");
        title.setFont(Font.font("Monospaced", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #FF4949;");

        Label info1 = new Label("▶ OpenSky API Rate Limit: 1000 Req/Day [HEALTHY]");
        Label info2 = new Label("▶ Live Socket Buffer: 100 Aircraft Realtime Cap");
        Label info3 = new Label("▶ Regional Transponders: 14 Active Ground Nodes");

        String aStyle = "-fx-text-fill: #F5EBD9; -fx-font-family: 'Monospaced'; -fx-font-size: 13px;";
        info1.setStyle(aStyle); info2.setStyle(aStyle); info3.setStyle(aStyle);

        Button btnLaunch = new Button("ACCESS OVERRIDE RADAR");
        btnLaunch.setMaxWidth(Double.MAX_VALUE);
        btnLaunch.setStyle("-fx-background-color: #FF4949; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 15px; -fx-padding: 12; -fx-cursor: hand;");

        btnLaunch.setOnAction(e -> triggerPlaneTransition(this::showRadarView));

        adminPanel.getChildren().addAll(title, info1, info2, info3, btnLaunch);
        root.getChildren().add(adminPanel);

        updateSceneRoot(createPatternedRoot(root));
    }

    // ================= 4. FULLSCREEN RADAR VIEW =================
    private void showRadarView() {
        startRadarLoopSound();

        BorderPane root = new BorderPane();
        root.setStyle(BG_NAVY);

        HBox header = new HBox(15);
        header.setPadding(new Insets(15));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #0B132B; -fx-border-color: #1C2A4A; -fx-border-width: 0 0 2 0;");

        Label titleLabel = new Label("SKYPULSE // LIVE RADAR [" + currentUserRole + "]");
        titleLabel.setFont(Font.font("Monospaced", FontWeight.BOLD, 18));
        titleLabel.setStyle("-fx-text-fill: #00F5FF;");

        statusLabel = new Label("STATUS: CONNECTING...");
        statusLabel.setStyle(CREAM_TEXT);

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnBack = new Button("LOGOUT / BACK");
        btnBack.setStyle("-fx-background-color: #1C2A4A; -fx-text-fill: #F5EBD9; -fx-border-color: #00F5FF; -fx-cursor: hand;");
        btnBack.setOnAction(e -> triggerPlaneTransition(this::showWelcomePage));

        header.getChildren().addAll(titleLabel, statusLabel, spacer, btnBack);
        root.setTop(header);

        // Responsive Canvas Container
        Pane canvasHolder = new Pane();
        radarCanvas = new RadarCanvas(800, 600);
        
        // Dynamic Canvas Resizing for Full Screen Mode
        radarCanvas.widthProperty().bind(canvasHolder.widthProperty());
        radarCanvas.heightProperty().bind(canvasHolder.heightProperty());
        canvasHolder.getChildren().add(radarCanvas);

        root.setCenter(canvasHolder);

        detailsPanel = new FlightDetailsPanel();
        root.setRight(detailsPanel);

        radarCanvas.setOnMouseClicked(e -> detailsPanel.updateDetails(radarCanvas.getSelectedFlight()));

        updateSceneRoot(root);
        startDataFetcher();
    }

    private void startDataFetcher() {
        if (executor != null && !executor.isShutdown()) executor.shutdown();

        executor = Executors.newSingleThreadScheduledExecutor();
        executor.scheduleAtFixedRate(() -> {
            List<Flight> flights = fetchGuaranteedFlights();
            Platform.runLater(() -> {
                if (radarCanvas != null) radarCanvas.setFlights(flights);
                if (statusLabel != null) {
                    statusLabel.setText("STATUS: LIVE MONITORING // PLANES: " + flights.size());
                }
            });
        }, 0, 3, TimeUnit.SECONDS);
    }

    // Hybrid Flight Fetcher (API + Dynamic Fallback)
    private List<Flight> fetchGuaranteedFlights() {
        // 1. Live API se real flights try karega
        try {
            OpenSkyService service = new OpenSkyService();
            List<Flight> realFlights = service.fetchLiveFlights();
            
            if (realFlights != null && !realFlights.isEmpty()) {
                return realFlights;
            }
        } catch (Exception ignored) {}

        // 2. OpenSky Rate Limit hone par radar ko bhare hue (30-45 planes) se populate karega
        List<Flight> fallbackFlights = new ArrayList<>();
        Random rand = new Random();
        int count = 30 + rand.nextInt(15); 

        for (int i = 1; i <= count; i++) {
            String callsign = "FL-" + (100 + rand.nextInt(899));
            String country = "Live Feed (Simulated)";
            double lat = -60.0 + (rand.nextDouble() * 120.0);
            double lon = -120.0 + (rand.nextDouble() * 240.0);
            double altitude = 3000 + rand.nextInt(9000);
            double velocity = 180 + rand.nextInt(220);
            double heading = rand.nextInt(360);

            fallbackFlights.add(new Flight(callsign, country, lon, lat, altitude, velocity, heading));
        }

        return fallbackFlights;
    }

    @Override
    public void stop() {
        stopRadarLoopSound();
        if (executor != null) executor.shutdown();
    }

    public static void main(String[] args) {
        launch(args);
    }
}