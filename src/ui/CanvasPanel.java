package ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.JPanel;
import model.CropPlot;
import model.FarmUnit;
import model.FishPond;

public class CanvasPanel extends JPanel {
    private String mode = "HOME";
    private List<FarmUnit> units = List.of();
    private int dayCount = 1;
    private double routeProgress = 0.0;
    private String activeRouteLabel = "Idle";

    private Image sorsuLogo;
    private Image cictLogo;

    public CanvasPanel() {
        setBackground(new Color(246, 249, 246));
        sorsuLogo = loadLogo("sorsu_logo.png");
        cictLogo = loadLogo("cict_logo.png");
    }

    private Image loadLogo(String filename) {
        try (InputStream in = getClass().getResourceAsStream("/assets/" + filename)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException ignored) {
        }
        File fallback = new File("assets/" + filename);
        if (fallback.exists()) {
            try {
                return ImageIO.read(fallback);
            } catch (IOException ignored) {
            }
        }
        return null;
    }

    public void setSceneState(String mode, List<FarmUnit> units, int dayCount,
                              double routeProgress, String activeRouteLabel) {
        this.mode = mode;
        this.units = (units == null) ? List.of() : units;
        this.dayCount = dayCount;
        this.routeProgress = Math.max(0.0, Math.min(1.0, routeProgress));
        this.activeRouteLabel = activeRouteLabel;

        int width = Math.max(760, getWidth());
        setPreferredSize(new Dimension(width, computeRequiredHeight()));
        revalidate();
        repaint();
    }

    private int computeRequiredHeight() {
        int count = units.size();
        int needed = switch (mode) {
            case "ENCAPSULATION" -> 150 + count * 84 + 30;
            case "POLYMORPHISM" -> 150 + count * 68 + 30;
            default -> 420;
        };
        return Math.max(420, needed);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawHeader(g2);

        switch (mode) {
            case "ENCAPSULATION" -> drawEncapsulationScene(g2);
            case "INHERITANCE" -> drawInheritanceScene(g2);
            case "ABSTRACTION" -> drawAbstractionScene(g2);
            case "POLYMORPHISM" -> drawPolymorphismScene(g2);
            default -> drawHomeScene(g2);
        }

        g2.dispose();
    }

    private void drawHeader(Graphics2D g2) {
        int w = Math.max(760, getWidth());
        g2.setColor(new Color(28, 68, 45));
        g2.fillRect(0, 0, w, 72);

        if (sorsuLogo != null) {
            g2.drawImage(sorsuLogo, 14, 10, 52, 52, this);
        } else {
            drawLogoPlaceholder(g2, 14, 10, "SorSU");
        }

        if (cictLogo != null) {
            g2.drawImage(cictLogo, 74, 10, 52, 52, this);
        } else {
            drawLogoPlaceholder(g2, 74, 10, "CICT");
        }

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 18));
        g2.drawString("Bulan Farm & Market Simulator (CS 211 OOP)", 142, 34);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2.drawString("Mode: " + mode + "   |   Day: " + dayCount, 142, 55);
    }

    private void drawLogoPlaceholder(Graphics2D g2, int x, int y, String label) {
        g2.setColor(new Color(255, 255, 255, 40));
        g2.fillRoundRect(x, y, 52, 52, 10, 10);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2.drawString(label, x + 9, y + 30);
    }

    private void drawHomeScene(Graphics2D g2) {
        g2.setColor(new Color(33, 37, 41));
        g2.setFont(new Font("SansSerif", Font.BOLD, 20));
        g2.drawString("Interactive OOP Learning Canvas", 30, 125);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g2.drawString("Select a pillar tab above to inspect invariants, class hierarchies,", 30, 155);
        g2.drawString("hidden dispatch contracts, and runtime polymorphism.", 30, 177);
    }

    private void drawEncapsulationScene(Graphics2D g2) {
        int cardW = Math.max(600, getWidth() - 60);
        g2.setColor(new Color(33, 37, 41));
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.drawString("Encapsulation: Protected Fields & Validation Guards", 30, 115);

        int y = 145;
        for (FarmUnit u : units) {
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(30, y, cardW, 68, 12, 12);
            g2.setColor(new Color(180, 195, 185));
            g2.drawRoundRect(30, y, cardW, 68, 12, 12);

            g2.setColor(new Color(28, 68, 45));
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            String detail = (u instanceof CropPlot cp)
                    ? "Moisture: " + cp.getMoisturePercent() + "% (valid 0-100)"
                    : (u instanceof FishPond fp)
                    ? "Oxygen: " + fp.getOxygenMgL() + " mg/L (valid 0-20)"
                    : "";
            g2.drawString(u.getName() + " [" + u.getId() + "]  —  Yield: "
                    + String.format("%.1f kg", u.getYieldKg()), 46, y + 28);
            g2.setColor(Color.DARK_GRAY);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g2.drawString(detail, 46, y + 52);
            y += 84;
        }
    }

    private void drawInheritanceScene(Graphics2D g2) {
        int w = Math.max(760, getWidth());
        g2.setColor(new Color(33, 37, 41));
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.drawString("Inheritance Hierarchy: FarmUnit -> CropPlot & FishPond", 30, 115);

        g2.setColor(new Color(28, 68, 45));
        g2.fillRoundRect(w / 2 - 110, 135, 220, 46, 10, 10);
        g2.setColor(Color.WHITE);
        g2.drawString("abstract FarmUnit", w / 2 - 68, 163);

        g2.setColor(Color.DARK_GRAY);
        g2.setStroke(new BasicStroke(2f));
        g2.drawLine(w / 2, 181, 180, 235);
        g2.drawLine(w / 2, 181, w - 180, 235);

        drawSubclassCard(g2, 50, 235, 260, "CropPlot", new Color(76, 153, 0));
        drawSubclassCard(g2, w - 310, 235, 260, "FishPond", new Color(25, 118, 210));
    }

    private void drawSubclassCard(Graphics2D g2, int x, int y, int w, String title, Color accent) {
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(x, y, w, 120, 12, 12);
        g2.setColor(accent);
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawRoundRect(x, y, w, 120, 12, 12);
        g2.setFont(new Font("SansSerif", Font.BOLD, 15));
        g2.drawString(title + " extends FarmUnit", x + 16, y + 32);
        g2.setColor(Color.DARK_GRAY);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2.drawString("@Override advanceDay()", x + 16, y + 62);
        g2.drawString("@Override harvestYield()", x + 16, y + 86);
    }

    private void drawAbstractionScene(Graphics2D g2) {
        int w = Math.max(760, getWidth());
        g2.setColor(new Color(33, 37, 41));
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.drawString("Abstraction: Dispatchable Route (" + activeRouteLabel + ")", 30, 115);

        int trackX = 50;
        int trackY = 230;
        int trackW = Math.max(200, w - 100);

        g2.setColor(new Color(200, 210, 205));
        g2.fillRoundRect(trackX, trackY, trackW, 14, 8, 8);

        int markerX = trackX + (int) (routeProgress * (trackW - 44));
        g2.setColor(new Color(28, 68, 45));
        g2.fillRoundRect(markerX, trackY - 18, 44, 48, 10, 10);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2.drawString("GO", markerX + 13, trackY + 10);
    }

    private void drawPolymorphismScene(Graphics2D g2) {
        int w = Math.max(760, getWidth());
        int barWMax = Math.max(120, w - 260);

        g2.setColor(new Color(33, 37, 41));
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.drawString("Polymorphism: harvestYield() Called on List<FarmUnit>", 30, 115);

        int y = 148;
        for (FarmUnit u : units) {
            double ratio = Math.min(1.0, u.getYieldKg() / 80.0);
            int barW = (int) (ratio * barWMax);

            g2.setColor(Color.DARK_GRAY);
            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            g2.drawString(u.getName(), 30, y + 18);

            g2.setColor(new Color(220, 228, 224));
            g2.fillRoundRect(160, y, barWMax, 26, 8, 8);

            g2.setColor(u instanceof CropPlot ? new Color(76, 153, 0) : new Color(25, 118, 210));
            g2.fillRoundRect(160, y, Math.max(12, barW), 26, 8, 8);

            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g2.drawString(u.harvestYield(), 30, y + 44);
            y += 68;
        }
    }
}