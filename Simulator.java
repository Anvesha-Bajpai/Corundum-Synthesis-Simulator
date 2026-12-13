import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;

public class Simulator extends JFrame {

    // Simulation data lists
    private final List<Double> timePoints = new ArrayList<>();
    private final List<Double> tempCelsiusPoints = new ArrayList<>();
    private final List<Double> yieldPoints = new ArrayList<>();

    // UI Controls
    private JComboBox<DopantType> dopantSelector;
    private JSlider powerSlider;
    private JSlider timeSlider;
    private JSlider concSlider;

    // UI Labels
    private JLabel powerLabel;
    private JLabel timeLabel;
    private JLabel concLabel;
    private JLabel maxTempLabel;
    private JLabel finalYieldLabel;
    private JLabel purityLabel;

    // Custom Visualization Panels
    private ChartPanel chartPanel;
    private CrystalPanel crystalPanel;

    // Dopant Enum with material parameters
    private enum DopantType {
        CHROMIUM("Chromium (Cr3+) - Ruby", 0.98f, 1.35, 140000.0),
        TITANIUM_IRON("Iron/Titanium (Fe2+/Ti4+) - Blue Sapphire", 0.60f, 1.50, 148000.0),
        TITANIUM_GOLD("Titanium (Ti3+) - Yellow Sapphire", 0.15f, 1.20, 155000.0);

        final String name;
        final float hue;
        final double absorptionCoeff;
        final double activationEnergy; // J/mol

        DopantType(String name, float hue, double absorptionCoeff, double activationEnergy) {
            this.name = name;
            this.hue = hue;
            this.absorptionCoeff = absorptionCoeff;
            this.activationEnergy = activationEnergy;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public Simulator() {
        setTitle("Microwave-Assisted Doped Corundum Synthesis Simulator");
        setSize(1050, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Left Control Panel
        add(createControlPanel(), BorderLayout.WEST);

        // Right Visualization Area (Graph + Crystal Preview)
        JPanel rightPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 10));

        chartPanel = new ChartPanel();
        crystalPanel = new CrystalPanel();

        rightPanel.add(chartPanel);
        rightPanel.add(crystalPanel);
        add(rightPanel, BorderLayout.CENTER);

        // Initial calculation
        recalculateSimulation();
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Synthesis Parameters"));
        panel.setPreferredSize(new Dimension(320, 700));

        // Dopant Selection
        panel.add(new JLabel("Select Dopant Species:"));
        dopantSelector = new JComboBox<>(DopantType.values());
        dopantSelector.setMaximumSize(new Dimension(300, 30));
        dopantSelector.addActionListener(e -> recalculateSimulation());
        panel.add(dopantSelector);
        panel.add(Box.createVerticalStrut(15));

        // Microwave Power Slider
        powerLabel = new JLabel("Microwave Power: 800 W");
        powerSlider = new JSlider(200, 1400, 800);
        powerSlider.setMajorTickSpacing(400);
        powerSlider.setPaintTicks(true);
        powerSlider.setPaintLabels(true);
        powerSlider.addChangeListener(e -> {
            powerLabel.setText("Microwave Power: " + powerSlider.getValue() + " W");
            recalculateSimulation();
        });
        panel.add(powerLabel);
        panel.add(powerSlider);
        panel.add(Box.createVerticalStrut(15));

        // Reaction Time Slider
        timeLabel = new JLabel("Reaction Time: 300 s");
        timeSlider = new JSlider(30, 600, 300);
        timeSlider.setMajorTickSpacing(190);
        timeSlider.setPaintTicks(true);
        timeSlider.setPaintLabels(true);
        timeSlider.addChangeListener(e -> {
            timeLabel.setText("Reaction Time: " + timeSlider.getValue() + " s");
            recalculateSimulation();
        });
        panel.add(timeLabel);
        panel.add(timeSlider);
        panel.add(Box.createVerticalStrut(15));

        // Dopant Concentration Slider (5 to 300 -> 0.05 to 3.00 wt%)
        concLabel = new JLabel("Dopant Conc: 0.50 wt%");
        concSlider = new JSlider(5, 300, 50);
        concSlider.setMajorTickSpacing(95);
        concSlider.setPaintTicks(true);
        concSlider.addChangeListener(e -> {
            concLabel.setText(String.format("Dopant Conc: %.2f wt%%", concSlider.getValue() / 100.0));
            recalculateSimulation();
        });
        panel.add(concLabel);
        panel.add(concSlider);
        panel.add(Box.createVerticalStrut(25));

        // Calculated Metrics Output Box
        JPanel resultsPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        resultsPanel.setBorder(BorderFactory.createTitledBorder("Calculated Metrics"));
        maxTempLabel = new JLabel("Peak Temp: -- °C");
        finalYieldLabel = new JLabel("Crystal Yield: -- %");
        purityLabel = new JLabel("Status: --");

        resultsPanel.add(maxTempLabel);
        resultsPanel.add(finalYieldLabel);
        resultsPanel.add(purityLabel);

        panel.add(resultsPanel);
        return panel;
    }

    private void recalculateSimulation() {
        timePoints.clear();
        tempCelsiusPoints.clear();
        yieldPoints.clear();

        DopantType dopant = (DopantType) dopantSelector.getSelectedItem();
        double power = powerSlider.getValue();
        double maxTime = timeSlider.getValue();
        double conc = concSlider.getValue() / 100.0;

        // Physical constants & sample parameters
        double mass = 0.010;            // 10 g (0.010 kg) Al2O3 precursor
        double specificHeat = 775.0;    // J/(kg*K)
        double emissivity = 0.8;
        double stefanBoltzmann = 5.67e-8;
        double surfaceArea = 0.0025;    // m^2
        double gasConstant = 8.314;     // J/(mol*K)
        double freqFactor = 2.5e4;      // s^-1

        double ambientKelvin = 298.15;  // 25 °C
        double tempKelvin = ambientKelvin;
        double currentYield = 0.0;
        double peakTempCelsius = 25.0;
        double dt = 1.0;                // 1-second time step

        for (double t = 0; t <= maxTime; t += dt) {
            double currentCelsius = tempKelvin - 273.15;
            if (currentCelsius > peakTempCelsius) {
                peakTempCelsius = currentCelsius;
            }

            timePoints.add(t);
            tempCelsiusPoints.add(currentCelsius);
            yieldPoints.add(currentYield * 100.0);

            // Lumped thermal energy balance
            double absFactor = 0.05 + (0.12 * dopant.absorptionCoeff * (1.0 + conc * 0.5));
            double pAbsorbed = power * absFactor;
            double pLoss = emissivity * stefanBoltzmann * surfaceArea
                    * (Math.pow(tempKelvin, 4) - Math.pow(ambientKelvin, 4));

            double dTemp = ((pAbsorbed - pLoss) / (mass * specificHeat)) * dt;
            tempKelvin += dTemp;

            // First-order Arrhenius crystallization kinetics above 800 K
            if (tempKelvin > 800.0) {
                double rateConstant = freqFactor * Math.exp(-dopant.activationEnergy / (gasConstant * tempKelvin));
                double dYield = rateConstant * (1.0 - currentYield) * dt;
                currentYield += dYield;
                if (currentYield > 1.0) {
                    currentYield = 1.0;
                }
            }
        }

        double finalYield = currentYield * 100.0;

        // Update readout labels
        maxTempLabel.setText(String.format("Peak Temp: %.1f °C", peakTempCelsius));
        finalYieldLabel.setText(String.format("Crystal Yield: %.1f %%", finalYield));

        if (conc > 2.0) {
            purityLabel.setText("Status: Secondary Phase Precipitation");
            purityLabel.setForeground(Color.RED);
        } else if (peakTempCelsius > 1800.0) {
            purityLabel.setText("Status: Overheated / Sample Degradation");
            purityLabel.setForeground(Color.ORANGE);
        } else if (finalYield > 70.0) {
            purityLabel.setText("Status: High-Purity Doped Corundum");
            purityLabel.setForeground(new Color(0, 128, 0));
        } else {
            purityLabel.setText("Status: Incomplete Reaction / Mixed Phase");
            purityLabel.setForeground(Color.DARK_GRAY);
        }

        // Trigger instant redraws
        chartPanel.repaint();
        crystalPanel.updateCrystal(dopant, conc, finalYield, peakTempCelsius);
    }

    private class ChartPanel extends JPanel {
        public ChartPanel() {
            setBorder(BorderFactory.createTitledBorder("Temperature & Crystal Yield Profile"));
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (timePoints.isEmpty()) return;

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int x0 = 55;
            int y0 = getHeight() - 40;
            int w = getWidth() - 110;
            int h = getHeight() - 75;
            if (w <= 0 || h <= 0) return;

            double maxTime = timePoints.get(timePoints.size() - 1);
            if (maxTime <= 0) maxTime = 1.0;
            double maxTempScale = 2000.0;

            // Draw axes
            g2.setColor(Color.GRAY);
            g2.drawLine(x0, y0, x0 + w, y0);         // X-axis (Time)
            g2.drawLine(x0, y0, x0, y0 - h);         // Left Y-axis (Temp)
            g2.drawLine(x0 + w, y0, x0 + w, y0 - h); // Right Y-axis (Yield)

            // Axis labels
            g2.setColor(Color.BLACK);
            g2.drawString("Time (s)", x0 + w / 2 - 20, y0 + 28);
            g2.setColor(Color.RED);
            g2.drawString("Temp (°C)", 8, y0 - h / 2);
            g2.setColor(Color.BLUE);
            g2.drawString("Yield (%)", x0 + w + 8, y0 - h / 2);

            // Build curves
            Path2D.Double tempPath = new Path2D.Double();
            Path2D.Double yieldPath = new Path2D.Double();

            for (int i = 0; i < timePoints.size(); i++) {
                double t = timePoints.get(i);
                double tempC = Math.min(tempCelsiusPoints.get(i), maxTempScale);
                double yield = yieldPoints.get(i);

                double x = x0 + (t / maxTime) * w;
                double yTemp = y0 - (tempC / maxTempScale) * h;
                double yYield = y0 - (yield / 100.0) * h;

                if (i == 0) {
                    tempPath.moveTo(x, yTemp);
                    yieldPath.moveTo(x, yYield);
                } else {
                    tempPath.lineTo(x, yTemp);
                    yieldPath.lineTo(x, yYield);
                }
            }

            g2.setStroke(new BasicStroke(2.2f));
            g2.setColor(Color.RED);
            g2.draw(tempPath);

            g2.setColor(Color.BLUE);
            g2.draw(yieldPath);
        }
    }

    private class CrystalPanel extends JPanel {
        private DopantType dopant = DopantType.CHROMIUM;
        private double conc = 0.50;
        private double yield = 0.0;

        public CrystalPanel() {
            setBorder(BorderFactory.createTitledBorder("Synthesized Crystal Preview"));
            setBackground(Color.WHITE);
        }

        public void updateCrystal(DopantType dopant, double conc, double yield, double peakTemp) {
            this.dopant = dopant;
            this.conc = conc;
            this.yield = yield;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int cx = getWidth() / 2;
            int cy = getHeight() / 2 - 10;
            int radius = 80;

            // Backdrop ring
            g2.setColor(new Color(235, 235, 240));
            g2.fillOval(cx - radius - 8, cy - radius - 8, (radius + 8) * 2, (radius + 8) * 2);

            // Compute HSB color and alpha from dopant concentration & yield
            float hue = dopant.hue;
            float saturation = (float) Math.min(1.0, conc / 1.5);
            float brightness = (float) Math.max(0.3, 1.0 - (conc / 4.0));
            int alpha = (int) (40 + (yield / 100.0) * 215);

            Color crystalColor = Color.getHSBColor(hue, saturation, brightness);
            Color renderColor = new Color(
                    crystalColor.getRed(),
                    crystalColor.getGreen(),
                    crystalColor.getBlue(),
                    alpha
            );

            // Crystal body
            g2.setColor(renderColor);
            g2.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);

            // Outline & specular highlight
            g2.setColor(Color.DARK_GRAY);
            g2.setStroke(new BasicStroke(2.0f));
            g2.drawOval(cx - radius, cy - radius, radius * 2, radius * 2);

            g2.setColor(new Color(255, 255, 255, 160));
            g2.setStroke(new BasicStroke(3.0f));
            g2.drawArc(cx - radius + 18, cy - radius + 18, radius, radius, 100, 75);

            // Dopant caption below crystal
            String label = dopant.name.split("-")[0].trim();
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Color.BLACK);
            g2.drawString(label, cx - fm.stringWidth(label) / 2, cy + radius + 30);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Simulator().setVisible(true);
        });
    }
}
