package src.simulation;

import src.simulation.physics.Simulation;
import src.simulation.physics.ui.SimulationPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class Main {

    private static final int TARGET_FPS = 60;
    private static final int FRAME_DELAY_MS = 1000 / TARGET_FPS;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::createAndShowUI);
    }

    private static void createAndShowUI() {
        Simulation simulation = new Simulation();
        SimulationPanel panel = new SimulationPanel(simulation);

        JFrame frame = new JFrame("Simulación orbital");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.add(panel, BorderLayout.CENTER);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setResizable(true);

        //controles
        frame.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP -> panel.increaseSpeed();
                    case KeyEvent.VK_DOWN -> panel.decreaseSpeed();
                    case KeyEvent.VK_PLUS,
                         KeyEvent.VK_EQUALS -> panel.zoomIn();
                    case KeyEvent.VK_MINUS -> panel.zoomOut();
                }
            }
        });
        frame.setFocusable(true);

        frame.setVisible(true);

        //animacion
        Timer timer = new Timer(FRAME_DELAY_MS, e -> {
            panel.advanceSimulation();
            panel.repaint();
        });
        timer.start();
    }
}
