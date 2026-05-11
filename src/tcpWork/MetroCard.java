package tcpWork;

import java.io.Serializable;

// Клас, що представляє саму пластикову картку метро
public class MetroCard implements Serializable {
    private String serNum;      // Серійний номер картки
    private User usr;           // Власник картки
    private String colledge;    // Університет, що видав картку
    private double balance;     // Залишок коштів на рахунку

    public MetroCard() {}

    // Гетери та сетери
    public String getSerNum() { return serNum; }
    public void setSerNum(String serNum) { this.serNum = serNum; }
    public User getUsr() { return usr; }
    public void setUsr(User usr) { this.usr = usr; }
    public String getColledge() { return colledge; }
    public void setColledge(String colledge) { this.colledge = colledge; }
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }

    @Override
    public String toString() {
        return "№: " + serNum + "\nКористувач: " + usr + "\nУніверситет: " + colledge + "\nБаланс: " + balance;
    }
}