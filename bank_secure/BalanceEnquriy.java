package bank.management.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class BalanceEnquriy extends JFrame implements ActionListener {

    String pin;
    JLabel label2;
    JButton b1;
    BalanceEnquriy(String pin){
        this.pin =pin;


        JLabel l3 = new JLabel();
        l3.setBounds(0,0,1550,830);
        add(l3);

        JLabel label1 = new JLabel("Your Current Balance ");
        label1.setForeground(Color.black);
        label1.setFont(new Font("System", Font.BOLD, 16));
        label1.setBounds(15,30,400,35);
        l3.add(label1);

        label2 = new JLabel();
        label2.setForeground(Color.black);
        label2.setFont(new Font("System", Font.BOLD, 20));
        label2.setBounds(15,80,400,35);
        l3.add(label2);

        b1 = new JButton("Back");
        b1.setBounds(140,220,150,35);
        b1.setBackground(new Color(65,125,128));
        b1.setForeground(Color.WHITE);
        b1.addActionListener(this);
        l3.add(b1);

        String balance = BankClient.ask("BALANCE");
        label2.setText(balance == null ? "Not available" : "Rs." + balance);

        setLayout(null);
        setSize(400,400);
        setLocation(300,150);
        //setUndecorated(true);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        setVisible(false);
        new main_Class(pin);
    }

    public static void main(String[] args) {
        new BalanceEnquriy("");
    }
}