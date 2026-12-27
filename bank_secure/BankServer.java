package bank.management.system;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.net.ssl.*;
import java.io.*;
import java.net.Socket;
import java.security.*;
import java.sql.*;
import java.util.Base64;

public class BankServer {
    static final String URL = "jdbc:mysql://localhost:3306/bankmanegementsystem?fallbackToSystemKeyStore=false";
    static final int MAX_TRIES = 3;
    static final long LOCK_MILLIS = 15 * 60 * 1000;
    static final SecureRandom RANDOM = new SecureRandom();

    public static void main(String[] args) throws IOException {
        if (System.getenv("DB_PASSWORD") == null || System.getenv("KEYSTORE_PASSWORD") == null) {
            System.out.println("Set DB_PASSWORD and KEYSTORE_PASSWORD first");
            return;
        }
        System.setProperty("javax.net.ssl.keyStore", "server.p12");
        System.setProperty("javax.net.ssl.keyStorePassword", System.getenv("KEYSTORE_PASSWORD"));
        try (var server = SSLServerSocketFactory.getDefault().createServerSocket(5000)) {
            System.out.println("Server running on port 5000 (TLS)");
            while (true) {
                Socket s = server.accept();
                new Thread(() -> handle(s)).start();
            }
        }
    }

    static void handle(Socket s) {
        String card = null;   // set only after a successful login
        String user = System.getenv().getOrDefault("DB_USER", "root");
        try (Socket socket = s;
             DataInputStream in = new DataInputStream(socket.getInputStream());
             DataOutputStream out = new DataOutputStream(socket.getOutputStream());
             Connection db = DriverManager.getConnection(URL, user, System.getenv("DB_PASSWORD"))) {

            while (true) {
                String[] req = in.readUTF().split("\\|", -1);
                String reply;
                try {
                    if (req[0].equals("LOGIN")) {
                        card = null;
                        reply = login(db, req[1], req[2]);
                        if (reply.equals("OK")) card = req[1];
                    } else if (req[0].equals("SIGNUP")) {
                        reply = signup(db, req);
                    } else if (card == null) {
                        reply = "ERROR|Please log in first";
                    } else if (req[0].equals("BALANCE")) {
                        reply = "OK|" + balance(db, card);
                    } else if (req[0].equals("DEPOSIT")) {
                        reply = transact(db, card, "Deposit", Integer.parseInt(req[1]));
                    } else if (req[0].equals("WITHDRAW")) {
                        reply = transact(db, card, "Withdrawl", Integer.parseInt(req[1]));
                    } else if (req[0].equals("STATEMENT")) {
                        ResultSet rs = prepare(db,
                            "SELECT date, type, amount FROM bank WHERE card_no = ?", card).executeQuery();
                        StringBuilder sb = new StringBuilder("OK|");
                        while (rs.next())
                            sb.append(rs.getString(1)).append('\t').append(rs.getString(2))
                              .append('\t').append(rs.getString(3)).append('\n');
                        reply = sb.toString();
                    } else if (req[0].equals("PIN") && req[1].matches("[0-9]{4}")) {
                        prepare(db, "UPDATE login SET pin = ? WHERE Card_No = ?", hash(req[1]), card).executeUpdate();
                        reply = "OK";
                    } else {
                        reply = "ERROR|Invalid request";
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    if (!db.getAutoCommit()) { db.rollback(); db.setAutoCommit(true); }
                    reply = "ERROR|Request failed";
                }
                out.writeUTF(reply);
            }
        } catch (EOFException | java.net.SocketException e) {
            // client closed the connection
        } catch (IOException | SQLException e) {
            e.printStackTrace();
        }
    }

    static PreparedStatement prepare(Connection db, String sql, String... values) throws SQLException {
        PreparedStatement ps = db.prepareStatement(sql);
        for (int i = 0; i < values.length; i++) ps.setString(i + 1, values[i]);
        return ps;
    }

    // PINs are stored as "salt:hash", never as plain text
    static String hash(String pin) throws GeneralSecurityException {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(pbkdf2(pin, salt));
    }

    static byte[] pbkdf2(String pin, byte[] salt) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(pin.toCharArray(), salt, 120_000, 256);
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
    }

    static boolean matches(String pin, String stored) throws GeneralSecurityException {
        String[] parts = stored.split(":");
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        return MessageDigest.isEqual(pbkdf2(pin, salt), Base64.getDecoder().decode(parts[1]));
    }

    static String login(Connection db, String card, String pin) throws Exception {
        db.setAutoCommit(false);
        ResultSet rs = prepare(db,
            "SELECT pin, failed_attempts, locked_until FROM login WHERE Card_No = ? FOR UPDATE", card).executeQuery();
        String reply = "ERROR|Incorrect Card Number or PIN";
        if (rs.next()) {
            long now = System.currentTimeMillis();
            if (rs.getLong(3) > now) {
                reply = "ERROR|Account locked. Try again later";
            } else if (matches(pin, rs.getString(1))) {
                prepare(db, "UPDATE login SET failed_attempts = 0, locked_until = 0 WHERE Card_No = ?", card).executeUpdate();
                reply = "OK";
            } else {
                int tries = rs.getInt(2) + 1;
                long until = tries >= MAX_TRIES ? now + LOCK_MILLIS : 0;
                if (until > 0) { tries = 0; reply = "ERROR|Too many wrong PINs. Locked for 15 minutes"; }
                prepare(db, "UPDATE login SET failed_attempts = ?, locked_until = ? WHERE Card_No = ?",
                        String.valueOf(tries), String.valueOf(until), card).executeUpdate();
            }
        }
        db.commit();
        db.setAutoCommit(true);
        return reply;
    }

    // req: SIGNUP, 10 personal fields, 9 additional fields, account type, services
    static String signup(Connection db, String[] r) throws Exception {
        if (r.length != 22) return "ERROR|Invalid request";
        String error = validate(r);
        if (error != null) return "ERROR|" + error;

        db.setAutoCommit(false);
        String form = String.valueOf(100000 + RANDOM.nextInt(900000));
        String card = "140996" + String.format("%010d", (long) (RANDOM.nextDouble() * 1e10));
        String pin = String.valueOf(1000 + RANDOM.nextInt(9000));

        String[] personal = new String[11], extra = new String[10];
        personal[0] = extra[0] = form;
        System.arraycopy(r, 1, personal, 1, 10);
        System.arraycopy(r, 11, extra, 1, 9);
        prepare(db, "INSERT INTO signup VALUES (?,?,?,?,?,?,?,?,?,?,?)", personal).executeUpdate();
        prepare(db, "INSERT INTO signup2 VALUES (?,?,?,?,?,?,?,?,?,?)", extra).executeUpdate();
        prepare(db, "INSERT INTO signup3 (Form_no, Account_Type, Card_No, Service_Required) VALUES (?,?,?,?)",
                form, r[20], card, r[21]).executeUpdate();
        // Card_No is the primary key, so a duplicate card number is rejected
        prepare(db, "INSERT INTO login (Form_no, Card_No, pin) VALUES (?,?,?)", form, card, hash(pin)).executeUpdate();
        db.commit();
        db.setAutoCommit(true);
        return "OK|" + card + "|" + pin;
    }

    static String validate(String[] r) {
        for (int i = 1; i <= 20; i++)
            if (r[i].trim().isEmpty()) return "Please fill in every field";
        if (!r[1].matches("[A-Za-z .']{2,40}")) return "Enter a valid name";
        if (!r[2].matches("[A-Za-z .']{2,40}")) return "Enter a valid father's name";
        if (r[5].length() > 100 || !r[5].matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) return "Enter a valid email";
        if (r[7].length() > 100) return "Address is too long";
        if (r[8].length() > 50 || r[10].length() > 50) return "City or state is too long";
        if (!r[9].matches("[1-9][0-9]{5}")) return "Pin code must be 6 digits";
        if (!r[16].matches("[A-Z]{5}[0-9]{4}[A-Z]")) return "PAN must look like ABCDE1234F";
        if (!r[17].matches("[0-9]{12}")) return "Aadhaar must be 12 digits";
        return null;
    }

    static int balance(Connection db, String card) throws SQLException {
        ResultSet rs = prepare(db, "SELECT type, amount FROM bank WHERE card_no = ?", card).executeQuery();
        int total = 0;
        while (rs.next())
            total += rs.getString(1).equals("Deposit") ? rs.getInt(2) : -rs.getInt(2);
        return total;
    }

    static String transact(Connection db, String card, String type, int amount) throws SQLException {
        if (amount <= 0 || amount > 1_000_000) return "ERROR|Enter an amount from 1 to 10,00,000";
        if (type.equals("Withdrawl") && amount > 10000) return "ERROR|Maximum withdrawal is Rs.10,000";

        db.setAutoCommit(false);
        prepare(db, "SELECT Card_No FROM login WHERE Card_No = ? FOR UPDATE", card).executeQuery();
        String reply = "OK";
        if (type.equals("Withdrawl") && balance(db, card) < amount) {
            reply = "ERROR|Insufficient Balance";
        } else {
            prepare(db, "INSERT INTO bank (card_no, date, type, amount) VALUES (?, ?, ?, ?)",
                    card, new java.util.Date().toString(), type, String.valueOf(amount)).executeUpdate();
        }
        db.commit();
        db.setAutoCommit(true);
        return reply;
    }
}
