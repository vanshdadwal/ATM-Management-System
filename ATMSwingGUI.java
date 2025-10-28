import javax.swing.*;
import java.awt.event.*;
import java.util.*;
import java.io.*;

// ------------------- Customer Class -------------------
class Customer {
    String name;
    int accountNumber;
    int pin;
    double balance;

    Customer(String name, int accountNumber, int pin, double balance) {
        this.name = name;
        this.accountNumber = accountNumber;
        this.pin = pin;
        this.balance = balance;
    }

    @Override
    public String toString() {
        return name + "," + accountNumber + "," + pin + "," + balance;
    }
}

// ------------------- Bank Class -------------------
class Bank {
    private ArrayList<Customer> customers = new ArrayList<>();
    private final String fileName = "customers.txt";

    public Bank() {
        loadCustomers();
    }

    // Load customers from file
    private void loadCustomers() {
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length == 4) {
                    String name = data[0];
                    int accNo = Integer.parseInt(data[1]);
                    int pin = Integer.parseInt(data[2]);
                    double balance = Double.parseDouble(data[3]);
                    customers.add(new Customer(name, accNo, pin, balance));
                }
            }
        } catch (FileNotFoundException e) {
            // Default customers if file not found
            customers.add(new Customer("Vansh", 101, 1234, 5000));
            customers.add(new Customer("Riya", 102, 2222, 8000));
            customers.add(new Customer("Amit", 103, 3333, 10000));
            saveCustomers();
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }

    // Save customers to file
    public void saveCustomers() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {
            for (Customer c : customers) {
                bw.write(c.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error writing file: " + e.getMessage());
        }
    }

    // Login existing customer
    public Customer login(int accNo, int pin) {
        for (Customer c : customers) {
            if (c.accountNumber == accNo && c.pin == pin) {
                return c;
            }
        }
        return null;
    }

    // Create new customer
    public void createAccount(String name, int accNo, int pin, double balance) {
        for (Customer c : customers) {
            if (c.accountNumber == accNo) {
                JOptionPane.showMessageDialog(null, "⚠️ Account number already exists!");
                return;
            }
        }
        Customer newCust = new Customer(name, accNo, pin, balance);
        customers.add(newCust);
        saveCustomers();
        JOptionPane.showMessageDialog(null, "✅ Account created successfully!");
    }
}

// ------------------- GUI Class -------------------
public class ATMSwingGUI {
    static Bank bank = new Bank();

    public static void main(String[] args) {
        showLoginWindow();
    }

    // Login Window
    public static void showLoginWindow() {
        JFrame frame = new JFrame("ATM Login");
        frame.setSize(400, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);

        JLabel accLabel = new JLabel("Account Number:");
        accLabel.setBounds(20, 20, 120, 25);
        frame.add(accLabel);

        JTextField accField = new JTextField();
        accField.setBounds(150, 20, 150, 25);
        frame.add(accField);

        JLabel pinLabel = new JLabel("PIN:");
        pinLabel.setBounds(20, 60, 120, 25);
        frame.add(pinLabel);

        JPasswordField pinField = new JPasswordField();
        pinField.setBounds(150, 60, 150, 25);
        frame.add(pinField);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(50, 120, 120, 30);
        frame.add(loginBtn);

        JButton createBtn = new JButton("Create Account");
        createBtn.setBounds(200, 120, 140, 30);
        frame.add(createBtn);

        loginBtn.addActionListener(e -> {
            try {
                int acc = Integer.parseInt(accField.getText());
                int pin = Integer.parseInt(new String(pinField.getPassword()));
                Customer current = bank.login(acc, pin);
                if (current != null) {
                    JOptionPane.showMessageDialog(frame, "Welcome, " + current.name + "!");
                    frame.dispose();
                    showMainMenu(current);
                } else {
                    JOptionPane.showMessageDialog(frame, "Invalid Account or PIN!");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Enter valid numbers!");
            }
        });

        createBtn.addActionListener(e -> {
            JTextField nameField = new JTextField();
            JTextField accFieldNew = new JTextField();
            JTextField pinFieldNew = new JTextField();
            JTextField balField = new JTextField();

            Object[] message = {
                "Name:", nameField,
                "Account Number:", accFieldNew,
                "PIN:", pinFieldNew,
                "Opening Balance:", balField
            };

            int option = JOptionPane.showConfirmDialog(frame, message, "Create New Account", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                try {
                    String name = nameField.getText();
                    int accNo = Integer.parseInt(accFieldNew.getText());
                    int pin = Integer.parseInt(pinFieldNew.getText());
                    double balance = Double.parseDouble(balField.getText());
                    bank.createAccount(name, accNo, pin, balance);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(frame, "Enter valid numbers!");
                }
            }
        });

        frame.setVisible(true);
    }

    // Main Menu Window
    public static void showMainMenu(Customer customer) {
        JFrame frame = new JFrame("ATM Menu - " + customer.name);
        frame.setSize(400, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);

        JButton balanceBtn = new JButton("Check Balance");
        balanceBtn.setBounds(50, 50, 150, 30);
        frame.add(balanceBtn);

        JButton depositBtn = new JButton("Deposit");
        depositBtn.setBounds(50, 100, 150, 30);
        frame.add(depositBtn);

        JButton withdrawBtn = new JButton("Withdraw");
        withdrawBtn.setBounds(50, 150, 150, 30);
        frame.add(withdrawBtn);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBounds(50, 200, 150, 30);
        frame.add(logoutBtn);

        balanceBtn.addActionListener(e -> JOptionPane.showMessageDialog(frame,
                "Your balance: ₹" + customer.balance));

        depositBtn.addActionListener(e -> {
            String amountStr = JOptionPane.showInputDialog(frame, "Enter amount to deposit:");
            try {
                double amt = Double.parseDouble(amountStr);
                customer.balance += amt;
                bank.saveCustomers();
                JOptionPane.showMessageDialog(frame, "₹" + amt + " deposited successfully!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Invalid amount!");
            }
        });

        withdrawBtn.addActionListener(e -> {
            String amountStr = JOptionPane.showInputDialog(frame, "Enter amount to withdraw:");
            try {
                double amt = Double.parseDouble(amountStr);
                if (amt <= customer.balance) {
                    customer.balance -= amt;
                    bank.saveCustomers();
                    JOptionPane.showMessageDialog(frame, "₹" + amt + " withdrawn successfully!");
                } else {
                    JOptionPane.showMessageDialog(frame, "Insufficient balance!");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Invalid amount!");
            }
        });

        logoutBtn.addActionListener(e -> {
            bank.saveCustomers();
            JOptionPane.showMessageDialog(frame, "You have logged out!");
            frame.dispose();
            showLoginWindow();
        });

        frame.setVisible(true);
    }
}