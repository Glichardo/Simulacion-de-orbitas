package src.simulation.physics;

import src.simulation.model.Body;
import src.simulation.model.Vector2D;

import java.util.List;

public class GravityEngine {

    //constante gravitatoria
    public static final double G = 6.674e-11;

    //suavizado
    private static final double EPSILON = 1e6;

    private final List<Body> bodies;

    public GravityEngine(List<Body> bodies) {
        this.bodies = bodies;
    }


    public void step(double dt) {
        int n = bodies.size();

        // actual
        Vector2D[] positions = new Vector2D[n];
        Vector2D[] velocities = new Vector2D[n];
        for (int i = 0; i < n; i++) {
            positions[i]  = bodies.get(i).getPosition();
            velocities[i] = bodies.get(i).getVelocity();
        }

        // k1
        Vector2D[] ap = computeAccelerations(positions);
        Vector2D[] k1pos = velocities;
        Vector2D[] k1vel = ap;

        // k2
        Vector2D[] pos2 = advance(positions,  k1pos, dt / 2);
        Vector2D[] vel2 = advance(velocities, k1vel, dt / 2);
        Vector2D[] a2   = computeAccelerations(pos2);
        Vector2D[] k2pos = vel2;
        Vector2D[] k2vel = a2;

        // k3
        Vector2D[] pos3 = advance(positions,  k2pos, dt / 2);
        Vector2D[] vel3 = advance(velocities, k2vel, dt / 2);
        Vector2D[] a3   = computeAccelerations(pos3);
        Vector2D[] k3pos = vel3;
        Vector2D[] k3vel = a3;

        // k4
        Vector2D[] pos4 = advance(positions,  k3pos, dt);
        Vector2D[] vel4 = advance(velocities, k3vel, dt);
        Vector2D[] a4   = computeAccelerations(pos4);
        Vector2D[] k4pos = vel4;
        Vector2D[] k4vel = a4;

        // combinacion
        for (int i = 0; i < n; i++) {
            Vector2D newPos = positions[i].add(
                weightedSum(k1pos[i], k2pos[i], k3pos[i], k4pos[i]).scale(dt / 6.0)
            );
            Vector2D newVel = velocities[i].add(
                weightedSum(k1vel[i], k2vel[i], k3vel[i], k4vel[i]).scale(dt / 6.0)
            );

            bodies.get(i).recordTrail();
            bodies.get(i).setPosition(newPos);
            bodies.get(i).setVelocity(newVel);
        }
    }


    private Vector2D[] computeAccelerations(Vector2D[] positions) {
        int n = positions.length;
        Vector2D[] accelerations = new Vector2D[n];

        for (int i = 0; i < n; i++) {
            accelerations[i] = Vector2D.ZERO;
        }

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                Vector2D rij  = positions[j].subtract(positions[i]);
                double distSq = rij.magnitudeSquared() + EPSILON * EPSILON;
                double dist   = Math.sqrt(distSq);

                // Magnitude of acceleration: G * m / r²
                double forceMag_i = G * bodies.get(j).getMass() / distSq;
                double forceMag_j = G * bodies.get(i).getMass() / distSq;

                // Direction: unit vector along rij
                Vector2D direction = rij.scale(1.0 / dist);

                accelerations[i] = accelerations[i].add(direction.scale(forceMag_i));
                accelerations[j] = accelerations[j].add(direction.scale(-forceMag_j));
            }
        }

        return accelerations;

        //mismamente, no soy físico
    }

    private Vector2D[] advance(Vector2D[] state, Vector2D[] slopes, double dt) {
        Vector2D[] result = new Vector2D[state.length];
        for (int i = 0; i < state.length; i++) {
            result[i] = state[i].add(slopes[i].scale(dt));
        }
        return result;
    }


    private Vector2D weightedSum(Vector2D k1, Vector2D k2, Vector2D k3, Vector2D k4) {
        return k1.add(k2.scale(2)).add(k3.scale(2)).add(k4);
    }



    /**
     * energia mecanica total del sistema: E = KE + PE
     *
     * KE = Σ 3/2 * m * v²
     * PE = Σ_{i<j} -G * m_i * m_j / r_ij
     *
     * fuente: mi querido profe de física de 2º de bachillerato
     */

    public double totalEnergy() {
        double ke = 0;
        double pe = 0;

        for (Body b : bodies) {
            ke += 0.5 * b.getMass() * b.getVelocity().magnitudeSquared();
        }

        for (int i = 0; i < bodies.size(); i++) {
            for (int j = i + 1; j < bodies.size(); j++) {
                double r = bodies.get(i).getPosition()
                                 .subtract(bodies.get(j).getPosition())
                                 .magnitude();
                pe += -G * bodies.get(i).getMass() * bodies.get(j).getMass() / r;
            }
        }

        return ke + pe;
    }
}
