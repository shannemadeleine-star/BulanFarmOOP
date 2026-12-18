package ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import model.BoatDelivery;
import model.CropPlot;
import model.Dispatchable;
import model.FarmUnit;
import model.Farmer;
import model.FishPond;
import model.MarketOrder;
import model.MarketStall;
import model.TruckDelivery;

public class MainFrame extends JFrame {
    private final List<FarmUnit> units = new ArrayList<>();
    private final MarketStall bulanStall = new MarketStall("Bulan Public Market Stall");
    private final Farmer farmer = new Farmer("Mang Pedro");

    private final CanvasPanel canvas = new CanvasPanel();
    private final CardLayout controlCards = new CardLayout();
    private final JPanel controlPanel = new JPanel(controlCards);
    private final JLabel statusLabel = new JLabel("Welcome. Pick an OOP pillar above to start.");
    private final JTextArea codeInspector = new JTextArea(4, 40);

    private Timer activeDispatchTimer;
    private String currentMode = "HOME";
    private int dayCount = 1;
    private double routeProgress = 0.0;
    private String activeRouteLabel = "Idle";
    private String lastMessage = "Welcome. Pick an OOP pillar above to start.";
    private boolean lastError = false;

    private final JTextField moistureInput = new JTextField("65", 6);
    private final JSlider yieldSlider = new JSlider(0, 100, 15);
    private final JComboBox<String> routePicker = new JComboBox<>(new String[]{"TruckDelivery", "BoatDelivery"});
    private final JTextField distanceInput = new JTextField("18", 6);

    public MainFrame() {
        super("Bulan Farm & Market Simulator - CS 211");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(6, 6));

        resetState();
        buildControlCards();

        add(topNavPanel(), BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(canvas);
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        add(scrollPane, BorderLayout.CENTER);

        statusLabel.setOpaque(true);
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JPanel southContainer = new JPanel(new BorderLayout(4, 4));
        southContainer.add(statusLabel, BorderLayout.NORTH);
        southContainer.add(controlPanel, BorderLayout.CENTER);
        southContainer.add(buildBottomInspector(), BorderLayout.SOUTH);
        add(southContainer, BorderLayout.SOUTH);

        refreshView();
    }

    private JPanel topNavPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        addModeButton(p, "Home", "HOME");
        addModeButton(p, "Encapsulation", "ENCAPSULATION");
        addModeButton(p, "Inheritance", "INHERITANCE");
        addModeButton(p, "Abstraction", "ABSTRACTION");
        addModeButton(p, "Polymorphism", "POLYMORPHISM");

        JButton resetBtn = new JButton("Reset / Replay");
        resetBtn.addActionListener(e -> {
            resetState();
            lastMessage = "Simulation reset to Day 1.";
            lastError = false;
            refreshView();
        });
        p.add(resetBtn);

        JButton helpBtn = new JButton("Help / Manual");
        helpBtn.addActionListener(e -> new HelpDialog(this).setVisible(true));
        p.add(helpBtn);
        return p;
    }

    private void addModeButton(JPanel parent, String label, String mode) {
        JButton btn = new JButton(label);
        btn.addActionListener(e -> {
            currentMode = mode;
            controlCards.show(controlPanel, mode);
            refreshView();
        });
        parent.add(btn);
    }

    private void buildControlCards() {
        controlPanel.setBorder(BorderFactory.createTitledBorder("Interactive Controls"));

        JPanel homeControls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        homeControls.add(new JLabel("Use the tabs above to run each OOP pillar demo."));

        JPanel encControls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        encControls.add(new JLabel("Crop Moisture (0-100):"));
        encControls.add(moistureInput);
        encControls.add(new JLabel("Yield (kg):"));
        encControls.add(yieldSlider);
        JButton applyEncBtn = new JButton("Apply & Validate");
        applyEncBtn.addActionListener(e -> applyEncapsulationUpdate());
        encControls.add(applyEncBtn);

        JPanel inhControls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addCropBtn = new JButton("+ Add CropPlot");
        addCropBtn.addActionListener(e -> {
            CropPlot cp = new CropPlot("C-" + (units.size() + 1), "Bulan Rice Plot", 60);
            units.add(cp);
            bulanStall.addUnit(cp);
            lastMessage = "Created CropPlot subclass instance. Total in stall: " + bulanStall.getStockedUnits().size();
            lastError = false;
            refreshView();
        });
        JButton addPondBtn = new JButton("+ Add FishPond");
        addPondBtn.addActionListener(e -> {
            FishPond fp = new FishPond("F-" + (units.size() + 1), "Sorsogon Tilapia Pond", 7.5);
            units.add(fp);
            bulanStall.addUnit(fp);
            lastMessage = "Created FishPond subclass instance. Total in stall: " + bulanStall.getStockedUnits().size();
            lastError = false;
            refreshView();
        });
        inhControls.add(addCropBtn);
        inhControls.add(addPondBtn);

        JPanel absControls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        absControls.add(new JLabel("Strategy:"));
        absControls.add(routePicker);
        absControls.add(new JLabel("Distance (km):"));
        absControls.add(distanceInput);
        JButton dispatchBtn = new JButton("Dispatch Order");
        dispatchBtn.addActionListener(e -> runDispatchAnimation());
        absControls.add(dispatchBtn);

        JPanel polyControls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton simDayBtn = new JButton("Simulate Day (Polymorphic)");
        simDayBtn.addActionListener(e -> {
            if (units.isEmpty()) {
                lastMessage = "No farm units to simulate.";
                lastError = true;
                refreshView();
                return;
            }
            dayCount++;
            for (FarmUnit u : units) {
                u.advanceDay();
            }
            FarmUnit first = units.get(0);
            double baseRev = first.calculateRevenue(65.0);
            double promoRev = first.calculateRevenue(65.0, 0.10);
            lastMessage = String.format("Day %d: %s | Overloaded rev: PHP %.2f (promo %.2f)",
                    dayCount, first.harvestYield(), baseRev, promoRev);
            lastError = false;
            refreshView();
        });
        polyControls.add(simDayBtn);

        controlPanel.add(homeControls, "HOME");
        controlPanel.add(encControls, "ENCAPSULATION");
        controlPanel.add(inhControls, "INHERITANCE");
        controlPanel.add(absControls, "ABSTRACTION");
        controlPanel.add(polyControls, "POLYMORPHISM");
    }

    private JPanel buildBottomInspector() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder("Related Java OOP Mapping"));
        codeInspector.setEditable(false);
        codeInspector.setLineWrap(true);
        codeInspector.setWrapStyleWord(true);
        codeInspector.setFont(new Font("Monospaced", Font.PLAIN, 12));
        p.add(new JScrollPane(codeInspector), BorderLayout.CENTER);
        return p;
    }

    private void applyEncapsulationUpdate() {
        if (units.isEmpty()) {
            lastMessage = "No farm units available.";
            lastError = true;
            refreshView();
            return;
        }
        try {
            int moisture = Integer.parseInt(moistureInput.getText().trim());
            double yield = yieldSlider.getValue();
            FarmUnit target = units.get(0);
            target.setYieldKg(yield);
            if (target instanceof CropPlot cp) {
                cp.setMoisturePercent(moisture);
            }
            lastMessage = "Validated & updated " + target.getName() + " safely.";
            lastError = false;
        } catch (NumberFormatException ex) {
            lastMessage = "Invalid input: moisture must be a whole number.";
            lastError = true;
        } catch (IllegalArgumentException ex) {
            lastMessage = "Validation blocked update: " + ex.getMessage();
            lastError = true;
        }
        refreshView();
    }

    private void runDispatchAnimation() {
        try {
            double dist = Double.parseDouble(distanceInput.getText().trim());
            if (dist <= 0) {
                throw new IllegalArgumentException("Distance must be greater than 0 km.");
            }

            double weight = units.isEmpty() ? 10.0 : Math.max(1.0, units.get(0).getYieldKg());
            MarketOrder order = new MarketOrder("ORD-101");
            order.addItem("Fresh Harvest", weight, 70.0);

            Dispatchable route = "BoatDelivery".equals(routePicker.getSelectedItem())
                    ? new BoatDelivery("MV Bulan Sea")
                    : new TruckDelivery("SGN-402");

            activeRouteLabel = route.getModeName() + " @ " + route.getSpeedKmh() + " km/h";
            lastMessage = farmer.dispatchOrder(order, route, "Bulan Market", dist);
            lastError = false;

            if (activeDispatchTimer != null && activeDispatchTimer.isRunning()) {
                activeDispatchTimer.stop();
            }

            double etaHours = route.estimateHours(dist);
            double durationMs = Math.max(900.0, Math.min(8000.0, etaHours * 4500.0));
            int tickMs = 30;
            double step = tickMs / durationMs;

            routeProgress = 0.0;
            refreshView();

            activeDispatchTimer = new Timer(tickMs, null);
            activeDispatchTimer.addActionListener(ev -> {
                routeProgress += step;
                if (routeProgress >= 1.0) {
                    routeProgress = 1.0;
                    activeDispatchTimer.stop();
                }
                refreshView();
            });
            activeDispatchTimer.start();
        } catch (NumberFormatException ex) {
            lastMessage = "Invalid distance: enter a positive number.";
            lastError = true;
            refreshView();
        } catch (RuntimeException ex) {
            lastMessage = "Dispatch failed: " + ex.getMessage();
            lastError = true;
            refreshView();
        }
    }

    private void resetState() {
        if (activeDispatchTimer != null && activeDispatchTimer.isRunning()) {
            activeDispatchTimer.stop();
        }
        units.clear();
        dayCount = 1;
        routeProgress = 0.0;
        activeRouteLabel = "Idle";

        CropPlot rice = new CropPlot("C-1", "Rice Field A", 65);
        FishPond pond = new FishPond("F-1", "Bangus Pond B", 7.2);
        units.add(rice);
        units.add(pond);

        bulanStall.clearUnitsIfAny();
    }

    private void refreshView() {
        statusLabel.setBackground(lastError ? new Color(176, 38, 38) : new Color(230, 238, 233));
        statusLabel.setForeground(lastError ? Color.WHITE : new Color(24, 48, 34));
        statusLabel.setText((lastError ? "[ERROR] " : "") + lastMessage);

        codeInspector.setText(switch (currentMode) {
            case "ENCAPSULATION" -> "CropPlot.setMoisturePercent(0..100) & FarmUnit.setYieldKg(>=0) guard private fields.";
            case "INHERITANCE" -> "CropPlot extends FarmUnit; FishPond extends FarmUnit (is-a + @Override advanceDay/harvestYield).";
            case "ABSTRACTION" -> "Dispatchable interface hides routing math; TruckDelivery & BoatDelivery are concrete types.";
            case "POLYMORPHISM" -> "for (FarmUnit u : units) u.harvestYield(); + overloaded calculateRevenue(price, discount).";
            default -> "Relationships: Association (Farmer -> Dispatchable), Aggregation (MarketStall <> FarmUnit), Composition (MarketOrder *-- OrderItem).";
        });

        canvas.setSceneState(currentMode, units, dayCount, routeProgress, activeRouteLabel);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}