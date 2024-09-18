package com.example.group7_project;

public class User {
    public String firstName;
    public String email;
    public String password;
    public String phoneNum;
    public String birthDate;
    public String gender;
    public String country;

    // (Required)
    public User() {}

    public User(String firstName, String email, String password, String phoneNum, String birthDate, String gender, String country) {
        this.firstName = firstName;
        this.email = email;
        this.password = password;
        this.phoneNum = phoneNum;
        this.birthDate = birthDate;
        this.gender = gender;
        this.country = country;
    }
}
