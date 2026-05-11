package tcpWork;

import java.util.ArrayList;

// Центральне сховище всіх зареєстрованих карток (База даних сервера)
public class MetroCardBank {
    private ArrayList<MetroCard> store; // Список карток

    public MetroCardBank() {
        store = new ArrayList<>();
    }

    public ArrayList<MetroCard> getStore() {
        return store;
    }

    // Пошук картки за серійним номером. Повертає індекс у масиві або -1, якщо не знайдено
    public int findMetroCard(String serNum) {
        for (int i = 0; i < store.size(); i++) {
            if (store.get(i).getSerNum().equals(serNum)) return i;
        }
        return -1;
    }

    // Кількість зареєстрованих карток
    public int numCards() {
        return store.size();
    }

    // Додавання нової картки до сховища
    public void addCard(MetroCard newCard) {
        store.add(newCard);
    }

    // Видалення картки зі сховища
    public boolean removeCard(String serNum) {
        int idx = findMetroCard(serNum);
        if (idx != -1) {
            store.remove(idx);
            return true;
        }
        return false;
    }

    // Поповнення рахунку картки
    public boolean addMoney(String serNum, double money) {
        int idx = findMetroCard(serNum);
        if (idx != -1) {
            MetroCard card = store.get(idx);
            card.setBalance(card.getBalance() + money);
            return true;
        }
        return false;
    }

    // Зняття коштів за проїзд
    public boolean getMoney(String serNum, double money) {
        int idx = findMetroCard(serNum);
        if (idx != -1) {
            MetroCard card = store.get(idx);
            if (card.getBalance() >= money) { // Перевірка чи достатньо коштів
                card.setBalance(card.getBalance() - money);
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        StringBuilder buf = new StringBuilder("Список карток метро:");
        for (MetroCard c : store) {
            buf.append("\n\n").append(c);
        }
        return buf.toString();
    }
}