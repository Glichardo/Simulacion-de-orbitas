package src.simulation.physics.ui;

import lombok.AllArgsConstructor;
import src.simulation.model.Body;
import src.simulation.model.Vector2D;
import src.simulation.physics.Simulation;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.util.List;



@AllArgsConstructor
public class SimulationPanel extends JPanel {

    private final Simulation simulation;

    //metros por pixel
    private double scale;

    //velocidad
    private int stepsPerFrame;

    //display de stats
    private double initialEnergy = Double.NaN;

    private static final Font LABEL_FONT  = new Font("Monospaced", Font.PLAIN, 11);
    private static final Font TITLE_FONT  = new Font("Monospaced", Font.BOLD, 13);
    private static final Color BG_COLOR   = new Color(5, 5, 20);
    private static final Color GRID_COLOR = new Color(30, 30, 60);
    private static final Color HUD_COLOR  = new Color(100, 200, 255);

    public SimulationPanel(Simulation simulation) {
        this.simulation    = simulation;
        this.stepsPerFrame = 24;      // por defecto
        this.scale         = 8e8;     // metros por pixel
        setBackground(BG_COLOR);
        setPreferredSize(new Dimension(900, 900));
    }

    public SimulationPanel(Simulation simulation, Simulation simulation1) {
        this.simulation = simulation1;
    }

    // renderizado

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // antialiasing
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        drawGrid(g2);
        drawTrails(g2);
        drawBodies(g2);
        drawHUD(g2);
    }

    //cuadricula
    private void drawGrid(Graphics2D g2) {
        g2.setColor(GRID_COLOR);
        g2.setStroke(new BasicStroke(0.5f));

        int cx = getWidth() / 2;
        int cy = getHeight() / 2;

        // circulos
        for (int au = 1; au <= 6; au++) {
            double r = Simulation.AU * au / scale;
            g2.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        }
    }

    //dibujado de la estela
    private void drawTrails(Graphics2D g2) {
        for (Body body : simulation.getBodies()) {
            List<Vector2D> trail = body.getTrail();
            if (trail.size() < 2) continue;

            for (int i = 1; i < trail.size(); i++) {
                // fade out de la estela
                float alpha = (float) i / trail.size();
                Color trailColor = new Color(
                    body.getColor().getRed()   / 255f,
                    body.getColor().getGreen() / 255f,
                    body.getColor().getBlue()  / 255f,
                    alpha * 0.6f
                );
                g2.setColor(trailColor);
                g2.setStroke(new BasicStroke(1.0f));

                Point p1 = toScreen(trail.get(i - 1));
                Point p2 = toScreen(trail.get(i));
                g2.draw(new Line2D.Double(p1.x, p1.y, p2.x, p2.y));
            }
        }
    }

    //dibujado de los planetas
    private void drawBodies(Graphics2D g2) {
        for (Body body : simulation.getBodies()) {
            Point screen = toScreen(body.getPosition());
            int r = (int) body.getRadius();

            //brillo
            Color glowColor = new Color(
                body.getColor().getRed(),
                body.getColor().getGreen(),
                body.getColor().getBlue(),
                60
            );
            g2.setColor(glowColor);
            g2.fillOval(screen.x - r * 2, screen.y - r * 2, r * 4, r * 4);

            //disco
            g2.setColor(body.getColor());
            g2.fillOval(screen.x - r, screen.y - r, r * 2, r * 2);

            //etiqueta
            g2.setFont(LABEL_FONT);
            g2.setColor(new Color(200, 200, 220));
            g2.drawString(body.getName(), screen.x + r + 3, screen.y - r);
        }
    }

    //display
    private void drawHUD(Graphics2D g2) {
        double totalEnergy = simulation.getTotalEnergy();
        if (Double.isNaN(initialEnergy)) {
            initialEnergy = totalEnergy;
        }

        double energyDrift = Math.abs((totalEnergy - initialEnergy) / initialEnergy) * 100;

        g2.setFont(TITLE_FONT);
        g2.setColor(HUD_COLOR);
        g2.drawString("SOLAR SYSTEM SIMULATOR", 15, 20);

        g2.setFont(LABEL_FONT);
        g2.setColor(new Color(160, 200, 255));

        String[] lines = {
            String.format("Time elapsed : %.2f years", simulation.getElapsedYears()),
            String.format("Physics steps: %d per frame", stepsPerFrame),
            String.format("Energy drift : %.6f%%", energyDrift),
            String.format("Integrator   : Runge-Kutta 4"),
            "",
            "[↑/↓] Speed   [+/-] Zoom"
        };

        int y = 40;
        for (String line : lines) {
            g2.drawString(line, 15, y);
            y += 16;
        }
    }

    //conversion de metros a pixeles
    private Point toScreen(Vector2D simPos) {
        int cx = getWidth() / 2;
        int cy = getHeight() / 2;
        int sx = (int) (cx + simPos.x() / scale);
        int sy = (int) (cy - simPos.y() / scale);  // flip Y axis
        return new Point(sx, sy);

        //no se que estoy haciendo
    }

    // controles

    public void increaseSpeed() { stepsPerFrame = Math.min(stepsPerFrame + 8, 200); }
    public void decreaseSpeed() { stepsPerFrame = Math.max(stepsPerFrame - 8, 1);   }
    public void zoomIn()        { scale *= 0.8; }
    public void zoomOut()       { scale *= 1.25; }

    //public int  getStepsPerFrame() { return stepsPerFrame; } lo quito porque uso lombok
    public void advanceSimulation() { simulation.step(stepsPerFrame); }
}
