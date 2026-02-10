import java.io.*;
import java.net.*;

public class ClientHandler implements Runnable {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String studentName;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            out.println("Digite seu nome:");
            studentName = in.readLine();
            ChatServer.broadcast(">>> " + studentName + " entrou!", this);

            String message;
            while ((message = in.readLine()) != null) {
                if (message.equalsIgnoreCase("/sair")) break;
                ChatServer.broadcast("[" + studentName + "]: " + message, this);
            }
        } catch (IOException e) {
            System.err.println("Conexão Perdida.");
        } finally {
            try {
                ChatServer.removeClient(this);
                socket.close();
            } catch (IOException e) { e.printStackTrace(); }
        }
    }

    public void sendMessage(String message) {
        out.println(message);
    }
}