package src.simulation.physics;
import lombok.Getter;
import src.simulation.model.Body;
import src.simulation.model.Vector2D;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * simulacion
 *
 * datos reales a simulacion:
 *  distancia: 1 AU = 1.496 × 10¹¹ m
 *  masa: Solar mass = 1.989 × 10³⁰ kg
 *
 * velocidades iniciales de las orbitas:
 *   v_circular = √(G * M_sun / r)
 */

public class Simulation {

    // constantes
    public static final double AU          = 1.496e11;   // metros por AU
    public static final double SOLAR_MASS  = 1.989e30;   // kg

    // avance de 6h en segundos
    private static final double DT = 6 * 3600;

    @Getter
    private final List<Body> bodies;
    private final GravityEngine engine;
    @Getter
    private double elapsedSeconds;

    public Simulation() {
        bodies         = new ArrayList<>();
        elapsedSeconds = 0;
        initBodies();
        engine = new GravityEngine(bodies);
    }

    private void initBodies() {

        // sol
        bodies.add(new Body(
            "Sun",
            SOLAR_MASS,
            15,
            new Color(255, 220, 50),
            Vector2D.ZERO,
            Vector2D.ZERO
        ));

        // mercurio
        double rMercury = 0.387 * AU;
        bodies.add(new Body(
            "Mercury",
            3.285e23,
            4,
            new Color(180, 180, 180),
            new Vector2D(rMercury, 0),
            new Vector2D(0, circularOrbitVelocity(rMercury))
        ));

        // venus
        double rVenus = 0.723 * AU;
        bodies.add(new Body(
            "Venus",
            4.867e24,
            6,
            new Color(230, 180, 80),
            new Vector2D(rVenus, 0),
            new Vector2D(0, circularOrbitVelocity(rVenus))
        ));

        // tierra
        double rEarth = 1.0 * AU;
        bodies.add(new Body(
            "Earth",
            5.972e24,
            7,
            new Color(70, 130, 200),
            new Vector2D(rEarth, 0),
            new Vector2D(0, circularOrbitVelocity(rEarth))
        ));

        // marte
        double rMars = 1.524 * AU;
        bodies.add(new Body(
            "Mars",
            6.39e23,
            5,
            new Color(200, 80, 40),
            new Vector2D(rMars, 0),
            new Vector2D(0, circularOrbitVelocity(rMars))
        ));

        // jupiter
        double rJupiter = 5.2 * AU;
        bodies.add(new Body(
            "Jupiter",
            1.898e27,
            12,
            new Color(200, 150, 100),
            new Vector2D(rJupiter, 0),
            new Vector2D(0, circularOrbitVelocity(rJupiter))
        ));
    }

    /**
     * velocidad orbital: v = √(G·M / r)
     *
     * igualando fuerza gravitacional con fuerza centrifuga:
     *  G·M·m / r² = m·v² / r → v = √(G·M / r)
     *
     * fuente: mi querido profe de física de 2º de bachillerato
     * ángel, si estás leyendo esto: gracias por hacerme amar la física
     */
    private double circularOrbitVelocity(double radius) {
        return Math.sqrt(GravityEngine.G * SOLAR_MASS / radius);
    }

    //simulacion

    //avance de la simulacion
    public void step() {
        engine.step(DT);
        elapsedSeconds += DT;
    }

    //avance de varios pasos
    public void step(int stepsPerFrame) {
        for (int i = 0; i < stepsPerFrame; i++) {
            step();
        }
    }

    //getters

    public double getElapsedYears()   { return elapsedSeconds / (365.25 * 24 * 3600); }
    public double getTotalEnergy()     { return engine.totalEnergy(); }
}
