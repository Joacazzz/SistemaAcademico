import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ChatClient {
    public static void main(String[] args) {
        try (Socket socket = new Socket("localhost", 12345)) {
            new Thread(() -> {
                try {
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    String msg;
                    while ((msg = in.readLine()) != null) System.out.println(msg);
                } catch (IOException e) { System.out.println("Conexão fechada."); }
            }).start();

            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            Scanner sc = new Scanner(System.in);
            while (true) {
                String texto = sc.nextLine();
                out.println(texto);
                if (texto.equalsIgnoreCase("/sair")) break;
            }
        } catch (IOException e) { e.printStackTrace(); }
    }
}
