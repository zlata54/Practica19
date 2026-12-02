package com.example.practica19;

import java.util.ArrayList;
import java.util.List;

public class UserStaticInfo {
    public static final String POSITION = "position";
    public static final String USERS_SIGN_IN_INFO = "UsersSignInInfo";
    public static final String USERS_PROFILE_INFO = "UsersProfileInfo";
    public static final String PASSWORD = "password";
    public static final String PROFILE_ID = "profileId";
    public static final String NAME = "name";
    public static final String AGE = "age";
    public static final String STATE = "state";
    public static final String LOGIN = "login";
    public static final String APP_PREFERENCES = "mysettings";
    public static String profileId;
    public static final List<User> users = new ArrayList<>();

    public UserStaticInfo() {
        if (users.isEmpty()) AddUsersInList();
    }

    private void AddUsersInList() {
        users.add(new User("Алексей", "Готов к работе", 22, 1));
        users.add(new User("Екатерина", "Отвечу позже", 24, 2));
        users.add(new User("Дмитрий", "В командировке", 31, 0));
        users.add(new User("Ольга", "Онлайн", 19, 1));
        users.add(new User("Сергей", "Не беспокоить", 45, 2));
    }
}
