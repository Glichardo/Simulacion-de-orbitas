package src.simulation.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Setter;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

//cuerpos celestes
@Data
@AllArgsConstructor
public class Body {

    private final String name;
    private final double mass;
    private final double radius;
    private final Color color;

    @Setter
    private Vector2D position;
    @Setter
    private Vector2D velocity;

    // estelas
    private final List<Vector2D> trail;
    private static final int MAX_TRAIL_LENGTH = 400;

    public Body(String name, double mass, double radius, Color color,
                Vector2D initialPosition, Vector2D initialVelocity) {
        this.name = name;
        this.mass = mass;
        this.radius = radius;
        this.color = color;
        this.position = initialPosition;
        this.velocity = initialVelocity;
        this.trail = new ArrayList<>();
    }

    // actualizaciones

    public void recordTrail() {
        trail.add(position);
        if (trail.size() > MAX_TRAIL_LENGTH) {
            trail.removeFirst();
        }
    }
}
