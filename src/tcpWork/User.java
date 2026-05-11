package tcpWork;

import java.io.Serializable;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

// Клас, що описує користувача картки (студента)
public class User implements Serializable {
    // Формат для зручного перетворення дати у рядок і навпаки
    private static final DateFormat dateFormatter = new SimpleDateFormat("dd.MM.yyyy");
    private String name;
    private String surName;
    private String sex;
    private Date birthday;

    // Конструктор з ініціалізацією всіх полів
    public User(String name, String surName, String sex, String birthday) {
        this.name = name;
        this.surName = surName;
        this.sex = sex;
        try {
            this.birthday = dateFormatter.parse(birthday);
        } catch (ParseException ex) {
            System.out.println("Помилка обробки дати: " + ex);
        }
    }

    // Конструктор за замовчуванням
    public User() {}

    // Гетери та сетери
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSurName() { return surName; }
    public void setSurName(String surName) { this.surName = surName; }
    public String getSex() { return sex; }
    public void setSex(String sex) { this.sex = sex; }
    public Date getBirthday() { return birthday; }
    public void setBirthday(Date birthday) { this.birthday = birthday; }

    @Override
    public String toString() {
        return name + " " + surName + " " + sex + " " + dateFormatter.format(birthday);
    }
}