package bank.management.system;

import java.io.*;
import java.net.Socket;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.swing.JOptionPane;

public class BankClient {
    static final String HOST = "localhost";   // change to the server's IP address
    static String card = "";      // logged-in card number
    static Socket socket;
    static DataInputStream in;
    static DataOutputStream out;
    static final java.util.List<String> form = new java.util.ArrayList<>();   // signup answers

    static synchronized String send(String... parts) throws IOException {
        if (socket == null) {
            // only trust the server certificate saved in client.p12
            System.setProperty("javax.net.ssl.trustStore", "client.p12");
            System.setProperty("javax.net.ssl.trustStorePassword", "changeit");
            SSLSocket ssl = (SSLSocket) SSLSocketFactory.getDefault().createSocket(HOST, 5000);
            SSLParameters params = ssl.getSSLParameters();
            params.setEndpointIdentificationAlgorithm("HTTPS");   // check the server name
            ssl.setSSLParameters(params);
            socket = ssl;
            in = new DataInputStream(socket.getInputStream());
            out = new DataOutputStream(socket.getOutputStream());
        }
        for (String part : parts)
            if (part.contains("|")) return "ERROR|The | character is not allowed";
        out.writeUTF(String.join("|", parts));
        return in.readUTF();
    }

    // returns the data if the server says OK, otherwise shows the error and returns null
    static String ask(String... parts) {
        try {
            String[] reply = send(parts).split("\\|", 2);
            if (reply[0].equals("OK")) return reply.length > 1 ? reply[1] : "";
            JOptionPane.showMessageDialog(null, reply[1]);
        } catch (IOException e) {
            socket = null;
            JOptionPane.showMessageDialog(null, "Cannot reach the bank server. Please log in again.");
        }
        return null;
    }
}
