package tcpWork;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

// Клас для паралельної обробки запитів від кожного клієнта
public class ClientHandler extends Thread {
    private ObjectInputStream is;
    private ObjectOutputStream os;
    private boolean work;
    private MetroCardBank bnk;
    private Socket s;

    public ClientHandler(MetroCardBank bnk, Socket s) {
        this.bnk = bnk;
        this.s = s;
        this.work = true;
        try {
            // спочатку створюю OutputStream, щоб уникнути блокування
            this.os = new ObjectOutputStream(s.getOutputStream());
            this.is = new ObjectInputStream(s.getInputStream());
        } catch (IOException e) {
            System.out.println("Помилка створення потоків введення/виведення: " + e);
        }
    }

    @Override
    public void run() {
        // Синхронізую доступ до бази даних, щоб різні потоки не конфліктували
        synchronized (bnk) {
            System.out.println("Обробник клієнта запущено для: " + s);
            while (work) {
                try {
                    // Читаю об'єкт-запит від клієнта
                    Object obj = is.readObject();
                    processOperation(obj);
                } catch (IOException | ClassNotFoundException e) {
                    work = false;
                    System.out.println("З'єднання закрито або виникла Помилка: " + e);
                }
            }
            try {
                System.out.println("Обробник клієнта зупинено для: " + s);
                s.close();
            } catch (IOException ex) {
                System.out.println("Помилка закриття сокета: " + ex);
            }
        }
    }

    // Метод визначення типу операції та виклику відповідного обробника
    private void processOperation(Object obj) throws IOException, ClassNotFoundException {
        if (obj instanceof StopOperation) {
            finish();
        } else if (obj instanceof AddMetroCardOperation) {
            addCard(obj);
        } else if (obj instanceof AddMoneyOperation) {
            addMoney(obj);
        } else if (obj instanceof PayMoneyOperation) {
            payMoney(obj);
        } else if (obj instanceof RemoveCardOperation) {
            removeCard(obj);
        } else if (obj instanceof ShowBalanceOperation) {
            showBalance(obj);
        } else if (obj instanceof ShowCardInfoOperation) {
            showCardInfo(obj);
        } else {
            error();
        }
    }

    private void finish() throws IOException {
        work = false;
        os.writeObject("Завершення роботи " + s);
        os.flush(); // Обов'язкове очищення буфера
    }

    private void addCard(Object obj) throws IOException {
        bnk.addCard(((AddMetroCardOperation) obj).getCrd());
        os.writeObject("Картку успішно додано");
        os.flush();
    }

    private void addMoney(Object obj) throws IOException {
        AddMoneyOperation op = (AddMoneyOperation) obj;
        boolean res = bnk.addMoney(op.getSerNum(), op.getMoney());
        if (res) os.writeObject("Баланс успішно поповнено");
        else os.writeObject("Не вдалося поповнити баланс (картку не знайдено)");
        os.flush();
    }

    private void payMoney(Object obj) throws IOException {
        PayMoneyOperation op = (PayMoneyOperation) obj;
        boolean res = bnk.getMoney(op.getSerNum(), op.getMoney());
        if (res) os.writeObject("Оплату успішно здійснено");
        else os.writeObject("Не вдалося здійснити оплату (недостатньо коштів або картку не знайдено)");
        os.flush();
    }

    private void removeCard(Object obj) throws IOException {
        RemoveCardOperation op = (RemoveCardOperation) obj;
        boolean res = bnk.removeCard(op.getSerNum());
        if (res) os.writeObject("Картку метро успішно видалено: " + op.getSerNum());
        else os.writeObject("Не вдалося видалити картку: " + op.getSerNum());
        os.flush();
    }

    private void showBalance(Object obj) throws IOException {
        ShowBalanceOperation op = (ShowBalanceOperation) obj;
        int ind = bnk.findMetroCard(op.getSerNum());
        if (ind >= 0) {
            os.writeObject("Картка: " + op.getSerNum() + " | Поточний баланс: " + bnk.getStore().get(ind).getBalance());
        } else {
            os.writeObject("Не вдалося показати баланс для картки (не знайдено): " + op.getSerNum());
        }
        os.flush();
    }

    private void showCardInfo(Object obj) throws IOException {
        ShowCardInfoOperation op = (ShowCardInfoOperation) obj;
        int ind = bnk.findMetroCard(op.getSerNum());
        if (ind >= 0) {
            os.writeObject("Інформація про картку:\n" + bnk.getStore().get(ind).toString());
        } else {
            os.writeObject("Не вдалося знайти картку: " + op.getSerNum());
        }
        os.flush();
    }

    private void error() throws IOException {
        os.writeObject("Невідома операція");
        os.flush();
    }
}