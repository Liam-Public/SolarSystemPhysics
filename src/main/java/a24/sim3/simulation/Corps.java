package a24.sim3.simulation;

import a24.sim3.physics.MoteurCalcul;
import a24.sim3.physics.Vector;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class Corps implements Cloneable{

    String nom;
    Circle corpsGraphique;
    double masse; //kg
    double rayon; //km
    MoteurCalcul moteurCalcul;

    private static int idCount = 0;
    private int id;

    public Corps(String nom, Vector position, Vector vitesse, double masse, double rayon, Color color) {
        this.id = idCount++;
        this.nom = nom;
        this.corpsGraphique = new Circle(rayon, color);
        this.corpsGraphique.setSmooth(true);

        moteurCalcul = new MoteurCalcul();
        moteurCalcul.ajouteEquations(
                "Fg=G*m*M/r^2",
                "vx=Vx+Ax*dt",
                "x=X+Vx*dt+0.5*Ax*dt^2",
                "vy=Vy+Ay*dt",
                "y=Y+Vy*dt+0.5*Ay*dt^2",

                "T=(a*pi^2*r^3/(G*m)^0.5", //pour satellites TODO à revoir...
                "Vorb=(G*m/r)^0.5", //pour les satellites, mais genre lune -> terre -> soleil -> trou noir
                "Vescape=(2*G*m/r)^0.5" //pour satellites TODO discuter de ce qui est un satellite et comment on gère ça
        );
        moteurCalcul.ajouteVariablePermanente("X", position.x);
        moteurCalcul.ajouteVariablePermanente("Y", position.y);
        moteurCalcul.ajouteVariablePermanente("Vx", vitesse.x);
        moteurCalcul.ajouteVariablePermanente("Vy", vitesse.y);
        moteurCalcul.ajouteVariablePermanente("Ax", vitesse.x);
        moteurCalcul.ajouteVariablePermanente("Ay", vitesse.y);
        moteurCalcul.ajouteVariablePermanente("m", masse);

        moteurCalcul.setValeurVariable("G", 6.67430 * Math.pow(10, -11));
        moteurCalcul.setValeurVariable("pi", Math.PI);

        setWorldPosition(position);
        setWorldRayon(rayon);
    }

    public Corps() {
        this("", new Vector(), new Vector(), 1, 10, Color.WHITE);
        setNom("Corps #" + id);
    }



    //----------| SETTERS |----------//

    public void setNom(String nom) {
        this.nom = nom;
    }

    /** @param worldPosition position relative au monde (m) */
    public void setWorldPosition(Vector worldPosition) {
        moteurCalcul.setValeurVariable("X", worldPosition.x);
        moteurCalcul.setValeurVariable("Y", worldPosition.y);
    }

    /** @param screenPosition position relative à l'écran (px) */
    public void setScreenPosition(Vector screenPosition) {
        corpsGraphique.setCenterX(screenPosition.x);
        corpsGraphique.setCenterY(screenPosition.y);
    }

    /** @param vitesse en m/s */
    public void setVitesse(Vector vitesse) {
        moteurCalcul.setValeurVariable("Vx", vitesse.x);
        moteurCalcul.setValeurVariable("Vy", vitesse.y);
    }

    /** @param acceleration en m/s^2 */
    public void setAcceleration(Vector acceleration) {
        moteurCalcul.setValeurVariable("Ax", acceleration.x);
        moteurCalcul.setValeurVariable("Ay", acceleration.y);
    }

    /** @param masse en kg*/
    public void setMasse(double masse) {
        moteurCalcul.setValeurVariable("m", masse);
    }

    /** @param rayon rayon en unité du monde (m) */
    public void setWorldRayon(double rayon) {
        this.rayon = rayon;
    }

    /** @param rayon rayon en unité de l'écran (px) */
    public void setScreenRayon(double rayon) {
        corpsGraphique.setRadius(rayon);
    }

    /** @param dt variation du temps*/
    public void setdt(double dt) {
        moteurCalcul.setValeurVariable("dt", dt);
    }

    /**
     * Set les variables nécessaires pour faire le calcule de force gravitationnelle avec un autre corps
     * @param target Autre corps avec qui faire le calcul de force gravitationnelle
     * @return La force gravitationnelle calculée
     */
    public Vector calculerForceGravitationelle(Corps target) {
        double distance = getWorldPosition().getDistance(target.getWorldPosition());
        moteurCalcul.setValeurVariable("r", distance);
        moteurCalcul.setValeurVariable("M", target.getMasse());

        double Fg = moteurCalcul.calcule("Fg");
        double angle = new Vector(getWorldPosition(), target.getWorldPosition()).getAngle();
        return new Vector(Fg * Math.cos(angle), Fg * Math.sin(angle));
    }

    //----------| GETTERS |----------//

    public String getNom() {
        return nom;
    }

    public Vector getWorldPosition() {
        return new Vector(moteurCalcul.getVariableValue("X"), moteurCalcul.getVariableValue("Y"));
    }

    public Vector getScreenPosition() {
        return new Vector(corpsGraphique.getCenterX(), corpsGraphique.getCenterY());
    }

    public Vector getVitesse() {
        return new Vector(moteurCalcul.getVariableValue("Vx"), moteurCalcul.getVariableValue("Vy"));
    }

    public Vector getAcceleration() {
        return new Vector(moteurCalcul.getVariableValue("Ax"), moteurCalcul.getVariableValue("Ay"));
    }

    public double getMasse() {
        return moteurCalcul.getVariableValue("m");
    }

    public double getWorldRayon() {
        return rayon;
    }

    public double getScreenRayon() {
        return corpsGraphique.getRadius();
    }

    public Circle getCorpsGraphique() {
        return corpsGraphique;
    }

    public int getId() {
        return id;
    }

    public MoteurCalcul getMoteurCalcul() {
        return moteurCalcul;
    }

    public Color getColor() {
        return (Color) corpsGraphique.getFill();
    }



    //----------| OVERRIDES |----------//

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Corps corps = (Corps) o;
        return id == corps.id;
    }

    @Override
    protected Object clone() {
        Corps corps = new Corps(
                nom,
                (Vector) getWorldPosition().clone(),
                (Vector) getVitesse().clone(),
                getMasse(),
                getWorldRayon(),
                getColor()
        );

        corps.id = id;
        return corps;
    }

    @Override
    public int hashCode() {
        int result = nom.hashCode();
        result = 31 * result + getWorldPosition().hashCode();
        result = 31 * result + getVitesse().hashCode();
        result = 31 * result + Double.hashCode(masse);
        return result;
    }

    @Override
    public String toString() {
        return "Corps{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                '}';
    }
}
