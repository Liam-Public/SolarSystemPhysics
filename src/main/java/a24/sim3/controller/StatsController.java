package a24.sim3.controller;

import a24.sim3.simulation.Corps;
import a24.sim3.Utils.CorpsStats;
import a24.sim3.physics.Vector;
import a24.sim3.simulation.World;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.util.Map;
import java.util.Objects;

public class StatsController {

    World world;
    public String currentStyle;

    @FXML private GridPane root;

    @FXML private TableView<CorpsStats> corpsHistoryTable;
    @FXML private LineChart<Double, Double> graph;
    @FXML private ToggleGroup ChoixGraph;

    @FXML private TableColumn<CorpsStats, Long> tempsColonne;
    @FXML private TableColumn<CorpsStats, Vector> positionColonne;
    @FXML private TableColumn<CorpsStats, Vector> vitesseColonne;
    @FXML private TableColumn<CorpsStats, Vector> accelerationColonne;

    @FXML private TextField masseTextField;
    @FXML private TextField nomTextField;
    @FXML private TextField rayonTextField;

    @FXML private ComboBox<String> graphiqueXComboBox;
    @FXML private ComboBox<String> graphiqueYComboBox;

    private GridPane listViewRoot;
    private ListViewWindowController listViewWindowController;
    private ListView<CorpsStats> listView;

    private boolean aEfface = false;

    Corps focus;
    private int compteurAjoutPoint;

    private boolean listeEstUtilisee;

    XYChart.Series<Double, Double> serie = new XYChart.Series<>();

    @FXML
    void initialize() {
        listeEstUtilisee = false;
        createTableView();
        createGraph();
        changeTheme("DarkTheme");

        graphiqueXComboBox.getItems().addAll(
                "Position",
                "Vitesse",
                "Acceleration"
        );
        graphiqueYComboBox.getItems().addAll(
                "X",
                "Y",
                "Norme"
        );

        graphiqueXComboBox.getSelectionModel().select("Position");
        graphiqueYComboBox.getSelectionModel().select("Y");

        try {
            FXMLLoader fxmlLoader = new FXMLLoader(this.getClass().getResource("../ListViewWindow.fxml"));
            Parent listViewRoot = fxmlLoader.load();
            listViewRoot.getStylesheets().add(currentStyle);

            listViewWindowController = fxmlLoader.getController();
            listViewWindowController.initializeCellFactory(this);
            listView = listViewWindowController.getListView();
            this.listViewRoot = fxmlLoader.getRoot();

        } catch (Exception exception) {
            System.out.println(exception.getMessage());
        }

    }

    //----------| CALLBACKS |----------//

    @FXML
    void changeDonneesGraph(ActionEvent event) {
        serie.getData().clear();
        if (!world.corpsHistorique.isEmpty())
            for (CorpsStats corpsStats : world.corpsHistorique.get(focus.getId())) {
            ajouterLeBonTypeDeDonnee(corpsStats);
        }
    }

    @FXML
    void toggleActionGraph(ActionEvent event) {
        System.out.println(ChoixGraph.getSelectedToggle().getProperties().get("text"));
    }

    @FXML
    void openCustomCellListView(ActionEvent event) {
        if (listeEstUtilisee) {
            root.getChildren().remove(listViewRoot);
            root.add(corpsHistoryTable, 0, 1);
        } else {
            root.getChildren().remove(corpsHistoryTable);
            root.add(listViewRoot, 0, 1);
        }
        listeEstUtilisee = !listeEstUtilisee;
        updateTable();
    }

    @FXML
    void clearAction(ActionEvent event) {
        try {
            world.corpsHistorique.get(focus.getId()).clear();
        }catch (Exception ignored) {}
    }



    //----------| AUTRES |----------//

    private void createGraph() {
        graph.getData().add(serie);
        graph.setLegendVisible(false);
        graph.setCreateSymbols(false);
    }

    public void resetGraph() {
        serie.getData().clear();
    }

    public void createTableView() {
        tempsColonne.setCellValueFactory(new PropertyValueFactory<>("temps"));
        positionColonne.setCellValueFactory(new PropertyValueFactory<>("position"));
        vitesseColonne.setCellValueFactory(new PropertyValueFactory<>("vitesse"));
        accelerationColonne.setCellValueFactory(new PropertyValueFactory<>("acceleration"));
    }

    public void updateTable() {
        if (listeEstUtilisee) {
            //ListView les custom cells
            listView.getItems().clear();
            for (Map.Entry<Integer, ObservableList<CorpsStats>> entry : world.corpsHistorique.entrySet()) {
                ObservableList<CorpsStats> corpsStats = entry.getValue();
                if (!corpsStats.isEmpty()) listViewWindowController.ajoute((corpsStats.get((corpsStats.size() - 1))));
            }
            listView.refresh();
        } else {
            corpsHistoryTable.refresh();
        }

        //LineChart le graphique
        if (focus != null && !world.corpsHistorique.isEmpty() && compteurAjoutPoint >= 5) {
            try{
                ajouterLeBonTypeDeDonnee(world.corpsHistorique.get(focus.getId()).get(world.corpsHistorique.get(focus.getId()).size() - 1));
                compteurAjoutPoint = 0;
                if (!aEfface) {
                    for (Map.Entry<Integer, ObservableList<CorpsStats>> entry : world.corpsHistorique.entrySet()) {
                        (entry.getValue()).remove(0);
                        changeDonneesGraph(new ActionEvent());
                        aEfface = true;
                    }
                }
            }catch (Exception ignored) {}
        } else compteurAjoutPoint++;

    }

    private void ajouterLeBonTypeDeDonnee(CorpsStats corpsSelected) {
        switch (graphiqueXComboBox.getSelectionModel().getSelectedItem()) {
            case "Position" -> ajouterAuGraph(corpsSelected.getTemps(), switch (graphiqueYComboBox.getSelectionModel().getSelectedItem()) {
                case "Norme" -> corpsSelected.getPosition().getLength();
                case "X" -> corpsSelected.getPosition().x;
                case "Y" -> corpsSelected.getPosition().y;
                default -> 0.0;
            });
            case "Vitesse" -> ajouterAuGraph(corpsSelected.getTemps(), switch (graphiqueYComboBox.getSelectionModel().getSelectedItem()) {
                case "Norme" -> corpsSelected.getVitesse().getLength();
                case "X" -> corpsSelected.getVitesse().x;
                case "Y" -> corpsSelected.getVitesse().y;
                default -> 0.0;
            });
            case "Acceleration" -> ajouterAuGraph(corpsSelected.getTemps(), switch (graphiqueYComboBox.getSelectionModel().getSelectedItem()) {
                case "Norme" -> corpsSelected.getAcceleration().getLength();
                case "X" -> corpsSelected.getAcceleration().x;
                case "Y" -> corpsSelected.getAcceleration().y;
                default -> 0.0;
            });
        }
    }

    private void ajouterAuGraph(double time, double data) {
        serie.getData().add(new XYChart.Data<>(time, data));
    }

    public void changeTheme(String rawName) {
        try {
            String style = Objects.requireNonNull(getClass().getResource("../themes/" + rawName + ".css")).toExternalForm();
            root.getStylesheets().clear();
            currentStyle = style;
            root.getStylesheets().add(currentStyle);

            listViewRoot.getStylesheets().clear();
            listViewRoot.getStylesheets().add(currentStyle);

            listView.refresh();

        } catch (NullPointerException exception) {
            System.out.println(rawName + ".css not found");
        }
    }

    public void refresh() {
        nomTextField.setText(focus.getNom());
        masseTextField.setText(String.valueOf(focus.getMasse()));
        rayonTextField.setText(String.valueOf(focus.getWorldRayon()));
    }



    private static TableCell<CorpsStats, Vector> vectorCellFactory(TableColumn<CorpsStats, Vector> column) {
        return new TableCell<CorpsStats, Vector>() {
            @Override
            protected void updateItem(Vector item, boolean empty) {
                super.updateItem(item, empty);

                if (item == null || empty) {
                    setText(null);
                    setStyle("");
                } else {
                    // Format date.
                    setText(item.toString());
                }
            }
        };
    }



    //----------| GETTERS |----------//

    public Parent getRoot() {
        return root;
    }

    public World getWorld() {
        return world;
    }

    //----------| SETTER |----------//

    public void setFocus(Corps focus) {

        this.focus = focus;
        nomTextField.setText(focus.getNom());
        masseTextField.setText(String.valueOf(focus.getMasse()));
        rayonTextField.setText(String.valueOf(focus.getWorldRayon()));

        corpsHistoryTable.setItems(world.corpsHistorique.get(focus.getId()));
        serie.getData().clear();
        for (CorpsStats corpsStats : world.corpsHistorique.get(focus.getId())) {
            ajouterLeBonTypeDeDonnee(corpsStats);
        }
    }

    public void setWorld(World world) {
        this.world = world;
        openCustomCellListView(new ActionEvent());
    }
}

