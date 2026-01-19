package a24.sim3.controller;

import a24.sim3.Utils.EditTabAnimationService;
import a24.sim3.physics.PhysicsService;
import a24.sim3.simulation.Corps;
import a24.sim3.physics.Vector;
import a24.sim3.simulation.World;
import javafx.beans.value.ObservableValue;
import javafx.collections.ObservableList;
import javafx.concurrent.Worker;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.util.Duration;
import org.json.JSONArray;

import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class ApplicationController {

    //----------| FxID General |----------//

    @FXML private BorderPane root;
    @FXML private AnchorPane spaceAnchorPane;
    @FXML private HBox editTab;
    @FXML private VBox editTabSelection;
    @FXML private VBox editTabSimulation;
    @FXML private MenuItem ajouterCorpsButton;

    //----------| FxID Themes |----------//

    @FXML private ToggleGroup themesGroup;
    @FXML private RadioMenuItem darkThemeRadio;
    @FXML private RadioMenuItem lightThemeRadio;
    @FXML private RadioMenuItem matrixThemeRadio;
    @FXML private RadioMenuItem saperateThemeRadio;
    @FXML private RadioMenuItem baguetteThemeRadio;
    @FXML private RadioMenuItem coolestThemeRadio;
    @FXML private RadioMenuItem omnivoxThemeRadio;

    //----------| FxID Inspecteur |----------//

    // Selection
    @FXML private TextField nomTextField;
    @FXML private TextField masseTextField;
    @FXML private TextField rayonTextField;

    @FXML private TextField positionXTextField;
    @FXML private TextField positionYTextField;
    @FXML private TextField vitesseXTextField;
    @FXML private TextField vitesseYTextField;
    @FXML private TextField accelerationXTextField;
    @FXML private TextField accelerationYTextField;

    @FXML private ColorPicker couleurPicker;
    @FXML private Slider vitesseSlider;
    @FXML private Label vitesseSliderLabel;

    // Simulation
    @FXML private TextField vitesseSimulationTextField;

    //----------| FxID Zone bas |----------//

    @FXML private ToggleButton playButton;
    @FXML private ToggleButton editButton;
    @FXML private Button resetButton;
    @FXML private ToggleButton deleteCorpsToggleButton;
    @FXML private Label zoomLabel;

    //----------| VARIABLES |----------//
    PhysicsService service;
    StatsController statsController;
    FileChooser fileChooser;

    String currentStyle;
    Corps selectedCorps;

    boolean dragging;
    boolean editing;
    boolean isDeleting;

    Vector lastMouseScreenPosition;
    World world;
    EditTabAnimationService animationService;

    @FXML
    void initialize() {
        changeTheme("DarkTheme");
        showEditTab(false);
        lastMouseScreenPosition = new Vector();
        dragging = false;
        editing = false;
        isDeleting = false;

        fileChooser = new FileChooser();
        animationService = new EditTabAnimationService();
        animationService.setPeriod(new Duration(10));
        nomTextField.setOnAction(this::onNomTextFieldAction);
        masseTextField.setOnAction(this::onMasseTextFieldAction);
        rayonTextField.setOnAction(this::onRayonTextFieldAction);
        couleurPicker.setOnAction(this::onCouleurPickerAction);
        positionXTextField.setOnAction(this::onPositionXTextFieldAction);
        positionYTextField.setOnAction(this::onPositionYTextFieldAction);
        vitesseXTextField.setOnAction(this::onVitesseXTextFieldAction);
        vitesseYTextField.setOnAction(this::onVitesseYTextFieldAction);

        playButton.setOnAction(this::pausePlayCallback);
        editButton.setOnAction(this::editCallback);
        resetButton.setOnAction(this::resetCallback);
        vitesseSimulationTextField.textProperty().addListener(this::vitesseSimulationListener);

        darkThemeRadio.selectedProperty().addListener(event -> changeTheme("DarkTheme"));
        lightThemeRadio.selectedProperty().addListener(event -> changeTheme("LightTheme"));
        matrixThemeRadio.selectedProperty().addListener(event -> changeTheme("MatrixTheme"));
        saperateThemeRadio.selectedProperty().addListener(event -> changeTheme("SaperateTheme"));
        baguetteThemeRadio.selectedProperty().addListener(event -> changeTheme("BaguetteTheme"));
        coolestThemeRadio.selectedProperty().addListener(event -> changeTheme("CoolestTheme"));
        omnivoxThemeRadio.selectedProperty().addListener(event -> changeTheme("OmnivoxTheme"));

        spaceAnchorPane.setOnScroll(this::zoomEvent);
        spaceAnchorPane.setOnMousePressed(event -> lastMouseScreenPosition = new Vector(event.getX(), event.getY()));
        spaceAnchorPane.setOnMouseDragged(this::mouseDragEvent);
        spaceAnchorPane.setOnMouseReleased(this::mouseReleasedEvent);
        animationService.lastValueProperty().addListener((a, o, n) -> {if(n != null) editTab.setPrefWidth(n);});
    }

    public boolean isnEMinusX(double d, int n) {
        while (d < 1 && d > 0)
            d *= 10;

        return Math.round(d) == n;
    }

    public double getNumberE0(double d) {
        while (d < 1 && d > 0)
            d *= 10;

        return d;
    }


    //----------| CALLBACKS |----------//

    @FXML
    void ajouterCorps(ActionEvent event) {
        Corps corps = new Corps();
        Vector position = new Vector(spaceAnchorPane.getWidth() / 2, spaceAnchorPane.getHeight() / 2);
        corps.setWorldPosition(world.screenToWorld(position));

        world.addCorps(corps);
        world.reset();
    }

    @FXML
    void aPropos(ActionEvent event) {
        Alert aPropos = new Alert(Alert.AlertType.INFORMATION);
        aPropos.setTitle("À propos");
        aPropos.setHeaderText("Fait par: Redacted because public project");
        aPropos.setContentText("Dézoomer en utilisant la molette de la souris.\nOnglet thèmes pour changer les thèmes\nSouris pour bouger dans l'espace");

        DialogPane dialogPane = aPropos.getDialogPane();
        dialogPane.getStylesheets().clear();
        dialogPane.getStylesheets().add(currentStyle);

        aPropos.showAndWait();
    }

    /**
     * Exporter la simulation en .json
     * @param event
     */
    @FXML
    void exporter(ActionEvent event) {
        JSONArray jsonArray = world.exportAsJson();

        if(!jsonArray.isEmpty()) {
            fileChooser.setTitle("Exporter la simulation");
            fileChooser.setInitialFileName("simulation");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("json file", "*.json"));
            fileChooser.setInitialDirectory(new File(System.getProperty("user.dir")));

            File file = fileChooser.showSaveDialog(root.getScene().getWindow());
            if(file == null) return;

            try {
                FileWriter fileWriter = new FileWriter(file.getAbsolutePath());
                fileWriter.write(jsonArray.toString(2));
                fileWriter.close();
            } catch (IOException exception) {}
        }
    }

    @FXML
    void importer(ActionEvent event) {
        fileChooser.setTitle("Importer une simulation");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("json file", "*.json"));
        fileChooser.setInitialDirectory(new File(System.getProperty("user.dir")));

        File file = fileChooser.showOpenDialog(root.getScene().getWindow());
        if(file != null) world.loadJson(file.getAbsolutePath());
    }

    @FXML
    void onDeleteCorps(ActionEvent event) {
        isDeleting = deleteCorpsToggleButton.isSelected();
    }

    @FXML
    void diviseVitesseSimulation(ActionEvent event) {
        service.vitesseSimulation /= 2.0;
        vitesseSimulationTextField.setText(String.valueOf(service.vitesseSimulation));
    }

    @FXML
    void doubleVitesseSimulation(ActionEvent event) {
        service.vitesseSimulation *= 2;
        vitesseSimulationTextField.setText(String.valueOf(service.vitesseSimulation));
    }

    private void mouseReleasedEvent(javafx.scene.input.MouseEvent event) {
        if (!dragging) {
            if (event.getTarget().getClass() == Circle.class) {
                Circle target = (Circle) event.getTarget();

                for (Corps selectedCorps : world.getCorps()) {
                    if (selectedCorps.getCorpsGraphique().equals(target)) {

                        if(isDeleting) {
                            world.removeCorps(selectedCorps);
                            return;

                        } else {
                            selectCorps(selectedCorps);
                            statsController.setFocus(selectedCorps);

                            editTabSelection.setDisable(false);
                            event.consume();
                        }
                    }
                }
            } else {
                deselectCorps();
                selectedCorps = null;
                editTabSelection.setDisable(true);
            }
        }

        dragging = false;
    }

    private void mouseDragEvent(javafx.scene.input.MouseEvent event) {
        dragging = true;

        Vector currentMouseScreenPosition = new Vector(event.getX(), event.getY());
        Vector deltaMouseWorldPosition = new Vector(world.screenToWorld(lastMouseScreenPosition), world.screenToWorld(currentMouseScreenPosition));
        lastMouseScreenPosition = new Vector(event.getX(), event.getY());

        world.worldOffset.subtract(deltaMouseWorldPosition);
        world.updateAllCorps();
    }

    private void zoomEvent(ScrollEvent event) {
        Vector mousePosition = new Vector(event.getX(), event.getY());
        Vector worldMousePositionBefore = world.screenToWorld(mousePosition);

        // Calcule l'incrément du zoom et update son label
        double zoom = world.zoom;
        double increment = (event.getDeltaY() > 0) ? ((zoom >= 1) ? 1 : zoom/getNumberE0(zoom)) : (isnEMinusX(zoom, 1) ? -zoom/10 : ((zoom > 1) ? -1 : -zoom/getNumberE0(zoom)));
        world.zoom += increment;

        zoomLabel.setText("ZOOM: x" + Math.round(zoom*10E13)/10E13);

        Vector worldMousePositionAfter = world.screenToWorld(mousePosition);
        Vector deltaMouseWorldPosition = new Vector(worldMousePositionBefore, worldMousePositionAfter);

        world.worldOffset.subtract(deltaMouseWorldPosition);
        world.updateAllCorps();
    }

    private void vitesseSimulationListener(ObservableValue<? extends String> a, String o, String n) {
        double newValue;
        try {
            newValue = Double.parseDouble(n);
        } catch (Exception e) {
            newValue = (o != null) ? Double.parseDouble(o) : 1;
        }

        service.vitesseSimulation = newValue;
    }

    private void resetCallback(ActionEvent event) {
        world.reset();

        if(selectedCorps != null) {
            int selectedId = selectedCorps.getId();
            selectedCorps = world.getCorpsActifByID(selectedId);
            selectCorps(selectedCorps);
        }
    }

    private void editCallback(ActionEvent event) {
        if(editButton.isSelected()) {
            editButton.setText("Save");
            playButton.setDisable(true);
            resetButton.setDisable(true);

            showEditTab(true);
            animationService.setValues(0, 200, 10);
            animationService.restart();

            world.reset();
            if(selectedCorps != null) {
                int selectedId = selectedCorps.getId();
                selectedCorps = world.getCorpsActifByID(selectedId);
                selectCorps(selectedCorps);
            }
        } else {
            editButton.setText("Edit");
            playButton.setDisable(false);
            resetButton.setDisable(false);

            showEditTab(false);
        }
    }

    private void pausePlayCallback(ActionEvent event) {
        if (playButton.isSelected()) { // Play
            playButton.setText("Pause");
            editButton.setDisable(true);
            resetButton.setDisable(true);

            service.playService();
            world.resetTimer();
        } else { // Pause
            playButton.setText("Play");
            editButton.setDisable(false);
            resetButton.setDisable(false);

            service.stopService();
        }
    }



    //----------| INSPECTEUR |----------//

    void onCouleurPickerAction(ActionEvent event) {
        try {
            selectedCorps.getCorpsGraphique().setFill(couleurPicker.getValue());
            world.getCorpsDefautByID(selectedCorps.getId()).getCorpsGraphique().setFill(couleurPicker.getValue());
            world.updateCorps(selectedCorps);
        } catch (Exception ignored) {}
    }

    void onMasseTextFieldAction(ActionEvent event) {
        try{
            double newMass = Double.parseDouble(masseTextField.getText());
            selectedCorps.setMasse(newMass);
            world.getCorpsDefautByID(selectedCorps.getId()).setMasse(newMass);
            world.updateCorps(selectedCorps);
        } catch (Exception ignored) {
            masseTextField.setText(String.valueOf(selectedCorps.getMasse()));
        }
    }

    void onNomTextFieldAction(ActionEvent event) {
        try{
            String newName = nomTextField.getText();
            selectedCorps.setNom(newName);
            world.getCorpsDefautByID(selectedCorps.getId()).setNom(newName);
            world.updateCorps(selectedCorps);
        } catch (Exception ignored) {
            nomTextField.setText(selectedCorps.getNom());
        }
    }

    void onPositionXTextFieldAction(ActionEvent event) {
        try {
            Vector newPosition = new Vector(Double.parseDouble(positionXTextField.getText()), selectedCorps.getWorldPosition().y);
            selectedCorps.setWorldPosition(newPosition);
            world.getCorpsDefautByID(selectedCorps.getId()).setWorldPosition(newPosition);
            world.updateCorps(selectedCorps);
        } catch (Exception ignored) {
            positionXTextField.setText(String.valueOf(selectedCorps.getWorldPosition().x));
        }
    }

    void onPositionYTextFieldAction(ActionEvent event) {
        try {
            Vector newPosition = new Vector(selectedCorps.getWorldPosition().x, Double.parseDouble(positionYTextField.getText()));
            selectedCorps.setWorldPosition(newPosition);
            world.getCorpsDefautByID(selectedCorps.getId()).setWorldPosition(newPosition);
            world.updateCorps(selectedCorps);
        } catch (Exception ignored) {
            positionYTextField.setText(String.valueOf(selectedCorps.getWorldPosition().y));
        }
    }

    void onRayonTextFieldAction(ActionEvent event) {
        try {
            double newRayon = Double.parseDouble(rayonTextField.getText());
            selectedCorps.setWorldRayon(newRayon);
            world.getCorpsDefautByID(selectedCorps.getId()).setWorldRayon(newRayon);
            System.out.println(); // NE PAS ENLEVER (TRES IMPORTANT)
            world.updateCorps(selectedCorps);
        } catch (Exception ignored) {
            rayonTextField.setText(String.valueOf(selectedCorps.getWorldRayon()));
        }
    }

    void onVitesseXTextFieldAction(ActionEvent event) {
        try {
            Vector newVitesse = new Vector(Double.parseDouble(vitesseXTextField.getText()), selectedCorps.getVitesse().y);
            selectedCorps.setVitesse(newVitesse);
            world.getCorpsDefautByID(selectedCorps.getId()).setVitesse(newVitesse);
            world.updateCorps(selectedCorps);
        } catch (Exception ignored) {
            vitesseXTextField.setText(String.valueOf(selectedCorps.getVitesse().x));
        }
    }

    void onVitesseYTextFieldAction(ActionEvent event) {
        try {
            Vector newVitesse = new Vector(selectedCorps.getVitesse().x, Double.parseDouble(vitesseYTextField.getText()));
            selectedCorps.setVitesse(newVitesse);
            world.getCorpsDefautByID(selectedCorps.getId()).setVitesse(newVitesse);
            world.updateCorps(selectedCorps);
        } catch (Exception ignored) {
            vitesseYTextField.setText(String.valueOf(selectedCorps.getVitesse().y));
        }
    }

    //----------| AUTRES |----------//

    public void setWorld(World world) {
        this.world = world;
        world.setSpaceAnchorPane(spaceAnchorPane);
        world.loadJson("fichiers/SystemeSolaire.json");
    }

    public void setService(PhysicsService service) {
        this.service = service;
    }

    public void setStatsController(StatsController statsController) {
        this.statsController = statsController;
    }

    private void showEditTab(boolean state) {
        editTab.setManaged(state);
        editTab.setVisible(state);
        ajouterCorpsButton.setDisable(!state);
    }

    public void changeTheme(String rawName) {
        try {
            String style = Objects.requireNonNull(getClass().getResource("../themes/" + rawName + ".css")).toExternalForm();
            root.getStylesheets().clear();
            currentStyle = style;
            root.getStylesheets().add(currentStyle);

            statsController.changeTheme(rawName);

        } catch (NullPointerException exception) {
            System.out.println(rawName + ".css not found");
        }
    }

    public void selectCorps(Corps selectedCorps) {
        this.selectedCorps = selectedCorps;
        nomTextField.setText(selectedCorps.getNom());
        masseTextField.setText(String.valueOf(selectedCorps.getMasse()));
        rayonTextField.setText(String.valueOf(selectedCorps.getWorldRayon()));
        positionXTextField.setText(String.valueOf(selectedCorps.getWorldPosition().x));
        positionYTextField.setText(String.valueOf(selectedCorps.getWorldPosition().y));
        vitesseXTextField.setText(String.valueOf(selectedCorps.getVitesse().x));
        vitesseYTextField.setText(String.valueOf(selectedCorps.getVitesse().y));
        accelerationXTextField.setText(String.valueOf(selectedCorps.getAcceleration().x));
        accelerationYTextField.setText(String.valueOf(selectedCorps.getAcceleration().y));
        couleurPicker.setValue(selectedCorps.getColor());
    }

    public void deselectCorps() {
        this.selectedCorps = null;
        nomTextField.setText("");
        masseTextField.setText("");
        rayonTextField.setText("");
        positionXTextField.setText("");
        positionYTextField.setText("");
        vitesseXTextField.setText("");
        vitesseYTextField.setText("");
        accelerationXTextField.setText("");
        accelerationYTextField.setText("");
        couleurPicker.setValue(Color.WHITE);
    }
}
