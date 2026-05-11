package tcpWork;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;

// Клас, що моделює роботу термінала метро (клієнтська частина)
public class Client {
    private Socket socket;
    private ObjectInputStream is;
    private ObjectOutputStream os;

    // Конструктор ініціалізації з'єднання
    public Client(String server, int port) {
        try {
            socket = new Socket();
            // Спроба підключення до сервера з таймаутом 1 секунда
            socket.connect(new InetSocketAddress(server, port), 1000);
            os = new ObjectOutputStream(socket.getOutputStream());
            is = new ObjectInputStream(socket.getInputStream());
        } catch (InterruptedIOException e) {
            System.out.println("Час очікування з'єднання вичерпано: " + e);
        } catch (IOException e) {
            System.out.println("Помилка підключення до сервера: " + e);
        }
    }

    // Завершення роботи термінала
    public void finish() {
        try {
            os.writeObject(new StopOperation());
            os.flush();
            System.out.println(is.readObject()); // Читаємо відповідь від сервера
        } catch (IOException | ClassNotFoundException ex) {
            System.out.println("Помилка при завершенні: " + ex);
        }
    }

    // Відправка будь-якої операції на сервер
    public void applyOperation(CardOperation op) {
        try {
            os.writeObject(op);
            os.flush();
            System.out.println(is.readObject()); // Читаємо звіт про операцію від сервера
        } catch (IOException | ClassNotFoundException ex) {
            System.out.println("Помилка виконання операції: " + ex);
        }
    }

    public static void main(String[] args) {
        System.out.println("--- Клієнт 1: Реєстрація картки ---");
        Client cl1 = new Client("localhost", 7891);
        AddMetroCardOperation op = new AddMetroCardOperation();
        op.getCrd().setUsr(new User("Анна", "Шетілова", "Ж", "07.08.2006"));
        op.getCrd().setSerNum("00001");
        op.getCrd().setColledge("ХНУ ім. В. Н. Каразіна");
        op.getCrd().setBalance(25);
        cl1.applyOperation(op);
        cl1.finish();

        System.out.println("\n--- Клієнт 2: Операції з коштами та інфо ---");
        Client cl2 = new Client("localhost", 7891);
        cl2.applyOperation(new AddMoneyOperation("00001", 100));     // Поповнення
        cl2.applyOperation(new ShowBalanceOperation("00001"));       // Баланс
        cl2.applyOperation(new PayMoneyOperation("00001", 15));      // Оплата проїзду
        cl2.applyOperation(new ShowCardInfoOperation("00001"));      // Повна інформація
        cl2.finish();

        System.out.println("\n--- Клієнт 3: Видалення картки ---");
        Client cl3 = new Client("localhost", 7891);
        cl3.applyOperation(new RemoveCardOperation("00001"));        // Видалення
        cl3.applyOperation(new ShowBalanceOperation("00001"));       // Спроба отримати баланс видаленої картки
        cl3.finish();
    }
}