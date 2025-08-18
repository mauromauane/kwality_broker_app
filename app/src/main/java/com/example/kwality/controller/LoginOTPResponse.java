package com.example.kwality.controller;

import java.io.Serializable;

public class LoginOTPResponse implements Serializable {

    private int authOtpIid;

    public int getAuthOtpIid() {
        return authOtpIid;
    }

    public void setAuthOtpIid(int authOtpIid) {
        this.authOtpIid = authOtpIid;
    }

    @Override
    public String toString() {
        return "LoginOTPResponse{" +
                "authOtpIid=" + authOtpIid +
                '}';
    }
}
