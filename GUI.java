import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class GUI {

    public void form() {
        JFrame f1 = new JFrame("processing");

        Container c = f1.getContentPane();

        JTextField t1 = new JTextField();
        JTextField t2 = new JTextField();

        JRadioButton r1 = new JRadioButton("male");
        JRadioButton r2 = new JRadioButton("female");

        JCheckBox c1 = new JCheckBox("java");
        JCheckBox c2 = new JCheckBox("python");
        JCheckBox c3 = new JCheckBox("sql");

        ButtonGroup bg = new ButtonGroup();

        bg.add(r1);
        bg.add(r2);

        JLabel l1 = new JLabel("name");
        JLabel l2 = new JLabel("Department");
        JLabel l3 = new JLabel("Gender");
        JLabel l4 = new JLabel("skills");

        JButton b = new JButton("submit");

        Panel p1 = new Panel(new GridLayout(1, 2));
        Panel p2 = new Panel(new GridLayout(1, 2));
        Panel p3 = new Panel(new GridLayout(1, 3));
        Panel p4 = new Panel(new GridLayout(1, 4));
        Panel p5 = new Panel(new GridLayout(1, 1));

        String[] col = {"name", "department", "gender", "skills"};
        DefaultTableModel m = new DefaultTableModel(col, 0);
        JTable t = new JTable(m);
        JScrollPane js = new JScrollPane(t);

        p1.add(l1);
        p1.add(t1);

        p2.add(l2);
        p2.add(t2);

        p3.add(l3);
        p3.add(r1);
        p3.add(r2);

        p4.add(l4);
        p4.add(c1);
        p4.add(c2);
        p4.add(c3);

        p5.add(b);

        c.add(p1);
        c.add(p2);
        c.add(p3);
        c.add(p4);
        c.add(p5);
        c.add(js);

        b.addActionListener(e -> {
            String name = t1.getText();
            String department = t2.getText();
            String gender = "";
            String skil = "";

            if (r1.isSelected()) {
                gender = "male";
            } else {
                gender = "female";
            }

            if (c1.isSelected()) {
                skil = "java ";
            }
            if (c2.isSelected()) {
                skil = skil + "python ";
            }
            if (c3.isSelected()) {
                skil = skil + "sql";
            }

            try {
                Connection con = DBConnect.getConnection();
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO students (name, department, gender, skills) VALUES (?,?,?,?)");

                ps.setString(1, name);
                ps.setString(2, department);
                ps.setString(3, gender);
                ps.setString(4, skil);
                ps.executeUpdate();

                ps.close();
                con.close();

                loadData(m);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        c.setLayout(new GridLayout(6, 1, 10, 10));
        f1.setSize(400, 400);

        loadData(m);

        f1.setVisible(true);
    }

    void loadData(DefaultTableModel m) {
        m.setRowCount(0);

        try {
            Connection con = DBConnect.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT name, department, gender, skills FROM students");

            while (rs.next()) {
                m.addRow(new Object[]{
                    rs.getString("name"),
                    rs.getString("department"),
                    rs.getString("gender"),
                    rs.getString("skills")
                });
            }

            rs.close();
            st.close();
            con.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}