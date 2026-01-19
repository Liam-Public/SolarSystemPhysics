package a24.sim3.Utils;

import a24.sim3.controller.StatsController;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;

import java.io.IOException;
import java.text.DecimalFormat;

public class CorpsCell extends ListCell<CorpsStats> {

    @FXML private Label accAngle;
    @FXML private Label accNorme;
    @FXML private Label accX;
    @FXML private Label accY;
    @FXML private Label nom;
    @FXML private Label posAngle;
    @FXML private Label posNorme;
    @FXML private Label posX;
    @FXML private Label posY;
    @FXML private Label vitAngle;
    @FXML private Label vitNorme;
    @FXML private Label vitX;
    @FXML private Label vitY;

    private StatsController statsController;
    private int id;

    private Parent cellRoot;

    public CorpsCell(StatsController statsController) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(this.getClass().getResource("../celluleCustom.fxml"));
            fxmlLoader.setController(this);
            cellRoot = fxmlLoader.load();
        } catch (IOException e) {
            System.out.println(e.getMessage());
            System.out.println("error");
        }

        this.statsController = statsController;
        selectedProperty().addListener((a, o, n) -> statsController.setFocus(statsController.getWorld().getCorpsActifByID(id)));
    }

    public int getCorpsId() {
        return id;
    }

    @Override
    public void updateItem(CorpsStats corpsStats, boolean empty) {
        super.updateItem(corpsStats, empty);

        if (corpsStats == null || empty) {
            setGraphic(null);
        } else {
            DecimalFormat decimalFormat = new DecimalFormat("0.000E0");
            id = corpsStats.getId();

            cellRoot.getStylesheets().clear();
            cellRoot.getStylesheets().add(statsController.currentStyle);

            nom.setText(corpsStats.getNom());

            posX.setText(decimalFormat.format(corpsStats.getPosition().x));
            posY.setText(decimalFormat.format(corpsStats.getPosition().y));
            posNorme.setText(decimalFormat.format(corpsStats.getPosition().getLength()));
            posAngle.setText(decimalFormat.format(corpsStats.getPosition().getAngle()));

            vitX.setText(decimalFormat.format(corpsStats.getVitesse().x));
            vitY.setText(decimalFormat.format(corpsStats.getVitesse().y));
            vitNorme.setText(decimalFormat.format(corpsStats.getVitesse().getLength()));
            vitAngle.setText(decimalFormat.format(corpsStats.getVitesse().getAngle()));

            accX.setText(decimalFormat.format(corpsStats.getAcceleration().x));
            accY.setText(decimalFormat.format(corpsStats.getAcceleration().y));
            accNorme.setText(decimalFormat.format(corpsStats.getAcceleration().getLength()));
            accAngle.setText(decimalFormat.format(corpsStats.getAcceleration().getAngle()));

            setGraphic(cellRoot);
        }
    }
}
