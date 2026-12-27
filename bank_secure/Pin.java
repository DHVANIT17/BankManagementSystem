package bank.management.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Pin extends JFrame implements ActionListener {
    JButton b1,b2;
    JPasswordField p1,p2;
    String pin;
    Pin(String pin){
        this.pin =pin;


        JLabel label1 = new JLabel("CHANGE YOUR PIN");
        label1.setForeground(Color.black);
        label1.setFont(new Font("System", Font.BOLD, 16));
        label1.setBounds(15,30,400,35);
        add(label1);


        JLabel label2 = new JLabel("New PIN: ");
        label2.setForeground(Color.black);
        label2.setFont(new Font("System", Font.BOLD, 16));
        label2.setBounds(15,90,150,35);
        add(label2);

        p1 = new JPasswordField();
        p1.setBackground(new Color(65,125,128));
        p1.setForeground(Color.WHITE);
        p1.setBounds(160,90,180,25);
        p1.setFont(new Font("Raleway", Font.BOLD,22));
        add(p1);

        JLabel label3 = new JLabel("Re-Enter New PIN: ");
        label3.setForeground(Color.black);
        label3.setFont(new Font("System", Font.BOLD, 16));
        label3.setBounds(15,130,400,35);
        add(label3);

        p2 = new JPasswordField();
        p2.setBackground(new Color(65,125,128));
        p2.setForeground(Color.WHITE);
        p2.setBounds(160,130,180,25);
        p2.setFont(new Font("Raleway", Font.BOLD,22));
        add(p2);



        b1 = new JButton("CHANGE");
        b1.setBounds(190,170,150,35);
        b1.setBackground(new Color(65,125,128));
        b1.setForeground(Color.WHITE);
        b1.addActionListener(this);
        add(b1);

        b2 = new JButton("BACK");
        b2.setBounds(190,215,150,35);
        b2.setBackground(new Color(65,125,128));
        b2.setForeground(Color.WHITE);
        b2.addActionListener(this);
        add(b2);


        setLayout(null);
        setSize(400,400);
        setLocation(300,150);
        //setUndecorated(true);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource()==b1){
            String pin1 = new String(p1.getPassword());
            String pin2 = new String(p2.getPassword());
            if (!pin1.matches("[0-9]{4}")){
                JOptionPane.showMessageDialog(null,"PIN must be 4 digits");
                return;
            }
            if (!pin1.equals(pin2)){
                JOptionPane.showMessageDialog(null,"Entered PIN does not match");
                return;
            }
            if (BankClient.ask("PIN", pin1) == null) return;
            JOptionPane.showMessageDialog(null,"PIN changed successfully");
        }
        setVisible(false);
        new main_Class(pin);
    }

    public static void main(String[] args) {
        new Pin("");
    }
}