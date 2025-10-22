package com.advance.floatingserviceinteraction.presentation.service;

public interface ServiceCallback {
    void onMessageFromService(String message);

    void onRequestCloseActivity();
}
