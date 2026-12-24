import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class BankerAlgo {

    // ===================== SETTINGS =====================
    private static final int R = 3;   // resources ki tadad (R1, R2, R3)

    // Group ke naam (table header ke upar likhe jayenge)
    private static final String[] GROUPS = {"Allocation", "Max", "Need", "Available"};

    // Har group ka halka rang (header ke liye)
    private static final Color[] GROUP_COLORS = {
            new Color(219, 234, 254),   // Allocation - neela
            new Color(220, 252, 231),   // Max        - hara
            new Color(254, 243, 199),   // Need       - peela
            new Color(237, 233, 254)    // Available  - jamni
    };
    private static final Color PROCESS_COLOR = new Color(229, 231, 235);
    private static final Color TEXT_COLOR = new Color(31, 41, 55);
    private static final Color LINE_COLOR = new Color(120, 120, 130);

    // ===================== SCREEN ITEMS =====================
    private JFrame frame;
    private JTextField[] txtTotal = new JTextField[R];   // Total Resources
    private JTextField txtName;                          // Process ka naam
    private JTextField[] txtAlloc = new JTextField[R];   // Allocation
    private JTextField[] txtMax = new JTextField[R];     // Max

    private DefaultTableModel model;
    private JTable table;
    private JLabel lblAvailable;

    // ===================== DATA =====================
    // Ek process ka data
    class Proc {
        String name;
        int[] alloc = new int[R];
        int[] max = new int[R];
        int[] need = null;    // Calculate ya Load ke baad bharta hai
        int[] avail = null;   // Calculate ya Load ke baad bharta hai
    }

    private ArrayList<Proc> processes = new ArrayList<>();   // add hone ka order

    // Calculate ke waqt jo Total tha (Update par check hota hai ke Total badla to nahi)
    private int[] calcTotal = null;

    // ===================== CUSTOM TABLE HEADER =====================
    // Header 2 lines ka: upar group ka naam (3 columns par phaila hua), neeche R1 R2 R3.
    private class GroupHeader extends JTableHeader {

        GroupHeader(TableColumnModel cm) {
            super(cm);
            setReorderingAllowed(false);   // columns idhar udhar na hon
            setResizingAllowed(false);
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width, 58);   // header ki unchai (2 lines ke liye)
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);   // pehle har column ka apna header draw hota hai

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int half = getHeight() / 2;
            g2.setFont(getFont().deriveFont(Font.BOLD, 14f));
            FontMetrics fm = g2.getFontMetrics();

            for (int gi = 0; gi < GROUPS.length; gi++) {
                int firstCol = 1 + gi * R;
                int lastCol = firstCol + R - 1;

                // Group ke 3 columns ka milaa hua rectangle
                Rectangle a = getHeaderRect(firstCol);
                Rectangle b = getHeaderRect(lastCol);
                int x = a.x;
                int w = b.x + b.width - a.x;

                // Group ka naam beech mein, upar wali aadhi patti mein
                int textX = x + (w - fm.stringWidth(GROUPS[gi])) / 2;
                int textY = (half + fm.getAscent() - fm.getDescent()) / 2 + 1;
                g2.setColor(TEXT_COLOR);
                g2.drawString(GROUPS[gi], textX, textY);

                // Naam aur R1 R2 R3 ke darmiyan line
                g2.setColor(LINE_COLOR);
                g2.drawLine(x + 6, half, x + w - 6, half);
            }
            g2.dispose();
        }
    }

    // Header ke har column ka renderer: rang, R1/R2/R3 ka text, aur lines
    private class HeaderRenderer extends JPanel implements TableCellRenderer {

        private String text = "";
        private int col = 0;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            text = (value == null) ? "" : value.toString();
            col = column;
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // 1. Background rang (Process ka alag, baqi group ke hisaab se)
            int gi = (col - 1) / R;
            g2.setColor(col == 0 ? PROCESS_COLOR : GROUP_COLORS[gi]);
            g2.fillRect(0, 0, w, h);

            // 2. Text: Process poori unchai mein beech, R1/R2/R3 neeche wali patti mein
            g2.setFont(getFont().deriveFont(Font.BOLD, 13f));
            FontMetrics fm = g2.getFontMetrics();
            int textX = (w - fm.stringWidth(text)) / 2;
            g2.setColor(TEXT_COLOR);
            if (col == 0) {
                g2.drawString(text, textX, (h + fm.getAscent() - fm.getDescent()) / 2);
            } else {
                int half = h / 2;
                g2.drawString(text, textX,
                        half + (h - half + fm.getAscent() - fm.getDescent()) / 2);
            }

            // 3. Lines: group ke aakhir mein moti line, warna halki line
            boolean groupEnd = (col == 0) || ((col - 1) % R == R - 1);
            g2.setColor(LINE_COLOR);
            if (groupEnd) {
                g2.fillRect(w - 2, 0, 2, h);
            } else {
                g2.setColor(new Color(170, 170, 180));
                g2.drawLine(w - 1, h / 2, w - 1, h);
            }
            g2.setColor(LINE_COLOR);
            g2.drawLine(0, h - 1, w, h - 1);   // header ke neeche line

            g2.dispose();
        }
    }

    // ===================== SCREEN BANANA =====================
    public void form() {

        frame = new JFrame("Banker's Algorithm");
        frame.setLayout(new BorderLayout(10, 10));
        // Window ke charon taraf margin
        ((JComponent) frame.getContentPane()).setBorder(new EmptyBorder(12, 12, 12, 12));

        // ---------- 1. TOTAL RESOURCES ----------
        for (int i = 0; i < R; i++) {
            txtTotal[i] = newField();
        }
        JPanel totalGroup = makeGroup("Total Resources", resourceLabels(), txtTotal);

        // Chhota rakhne ke liye FlowLayout wrapper mein (poori chaurai nahi legi)
        JPanel totalRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        totalRow.add(totalGroup);

        // ---------- 2. PROCESS + ALLOCATION + MAX ----------
        txtName = newField();
        for (int i = 0; i < R; i++) {
            txtAlloc[i] = newField();
            txtMax[i] = newField();
        }

        JPanel processGroup = makeGroup("Process", new String[]{"Name"},
                new JTextField[]{txtName});
        JPanel allocGroup = makeGroup("Allocation", resourceLabels(), txtAlloc);
        JPanel maxGroup = makeGroup("Max", resourceLabels(), txtMax);

        // Teeno ek row mein: Process chhota, Allocation aur Max barabar
        JPanel inputRow = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;

        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.insets = new Insets(0, 0, 0, 10);
        inputRow.add(processGroup, gbc);

        gbc.gridx = 1;
        gbc.weightx = 3;
        inputRow.add(allocGroup, gbc);

        gbc.gridx = 2;
        gbc.weightx = 3;
        gbc.insets = new Insets(0, 0, 0, 0);
        inputRow.add(maxGroup, gbc);

        // ---------- 3. BUTTONS (sirf 4) ----------
        JButton btnAdd = newButton("Add");
        JButton btnCalc = newButton("Calculate");
        JButton btnUpdate = newButton("Update");
        JButton btnLoad = newButton("Load");

        JPanel buttonPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnCalc);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnLoad);

        // ---------- 4. UPAR WALA PANEL (sab ek ke neeche ek, beech mein gap) ----------
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        totalRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        inputRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        topPanel.add(totalRow);
        topPanel.add(Box.createVerticalStrut(8));
        topPanel.add(inputRow);
        topPanel.add(Box.createVerticalStrut(10));
        topPanel.add(buttonPanel);

        // ---------- 5. TABLE: Process | Allocation | Max | Need | Available ----------
        // Column ke naam sirf R1 R2 R3 hain, group ka naam header upar likhta hai
        String[] columns = new String[1 + GROUPS.length * R];
        columns[0] = "Process";
        for (int g = 0; g < GROUPS.length; g++) {
            for (int r = 0; r < R; r++) {
                columns[1 + g * R + r] = "R" + (r + 1);
            }
        }

        // Read-only model (user cell edit nahi kar sakta)
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setTableHeader(new GroupHeader(table.getColumnModel()));   // 2 line wala header
        table.getTableHeader().setDefaultRenderer(new HeaderRenderer());
        setupTableLook();

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(createTitle("Banker's Table"));

        // ---------- 6. AVAILABLE KA LABEL (table ke neeche) ----------
        lblAvailable = new JLabel("Available (Total - Allocated): -");
        lblAvailable.setFont(lblAvailable.getFont().deriveFont(Font.BOLD, 14f));
        lblAvailable.setBorder(new EmptyBorder(4, 4, 2, 4));

        // ---------- 7. FRAME MEIN LAGANA ----------
        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(tableScroll, BorderLayout.CENTER);
        frame.add(lblAvailable, BorderLayout.SOUTH);

        // ---------- 8. BUTTON ACTIONS ----------
        btnAdd.addActionListener(e -> addProcess());
        btnCalc.addActionListener(e -> calculate());
        btnUpdate.addActionListener(e -> updateDatabase());
        btnLoad.addActionListener(e -> loadFromDatabase());

        frame.setSize(1000, 620);
        // Sirf ye window band ho, poora program nahi
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // ===================== UI HELPERS =====================

    // "R1", "R2", "R3" ke labels
    private String[] resourceLabels() {
        String[] s = new String[R];
        for (int i = 0; i < R; i++) {
            s[i] = "R" + (i + 1);
        }
        return s;
    }

    // Aik sa dikhne wala text field (beech mein text, thori unchai)
    private JTextField newField() {
        JTextField f = new JTextField(6);
        f.setHorizontalAlignment(SwingConstants.CENTER);
        f.setPreferredSize(new Dimension(f.getPreferredSize().width, 30));
        return f;
    }

    // Aik sa dikhne wala button
    private JButton newButton(String text) {
        JButton b = new JButton(text);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 13f));
        b.setMargin(new Insets(8, 12, 8, 12));
        b.setFocusPainted(false);
        return b;
    }

    // Titled border (padding ke saath)
    private Border createTitle(String title) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(title),
                new EmptyBorder(4, 6, 6, 6));
    }

    // Aik group: titled box, upar labels, neeche text fields (barabar columns mein)
    private JPanel makeGroup(String title, String[] labels, JTextField[] fields) {
        JPanel p = new JPanel(new GridLayout(2, labels.length, 8, 4));
        p.setBorder(createTitle(title));

        // Pehli row: labels
        for (String s : labels) {
            JLabel l = new JLabel(s, SwingConstants.CENTER);
            l.setFont(l.getFont().deriveFont(Font.BOLD));
            p.add(l);
        }
        // Dusri row: text fields
        for (JTextField f : fields) {
            p.add(f);
        }
        return p;
    }

    // Table ki shakal: row height, column width, cell renderer
    private void setupTableLook() {
        table.setRowHeight(30);
        table.setShowGrid(true);
        table.setGridColor(new Color(220, 220, 225));
        table.setIntercellSpacing(new Dimension(1, 1));
        table.getColumnModel().getColumn(0).setPreferredWidth(90);

        // Cell renderer: text beech mein, alternate row color,
        // har group ke shuru mein moti line, Available column halka rangeen
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {

                JLabel c = (JLabel) super.getTableCellRendererComponent(
                        t, value, isSelected, hasFocus, row, column);

                c.setHorizontalAlignment(SwingConstants.CENTER);

                if (!isSelected) {
                    // Alternate rows
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(247, 248, 250));

                    // Available column (aakhri group) par halka rang
                    if (column >= 1 && (column - 1) / R == GROUPS.length - 1 && value != null) {
                        c.setBackground(new Color(245, 243, 255));
                    }
                    c.setForeground(TEXT_COLOR);
                }

                // Process column bold
                c.setFont(t.getFont().deriveFont(column == 0 ? Font.BOLD : Font.PLAIN));

                // Group ke pehle column ke left mein moti line (partition)
                if (column >= 1 && (column - 1) % R == 0) {
                    c.setBorder(BorderFactory.createMatteBorder(0, 2, 0, 0, LINE_COLOR));
                } else {
                    c.setBorder(BorderFactory.createEmptyBorder());
                }
                return c;
            }
        });
    }

    // ===================== INPUT PADHNA =====================

    // Text fields se R numbers padho (khali, text ya negative ho to message aur null)
    private int[] readVector(JTextField[] fields, String label) {
        int[] v = new int[R];
        for (int i = 0; i < R; i++) {
            String t = fields[i].getText().trim();
            if (t.isEmpty()) {
                JOptionPane.showMessageDialog(frame, label + " R" + (i + 1) + " is empty!");
                return null;
            }
            try {
                v[i] = Integer.parseInt(t);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, label + " R" + (i + 1) + " must be a number!");
                return null;
            }
            if (v[i] < 0) {
                JOptionPane.showMessageDialog(frame,
                        label + " R" + (i + 1) + " cannot be negative!");
                return null;
            }
        }
        return v;
    }

    // ===================== 1. ADD: sirf table mein (DB mein nahi) =====================
    private void addProcess() {

        // 1. Total Resources pehle daalne zaroori hain
        int[] total = readVector(txtTotal, "Total");
        if (total == null) {
            return;
        }

        // 2. Naam check (khali ya duplicate na ho)
        String name = txtName.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please enter process name!");
            return;
        }
        for (Proc p : processes) {
            if (p.name.equalsIgnoreCase(name)) {
                JOptionPane.showMessageDialog(frame, "This process already exists!");
                return;
            }
        }

        // 3. Allocation aur Max padho
        int[] alloc = readVector(txtAlloc, "Allocated");
        if (alloc == null) {
            return;
        }
        int[] max = readVector(txtMax, "Max");
        if (max == null) {
            return;
        }

        // 4. Allocated, Max se zyada nahi ho sakta
        for (int i = 0; i < R; i++) {
            if (alloc[i] > max[i]) {
                JOptionPane.showMessageDialog(frame,
                        "Allocated R" + (i + 1) + " cannot be greater than Max R" + (i + 1) + "!");
                return;
            }
        }

        // 5. Is process ko mila kar sab ka Allocated, Total se zyada na ho
        for (int i = 0; i < R; i++) {
            int sum = alloc[i];
            for (Proc p : processes) {
                sum += p.alloc[i];
            }
            if (sum > total[i]) {
                JOptionPane.showMessageDialog(frame,
                        "Total Allocated of R" + (i + 1) + " (" + sum
                        + ") is greater than Total Resources (" + total[i] + ")!");
                return;
            }
        }

        // 6. Process banao (Need aur Available Calculate dabane par nikalenge)
        Proc p = new Proc();
        p.name = name;
        p.alloc = alloc;
        p.max = max;
        processes.add(p);

        // 7. Table update, fields saaf
        clearResult();
        refreshTable();

        txtName.setText("");
        for (int i = 0; i < R; i++) {
            txtAlloc[i].setText("");
            txtMax[i].setText("");
        }
        txtName.requestFocus();
    }

    // ===================== TABLE UPDATE =====================

    // Purana Need/Available saaf (jab data badle)
    private void clearResult() {
        for (Proc p : processes) {
            p.need = null;
            p.avail = null;
        }
        calcTotal = null;
        lblAvailable.setText("Available (Total - Allocated): -");
    }

    // Table ko processes list se bharo
    private void refreshTable() {
        model.setRowCount(0);

        for (Proc p : processes) {
            Object[] row = new Object[1 + GROUPS.length * R];
            row[0] = p.name;
            for (int i = 0; i < R; i++) {
                row[1 + i] = p.alloc[i];                                              // Allocation
                row[1 + R + i] = p.max[i];                                            // Max
                row[1 + 2 * R + i] = (p.need == null) ? null : (Object) p.need[i];    // Need
                row[1 + 3 * R + i] = (p.avail == null) ? null : (Object) p.avail[i];  // Available
            }
            model.addRow(row);
        }
    }

    // ===================== 2. CALCULATE: Need aur Available nikalo (DB mein nahi) =====================
    private void calculate() {

        if (processes.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please add processes first!");
            return;
        }

        int[] total = readVector(txtTotal, "Total");
        if (total == null) {
            return;
        }

        // 1. Available = Total - sum(Allocated)
        int[] available = new int[R];
        for (int i = 0; i < R; i++) {
            int sum = 0;
            for (Proc p : processes) {
                sum += p.alloc[i];
            }
            if (sum > total[i]) {
                JOptionPane.showMessageDialog(frame,
                        "Total Allocated of R" + (i + 1) + " (" + sum
                        + ") is greater than Total Resources (" + total[i] + ")!");
                return;
            }
            available[i] = total[i] - sum;
        }

        // 2. Har process ka Need = Max - Allocated, aur Available (sab ka same)
        for (Proc p : processes) {
            p.need = new int[R];
            for (int i = 0; i < R; i++) {
                p.need[i] = p.max[i] - p.alloc[i];
            }
            p.avail = available.clone();
        }

        // 3. Yaad rakho kaun se Total par calculate hua (Update par check hoga)
        calcTotal = total.clone();

        // 4. Sirf table aur label update (database nahi)
        refreshTable();
        lblAvailable.setText("Available (Total - Allocated): " + fmt(available));
    }

    // ===================== 3. UPDATE: table ka data database mein save =====================
    private void updateDatabase() {

        if (processes.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Table is empty! Nothing to save.");
            return;
        }

        int[] total = readVector(txtTotal, "Total");
        if (total == null) {
            return;
        }

        // Need/Available nikle hue hone chahiye
        if (calcTotal == null || processes.get(0).need == null) {
            JOptionPane.showMessageDialog(frame, "Please click Calculate first!");
            return;
        }

        // Calculate ke baad Total badal diya ho to dobara Calculate karna padega
        for (int i = 0; i < R; i++) {
            if (total[i] != calcTotal[i]) {
                JOptionPane.showMessageDialog(frame,
                        "Total Resources changed after Calculate.\nPlease click Calculate again.");
                return;
            }
        }

        // Database mein save (transaction: ya sab save ho ya kuch nahi)
        try (Connection con = DBConnect.getConnection()) {

            con.setAutoCommit(false);

            try {
                // INSERT ki query: RowNo, Process, T1.., A1.., M1.., N1.., V1..
                StringBuilder cols = new StringBuilder("RowNo, [Process]");
                String[] prefixes = {"T", "A", "M", "N", "V"};
                for (String pre : prefixes) {
                    for (int i = 0; i < R; i++) {
                        cols.append(", ").append(pre).append(i + 1);
                    }
                }
                StringBuilder marks = new StringBuilder("?");
                for (int k = 1; k < 2 + prefixes.length * R; k++) {
                    marks.append(",?");
                }

                // Purana data hatao, table ka naya data daalo
                try (Statement st = con.createStatement()) {
                    st.executeUpdate("DELETE FROM bankerData");
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO bankerData (" + cols + ") VALUES (" + marks + ")")) {

                    for (int r = 0; r < processes.size(); r++) {
                        Proc p = processes.get(r);
                        int idx = 1;
                        ps.setInt(idx++, r);
                        ps.setString(idx++, p.name);
                        for (int i = 0; i < R; i++) ps.setInt(idx++, total[i]);
                        for (int i = 0; i < R; i++) ps.setInt(idx++, p.alloc[i]);
                        for (int i = 0; i < R; i++) ps.setInt(idx++, p.max[i]);
                        for (int i = 0; i < R; i++) ps.setInt(idx++, p.need[i]);
                        for (int i = 0; i < R; i++) ps.setInt(idx++, p.avail[i]);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                con.commit();

            } catch (Exception ex) {
                con.rollback();
                throw ex;
            }

            JOptionPane.showMessageDialog(frame, "Data saved to database!");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Error Saving: " + ex.getMessage());
        }
    }

    // ===================== 4. LOAD: database se data table mein laao =====================
    private void loadFromDatabase() {

        ArrayList<Proc> loaded = new ArrayList<>();
        int[] total = new int[R];

        try (Connection con = DBConnect.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM bankerData ORDER BY RowNo")) {

            while (rs.next()) {
                Proc p = new Proc();
                p.name = rs.getString("Process");
                p.need = new int[R];
                p.avail = new int[R];
                for (int i = 0; i < R; i++) {
                    total[i] = rs.getInt("T" + (i + 1));   // Total sab rows mein same hai
                    p.alloc[i] = rs.getInt("A" + (i + 1));
                    p.max[i] = rs.getInt("M" + (i + 1));
                    p.need[i] = rs.getInt("N" + (i + 1));
                    p.avail[i] = rs.getInt("V" + (i + 1));
                }
                loaded.add(p);
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Error Loading: " + ex.getMessage());
            return;
        }

        if (loaded.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "No saved data found in database!");
            return;
        }

        // Screen par lagao
        processes = loaded;
        for (int i = 0; i < R; i++) {
            txtTotal[i].setText(String.valueOf(total[i]));
        }
        calcTotal = total.clone();   // loaded data already calculated hai
        refreshTable();
        lblAvailable.setText("Available (Total - Allocated): " + fmt(loaded.get(0).avail));
    }

    // ===================== SMALL HELPER =====================

    // Vector ko "(1, 2, 3)" ki shakal mein
    private String fmt(int[] v) {
        StringBuilder sb = new StringBuilder("(");
        for (int i = 0; i < v.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(v[i]);
        }
        return sb.append(")").toString();
    }
}