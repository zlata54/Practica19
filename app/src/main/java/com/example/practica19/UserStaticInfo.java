package com.example.practica19;

import java.util.ArrayList;
import java.util.List;

public class UserStaticInfo {
    public static final String POSITION = "position";

    public static final List<User> users = new ArrayList<>();

    public UserStaticInfo() {
        if (users.size() == 0) {
            AddUsersInList();
        }
    }

    private void AddUsersInList() {
        users.add(new User("Алексей", "Готов к работе", 22, 1));
        users.add(new User("Екатерина", "Отвечу позже", 24, 2));
        users.add(new User("Дмитрий", "В командировке", 31, 0));
        users.add(new User("Ольга", "Онлайн", 19, 1));
        users.add(new User("Сергей", "Не беспокоить", 45, 2));
    }
}