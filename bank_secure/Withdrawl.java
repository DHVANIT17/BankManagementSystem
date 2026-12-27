package bank.management.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Withdrawl extends JFrame implements ActionListener {

    String pin;
    TextField textField;

    JButton b1, b2;
    Withdrawl(String pin){
        this.pin=pin;

        JLabel l3 = new JLabel();
        l3.setBounds(0,0,1350,680);
        add(l3);

        JLabel label1 = new JLabel("MAXIMUM WITHDRAWAL IS RS.10,000");
        label1.setForeground(Color.black);
        label1.setFont(new Font("System", Font.BOLD, 16));
        label1.setBounds(15,50,400,35);
        l3.add(label1);

        JLabel label2 = new JLabel("PLEASE ENTER YOUR AMOUNT");
        label2.setForeground(Color.black);
        label2.setFont(new Font("System", Font.BOLD, 16));
        label2.setBounds(15,90,400,35);
        l3.add(label2);


        textField = new TextField();
        textField.setBackground(new Color(65,125,128,255));
        textField.setForeground(Color.WHITE);
        textField.setBounds(15,140,320,28);
        textField.setFont(new Font("Raleway", Font.BOLD,22));
        l3.add(textField);


        b1 = new JButton("WITHDRAW");
        b1.setBounds(185,200,150,30);
        b1.setBackground(new Color(65,125,128));
        b1.setForeground(Color.WHITE);
        b1.addActionListener(this);
        l3.add(b1);

        b2 = new JButton("BACK");
        b2.setBounds(185,249,150,30);
        b2.setBackground(new Color(65,125,128));
        b2.setForeground(Color.WHITE);
        b2.addActionListener(this);
        l3.add(b2);

        setLayout(null);
        setSize(400,400);
        setLocation(300,150);
        //setUndecorated(true);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource()==b1){
            String amount = textField.getText().trim();
            if (!amount.matches("[1-9][0-9]{0,6}")){
                JOptionPane.showMessageDialog(null,"Enter a valid amount to withdraw");
                return;
            }
            if (BankClient.ask("WITHDRAW", amount) == null) return;
            JOptionPane.showMessageDialog(null,"Rs. "+amount+" Debited Successfully");
        }
        setVisible(false);
        new main_Class(pin);
    }

    public static void main(String[] args) {
        new Withdrawl("");
    }
}