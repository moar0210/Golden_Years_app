package com.example.group7_project;

public class User {
    public String name;
    public String email;
    public String password;
    public String phoneNum;
    public String birthDate;
    public String gender;
    public String country;


    // (Required)
    public User() {}

    public User(String name, String email, String password, String phoneNum, String birthDate, String gender, String country) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.phoneNum = phoneNum;
        this.birthDate = birthDate;
        this.gender = gender;
        this.country = country;
    }

    public String getName() {
        return name;
    }
}
