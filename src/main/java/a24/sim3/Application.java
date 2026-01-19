package a24.sim3;

import a24.sim3.controller.ApplicationController;
import a24.sim3.controller.StatsController;
import a24.sim3.physics.PhysicsService;
import a24.sim3.simulation.World;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.mariuszgromada.math.mxparser.License;

public class Application extends javafx.application.Application {
    PhysicsService service;
    World world;

    @Override
    public void start(Stage primaryStage) throws Exception {

        world = new World();

        // Setup service

        service = new PhysicsService();
        service.setPeriod(new Duration(0));
        service.setWorld(world);



        // Load fxmls

        FXMLLoader appLoader = new FXMLLoader(this.getClass().getResource("App.fxml"));
        appLoader.load();
        ApplicationController appController = appLoader.getController();

        FXMLLoader statsLoader = new FXMLLoader(this.getClass().getResource("Stats.fxml"));
        statsLoader.load();
        StatsController statsController = statsLoader.getController();
        statsController.setWorld(world);
        world.setStatsController(statsController);

        appController.setStatsController(statsController);
        appController.setWorld(world);



        // Setup primary stage

        Parent appRoot = appLoader.getRoot();
        Scene scene = new Scene(appRoot);
        primaryStage.setScene(scene);

        primaryStage.setTitle("Simulateur de physique dans l'espace 3000");
        primaryStage.setMinWidth(800 + 20);
        primaryStage.setMinHeight(600 + 40);
        primaryStage.setX(40);



        // Setup stats stage

        Parent statsRoot = statsLoader.getRoot();
        Scene statsScene = new Scene(statsRoot);
        Stage statsStage = new Stage();
        statsStage.setScene(statsScene);

        statsStage.setTitle("Stats");
        statsStage.setMinWidth(800 + 20);
        statsStage.setMinHeight(600 + 40);
        statsStage.setX(860);

        primaryStage.setOnCloseRequest(event -> statsStage.close());

        // Afficher stages

        appController.setService(service);
        statsStage.show();
        primaryStage.show();
    }

    public static void main(String[] args) {
        License.iConfirmNonCommercialUse("Cégep Limoilou");
        Application.launch(args);
    }
}