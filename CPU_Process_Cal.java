import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class CPU_Process_Cal{

	public void form() {
		JFrame j1 = new JFrame("CPU Process Form");
		Container c = j1.getContentPane();
		c.setLayout(new GridLayout(5, 1, 10, 10));

		JLabel l1 = new JLabel("Process :");
		JTextField t1 = new JTextField();

		JLabel l2 = new JLabel("CPU Burst :");
		JTextField t2 = new JTextField();

		JLabel l3 = new JLabel("AT :");
		JTextField t3 = new JTextField();

		JButton btn = new JButton("Add");
		JButton sel = new JButton("Select");
		JButton cal = new JButton("Calculate");

		

		String[] col = {"Process", "CPU burst", "AT", "WT", "TAT", "RT"};

		DefaultTableModel tab1 = new DefaultTableModel(col, 0);
		JTable t = new JTable(tab1);

		JScrollPane js = new JScrollPane(t);

		Panel p1 = new Panel(new GridLayout(1, 2));
		Panel p2 = new Panel(new GridLayout(1, 2));
		Panel p3 = new Panel(new GridLayout(1, 2));
		Panel p4 = new Panel(new GridLayout(1, 3));

		p1.add(l1);
		p1.add(t1);

		p2.add(l2);
		p2.add(t2);

		p3.add(l3);
		p3.add(t3);

		p4.add(btn);
		p4.add(sel);
		p4.add(cal);

		c.add(p1);
		c.add(p2);
		c.add(p3);
		c.add(p4);
		c.add(js);

		btn.addActionListener(e -> {
			try {
				String process = t1.getText();
				int burst = Integer.parseInt(t2.getText());
				int at = Integer.parseInt(t3.getText());

				Connection con = DBConnect.getConnection();
				PreparedStatement ps = con.prepareStatement("INSERT INTO processes (process, cpu_burst, at) VALUES (?,?,?)");
				ps.setString(1, process);
				ps.setInt(2, burst);
				ps.setInt(3, at);
				ps.executeUpdate();
				ps.close();
				con.close();

				t1.setText("");
				t2.setText("");
				t3.setText("");

				JOptionPane.showMessageDialog(j1, "Data Added");
			} catch (NumberFormatException ex) {
				JOptionPane.showMessageDialog(j1, "CPU Burst and AT Must be numbers !!");
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		});

		sel.addActionListener(e -> {
			tab1.setRowCount(0);

			try {
				Connection con = DBConnect.getConnection();
				Statement st = con.createStatement();
				ResultSet rs = st.executeQuery("SELECT * FROM processes");

				while (rs.next()) {
					tab1.addRow(new Object[] {
						rs.getString("process"),
						rs.getInt("cpu_burst"),
						rs.getInt("at")
					});
				}

				rs.close();
				st.close();
				con.close();
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		});
		
		cal.addActionListener(e -> {
			tab1.setRowCount(0);

			try {
				Connection con = DBConnect.getConnection();
				Statement st = con.createStatement();
				
				
				
				ResultSet rs = st.executeQuery("SELECT * FROM processes");

				while (rs.next()) {
					tab1.addRow(new Object[] {
						rs.getString("process"),
						rs.getInt("cpu_burst"),
						rs.getInt("at")
					});
				}

				rs.close();
				st.close();
				con.close();
			} catch (Exception ex) {
				ex.printStackTrace();
			}
			
			
		});

		j1.setSize(400, 300);
		j1.setVisible(true);
	}
}