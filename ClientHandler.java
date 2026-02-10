import java.io.*;
import java.net.*;

public class ClientHandler implements Runnable {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String studentName;
    private String currentRoom;

    public ClientHandler(Socket socket) { this.socket = socket; }

    @Override
    public void run() {
        try {
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            out.println("Digite seu nome:");
            studentName = in.readLine();

            out.println("Digite a sala que deseja entrar (ex: Matematica, Java, Historia):");
            currentRoom = in.readLine().toLowerCase(); // Normaliza para minúsculo

            // Adiciona o aluno na sala escolhida
            ChatServer.joinRoom(currentRoom, this);
            ChatServer.broadcast(">>> " + studentName + " entrou na sala de " + currentRoom + "!", currentRoom, this);

            String message;
            while ((message = in.readLine()) != null) {
                // Comando para SAIR do sistema
                if (message.equalsIgnoreCase("/sair")) {
                    break;
                }

                // Comando para TROCAR de sala (Ex: /sala historia)
                else if (message.startsWith("/sala ")) {
                    String novaSala = message.substring(6).trim().toLowerCase();

                    ChatServer.broadcast("<<< " + studentName + " mudou para a sala " + novaSala, currentRoom, this);

                    String salaAntiga = currentRoom;
                    currentRoom = novaSala;
                    ChatServer.switchRoom(salaAntiga, currentRoom, this);

                    out.println("--- Você entrou na sala: " + currentRoom + " ---");
                    ChatServer.broadcast(">>> " + studentName + " chegou na sala!", currentRoom, this);
                }

                // Mensagem normal
                else {
                    ChatServer.broadcast("[" + studentName + "]: " + message, currentRoom, this);
                }
            }
        } catch (IOException e) {
            System.err.println("Conexão perdida.");
        } finally {
            ChatServer.leaveRoom(currentRoom, this);
            try { socket.close(); } catch (IOException e) { e.printStackTrace(); }
        }
    }

    public void sendMessage(String message) { out.println(message); }
}
