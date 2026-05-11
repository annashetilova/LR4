package tcpWork;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

// Головний клас TCP-сервера
public class MetroServer extends Thread {
    private MetroCardBank bnk;          // База даних сервера
    private ServerSocket servSock;      // Серверний сокет
    private int serverPort;             // Порт для прослуховування

    public MetroServer(int port) {
        this.bnk = new MetroCardBank();
        this.serverPort = port;
    }

    public MetroCardBank getBnk() { return bnk; }

    @Override
    public void run() {
        try {
            // Відкриваю сокет і починаю слухати порт
            this.servSock = new ServerSocket(serverPort);
            System.out.println("Сервер метро запущено");
            while (true) {
                System.out.println("Очікування нового клієнта...");
                // Приймаю підключення нового клієнта
                Socket sock = servSock.accept();
                System.out.println("Новий клієнт підключився: " + sock);
                // Запускаю обробник для клієнта в окремому потоці
                ClientHandler ch = new ClientHandler(this.getBnk(), sock);
                ch.start();
            }
        } catch (IOException e) {
            System.out.println("Помилка на сервері: " + e);
        } finally {
            try {
                if (servSock != null) servSock.close();
                System.out.println("Сервер метро зупинено");
            } catch (IOException ex) {
                System.out.println("Помилка закриття сервера: " + ex);
            }
        }
    }

    public static void main(String[] args) {
        MetroServer srv = new MetroServer(7891);
        srv.start();
    }
}