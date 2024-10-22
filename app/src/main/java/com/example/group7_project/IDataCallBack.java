package com.example.group7_project;

public interface IDataCallBack {

    void onError(String errorMessage);
    void onDataRetrieved(int data);
    void onDataExists(boolean dataExists);
    void onComplete();
}
