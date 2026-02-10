import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ChatServer {
    private static final int PORT = 12345;
    // Map que organiza: Nome da Sala -> Conjunto de Estudantes
    private static Map<String, Set<ClientHandler>> rooms = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        System.out.println("--- Servidor de Salas de Estudo Iniciado ---");
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = serverSocket.accept();
                new Thread(new ClientHandler(socket)).start();
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    // Envia mensagem apenas para quem está na mesma sala
    public static void broadcast(String message, String room, ClientHandler excludeUser) {
        Set<ClientHandler> usersInRoom = rooms.get(room);
        if (usersInRoom != null) {
            for (ClientHandler client : usersInRoom) {
                if (client != excludeUser) {
                    client.sendMessage(message);
                }
            }
        }
    }

    public static void joinRoom(String roomName, ClientHandler client) {
        rooms.computeIfAbsent(roomName, k -> new HashSet<>()).add(client);
        System.out.println("Estudante entrou na sala: " + roomName);
    }

    public static void leaveRoom(String roomName, ClientHandler client) {
        if (rooms.containsKey(roomName)) {
            rooms.get(roomName).remove(client);
        }
    }

    public static void switchRoom(String oldRoom, String newRoom, ClientHandler client) {
        // 1. Remove da sala antiga
        if (oldRoom != null && rooms.containsKey(oldRoom)) {
            rooms.get(oldRoom).remove(client);
        }
        // 2. Adiciona na nova sala
        rooms.computeIfAbsent(newRoom, k -> new HashSet<>()).add(client);
        System.out.println("Estudante movido para: " + newRoom);
    }
}
