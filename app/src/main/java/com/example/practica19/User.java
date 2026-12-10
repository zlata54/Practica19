package com.example.practica19;

public class User {
    private String Name;
    private String State;
    private int Age;
    private int StateSignal;
    private String profileId;
    private int unreadCount;

    public User(String name, String state, int age, int stateSignal) {
        this(name, state, age, stateSignal, null);
    }

    public User(String name, String state, int age, int stateSignal, String profileId) {
        Name = name;
        State = state;
        Age = age;
        StateSignal = stateSignal;
        this.profileId = profileId;
    }

    public String getName() { return Name; }
    public void setName(String name) { Name = name; }

    public String getState() { return State; }
    public void setState(String state) { State = state; }

    public int getAge() { return Age; }
    public void setAge(int age) { Age = age; }

    public int getStateSignal() { return StateSignal; }
    public void setStateSignal(int stateSignal) { StateSignal = stateSignal; }

    public String getProfileId() { return profileId; }
    public void setProfileId(String profileId) { this.profileId = profileId; }

    public int getUnreadCount() { return unreadCount; }
    public void setUnreadCount(int unreadCount) { this.unreadCount = unreadCount; }
}
