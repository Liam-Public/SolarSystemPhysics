package a24.sim3.Utils;

import a24.sim3.simulation.Corps;
import a24.sim3.physics.Vector;

public class CorpsStats implements Comparable<CorpsStats>{ //TODO implements Observable
    private final int id;
    private final String nom;
    private final double masse;
    private final double rayon;
    private final double temps;

    private final Vector position;
    private final Vector vitesse;
    private final Vector acceleration;

    public CorpsStats(Corps corps, double temps) {
        this.id = corps.getId();
        this.nom = corps.getNom();
        this.masse = corps.getMasse();
        this.rayon = corps.getWorldRayon();
        this.temps = temps;

        this.position = (Vector) corps.getWorldPosition().clone();
        this.vitesse = (Vector) corps.getVitesse().clone();
        this.acceleration = (Vector) corps.getAcceleration().clone();
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public double getMasse() {
        return masse;
    }

    public double getRayon() {
        return rayon;
    }

    public Vector getPosition() {
        return position;
    }

    public Vector getVitesse() {
        return vitesse;
    }

    public Vector getAcceleration() {
        return acceleration;
    }

    public double getTemps() {
        return temps;
    }

    @Override
    public String toString() {
        return "CorpsStats{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", masse=" + masse +
                ", rayon=" + rayon +
                ", position=" + position +
                ", vitesse=" + vitesse +
                ", acceleration=" + acceleration +
                '}';
    }

    @Override
    public int compareTo(CorpsStats o) {
        return (int)(temps - o.temps);
    }
}
