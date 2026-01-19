package a24.sim3.physics;

import a24.sim3.simulation.Corps;
import a24.sim3.simulation.World;
import javafx.application.Platform;
import javafx.concurrent.ScheduledService;
import javafx.concurrent.Task;

/** Contient la liste des corps et gère les calculs entre eux. */
public class PhysicsService extends ScheduledService<Void> {
    World world;

    private long lastTime;
    public double vitesseSimulation;

    @Override
    protected Task<Void> createTask() {
        return new SpaceTask();
    }

    public PhysicsService() {
        lastTime = System.currentTimeMillis();
        vitesseSimulation = 1;
    }

    /**Active le service*/
    public void playService() {
        lastTime = System.currentTimeMillis();
        restart();
    }

    /**Arrête le service*/
    public void stopService() {
        cancel();
    }

    public void setWorld(World world) {
        this.world = world;
    }

    private void calculerForces(long dt) {

        for(Corps self : world.getCorps()) {
            MoteurCalcul moteurCalcul = self.getMoteurCalcul();
            Vector acceleration = new Vector();
            self.setdt(dt / 1000.0 * vitesseSimulation);

            for(Corps target : world.getCorps()) {
                if(self.equals(target)) continue;

                Vector Fg = self.calculerForceGravitationelle(target);
                acceleration.x += Fg.x / self.getMasse();
                acceleration.y += Fg.y / self.getMasse();
            }

            // update les paramètres du corps
            self.setAcceleration(acceleration);
            self.setVitesse(new Vector(moteurCalcul.calcule("vx"), moteurCalcul.calcule("vy")));
            self.setWorldPosition(new Vector(moteurCalcul.calcule("x"), moteurCalcul.calcule("y")));


            world.updateCorps(self);
        }
    }



    public class SpaceTask extends Task<Void> {

        @Override
        protected Void call() {
            long currentTime = System.currentTimeMillis();
            long dt = currentTime - lastTime;
            lastTime = currentTime;

            calculerForces(dt);
            Platform.runLater(() -> world.updateTable());

            return null;
        }
    }
}
