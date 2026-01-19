package a24.sim3.controller;

import a24.sim3.Utils.CorpsCell;
import a24.sim3.Utils.CorpsStats;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;

public class ListViewWindowController {
    @FXML private ListView<CorpsStats> listView;

    public void initializeCellFactory(StatsController statsController) {
        listView.setCellFactory(e -> new CorpsCell(statsController));
    }

    public void ajoute(CorpsStats corpsStats) {
        listView.getItems().add(corpsStats);
        listView.refresh();
    }

    public ListView<CorpsStats> getListView() {
        return listView;
    }
}
