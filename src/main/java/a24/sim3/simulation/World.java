package a24.sim3.simulation;

import a24.sim3.Utils.CorpsStats;
import a24.sim3.controller.StatsController;
import a24.sim3.physics.MoteurCalcul;
import a24.sim3.physics.Vector;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class World {
    List<Corps> corpsDefautList;
    List<Corps> corpsActifList;
    public Map<Integer, ObservableList<CorpsStats>> corpsHistorique;

    public Vector worldOffset;
    public double zoom;

    long totalTimeMilli;
    long lastTimeMilli;

    StatsController statsController;
    AnchorPane spaceAnchorPane;

    public World() {
        corpsDefautList = new ArrayList<>();
        corpsActifList = new ArrayList<>();
        corpsHistorique = Collections.synchronizedMap(new HashMap<>());

        zoom = 6E-11;
        worldOffset = new Vector(-4.767E12, -4.733E12);

        totalTimeMilli = 0;
        lastTimeMilli = System.currentTimeMillis();
    }


    /**Reset le monde a ses valeurs de bases*/
    public void reset() {
        clearCorpsActifs();
        corpsHistorique.clear();

        for(Corps corps : corpsDefautList) {
            Corps corpsClone = (Corps) corps.clone();
            corpsClone.getCorpsGraphique().setVisible(true);

            AnchorPane parent = (AnchorPane) corps.getCorpsGraphique().getParent();
            parent.getChildren().add(corpsClone.getCorpsGraphique());
            corpsHistorique.put(corpsClone.getId(), FXCollections.observableList(Collections.synchronizedList(new ArrayList<>())));
            corpsHistorique.get(corpsClone.getId()).add(new CorpsStats(corpsClone, 0));

            statsController.updateTable();
            corpsActifList.add(corpsClone);
        }

        updateAllCorps();

        totalTimeMilli = 0;
        lastTimeMilli = System.currentTimeMillis();
        statsController.resetGraph();
    }

    public void resetTimer() {
        lastTimeMilli = System.currentTimeMillis();
    }

    /**Clear les corps de la liste des corps actifs*/
    public void clearCorpsActifs() {
        clearList(corpsActifList);
    }

    /**Clear les corps de la liste des corps par défaut (ceux qui gardent leurs valeurs initiales)*/
    public void clearCorpsDefauts() {
        clearList(corpsDefautList);
    }

    private void clearList(List<Corps> corpsList) {
        for(Corps corps : corpsList) {
            AnchorPane parent = (AnchorPane) corps.getCorpsGraphique().getParent();
            parent.getChildren().remove(corps.getCorpsGraphique());
        }
        corpsList.clear();
    }

    /**
     * Update l'affichage d'un corps
     * @param corps
     */
    public void updateCorps(Corps corps) {
        Vector corpsScreenPosition = worldToScreen(corps.getWorldPosition());
        corps.setScreenPosition(corpsScreenPosition);

        double newRayon = corps.getWorldRayon() * zoom;
        corps.setScreenRayon(Math.max(newRayon, 2)); // le rayon ne va pas en dessous de 2
    }

    public void updateTable() {
        long currentTimeMilli = System.currentTimeMillis();
        long deltaTimeMilly = currentTimeMilli - lastTimeMilli;
        totalTimeMilli += deltaTimeMilly;
        lastTimeMilli = currentTimeMilli;

        for(Corps corps : corpsActifList)
            corpsHistorique.get(corps.getId()).add(new CorpsStats(corps, totalTimeMilli / 1000.0));

        statsController.updateTable();
    }

    /**Update l'affichage de tous les corps*/
    public void updateAllCorps() {
        for(Corps corps : corpsActifList)
            updateCorps(corps);
    }

    /**
     * Rajoute un corps au monde (pas visible avant le reset)
     * @param corps
     */
    public void addCorps(Corps corps) {
        corps.getCorpsGraphique().setVisible(false);
        spaceAnchorPane.getChildren().add(corps.getCorpsGraphique());
        corpsDefautList.add(corps);
    }

    public void removeCorps(Corps corps) {
        spaceAnchorPane.getChildren().remove(corps.getCorpsGraphique());
        corpsDefautList.remove(corps);
        corpsActifList.remove(corps);
    }

    /**
     * Exporte les corps par défauts (ceux qui ne sont pas modifiés) en fichier JSON
     * @return un JSONArray des corps par défauts
     */
    public JSONArray exportAsJson() {
        JSONArray jsonArray = new JSONArray();

        for(Corps corps : corpsDefautList) {
            Map<String, Object> corpsData = new HashMap<>();
            corpsData.put("name", corps.getNom());
            corpsData.put("mass", corps.getMasse());
            corpsData.put("radius", corps.getWorldRayon());

            Vector position = corps.getWorldPosition();
            corpsData.put("positionX", position.x);
            corpsData.put("positionY", position.y);

            Vector vitesse = corps.getVitesse();
            corpsData.put("vitesseX", vitesse.x);
            corpsData.put("vitesseY", vitesse.y);

            Color corpsColor = (Color) corps.getCorpsGraphique().getFill();
            corpsData.put("color", corpsColor.toString());

            jsonArray.put(corpsData);
        }

        return jsonArray;
    }

    /**
     * Load les corps du fichier JSON trouvé au path donné dans la liste des corps
     * @param filePath
     */
    public void loadJson(String filePath) {
        try {
            FileReader fileReader = new FileReader(filePath);
            JSONArray jsonArray = new JSONArray(new JSONTokener(fileReader));
            clearCorpsActifs();
            clearCorpsDefauts();

            for(int i = 0; i < jsonArray.length(); i++) {
                JSONObject corpsData = jsonArray.getJSONObject(i);

                double r = Integer.valueOf(corpsData.getString("color").substring(2, 4), 16) / 255.0;
                double g = Integer.valueOf(corpsData.getString("color").substring(4, 6), 16) / 255.0;
                double b = Integer.valueOf(corpsData.getString("color").substring(6, 8), 16) / 255.0;
                double a = Integer.valueOf(corpsData.getString("color").substring(8, 10), 16) / 255.0;

                Corps corps = new Corps(
                        corpsData.getString("name"),
                        new Vector(corpsData.getDouble("positionX"), corpsData.getDouble("positionY")),
                        new Vector(corpsData.getDouble("vitesseX"), corpsData.getDouble("vitesseY")),
                        corpsData.getDouble("mass"),
                        corpsData.getDouble("radius"),
                        new Color(r, g, b, a)
                );
                addCorps(corps);
            }
        } catch (IOException ignored) {}

        reset();
    }

    //----------| SETTERS |----------//

    public void setStatsController(StatsController statsController) {
        this.statsController = statsController;
    }

    public void setSpaceAnchorPane(AnchorPane spaceAnchorPane) {
        this.spaceAnchorPane = spaceAnchorPane;
    }

    //----------| GETTERS |----------//

    /**@return La liste de tous les corps actifs*/
    public List<Corps> getCorps() {
        return corpsActifList;
    }

    /**
     * Retourne le corps dans la liste des corps par actifs avec l'id donné
     * @param id
     * @return Corps avec l'id donné
     */
    public Corps getCorpsActifByID(int id) {
        for(Corps corps : corpsActifList)
            if(corps.getId() == id)
                return corps;
        return null;
    }

    /**
     * Retourne le corps dans la liste des corps par défauts avec l'id donné
     * @param id
     * @return Corps avec l'id donné
     */
    public Corps getCorpsDefautByID(int id) {
        for(Corps corps : corpsDefautList)
            if(corps.getId() == id)
                return corps;
        return null;
    }

    /**
     * @param corps
     * @return L'historique du corps fourni
     */
    public ObservableList<CorpsStats> getCorpsHistorique(Corps corps) {
        return corpsHistorique.get(corps.getId());
    }

    //----------| MANIPULATION DE COORDONNÉE |----------//

    /**
     * Convertie une coordonnée dans l'espace de l'écran en une coordonnée dans l'espace du monde
     * @param screenPosition coordonnée dans l'espace de l'écran
     * @return coordonnée dans l'espace du monde
     */
    public Vector screenToWorld(Vector screenPosition) {
        Vector worldPosition = (Vector) screenPosition.clone();
        worldPosition.divide(zoom);
        worldPosition.add(worldOffset);
        return worldPosition;
    }

    /**
     * Convertie une coordonnée dans l'espace du monde en une coordonnée dans l'espace de l'écran
     * @param worldPosition coordonnée dans l'espace du monde
     * @return coordonnée dans l'espace de l'écran
     */
    public Vector worldToScreen(Vector worldPosition) {
        Vector screenPosition = (Vector) worldPosition.clone();
        screenPosition.subtract(worldOffset);
        screenPosition.multiply(zoom);
        return screenPosition;
    }
}
