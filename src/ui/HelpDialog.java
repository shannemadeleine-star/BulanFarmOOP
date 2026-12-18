package ui;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class HelpDialog extends JDialog {
    public HelpDialog(JFrame owner) {
        super(owner, "Help / User Manual - Bulan Farm & Market Simulator", true);
        setSize(620, 460);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("SansSerif", Font.PLAIN, 13));
        area.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        area.setText(
                "BULAN FARM & MARKET SIMULATOR - IN-APP USER MANUAL\n"
                + "====================================================\n\n"
                + "1. Purpose\n"
                + "Teaches OOP visually using a local Bulan farm-to-market model (offline).\n\n"
                + "2. Controls & Navigation\n"
                + "- Top tabs switch between Home and the 4 OOP pillar demos.\n"
                + "- Reset / Replay restores default objects, day counters, and animations.\n"
                + "- Invalid values trigger clear error banners instead of crashing.\n\n"
                + "3. Demo-to-OOP Mapping\n"
                + "- Encapsulation: Adjust moisture/yield sliders and test validation guards\n"
                + "  (FarmUnit, CropPlot, FishPond private fields & invariants).\n"
                + "- Inheritance: Toggle CropPlot vs. FishPond to compare shared fields and\n"
                + "  extended behavior (is-a FarmUnit).\n"
                + "- Abstraction: Pick TruckDelivery or BoatDelivery and click Dispatch to hide\n"
                + "  routing formulas behind Dispatchable.\n"
                + "- Polymorphism: Click Simulate Day on a List<FarmUnit> to see overridden\n"
                + "  harvestYield() outputs; Revenue panel also shows method overloading."
        );

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dispose());

        JPanel footer = new JPanel();
        footer.add(closeBtn);

        add(new JScrollPane(area), BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }
}