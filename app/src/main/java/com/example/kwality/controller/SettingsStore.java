package com.example.kwality.controller;

import android.content.Context;

import com.example.kwality.dao.SettingsDao;
import com.example.kwality.data.AppDatabase;
import com.example.kwality.model.SettingsEntity;

public class SettingsStore {

    private final SettingsDao dao;

    public SettingsStore(Context ctx) {
        dao = AppDatabase.get(ctx).settingsDao();
    }

    public SettingsEntity load() {
        SettingsEntity s = dao.get();
        if (s == null) {
            s = new SettingsEntity();
            s.id = "singleton";
            s.rememberLogin = false;
            s.biometricEnabled = false;
            s.savedMobile = null;
            s.updatedAt = System.currentTimeMillis();
            dao.upsert(s);
        }
        return s;
    }

    public void save(SettingsEntity s) {
        s.updatedAt = System.currentTimeMillis();
        dao.upsert(s);
    }

    public void setRememberLogin(boolean remember,boolean biometric, String mobile,String policyId) {
        SettingsEntity s = load();
        s.rememberLogin = remember;
        s.savedMobile = remember ? mobile : null;
        s.policyId = policyId;
        s.biometricEnabled = biometric;
        save(s);
    }

    public void setBiometricEnabled(boolean enabled, String policyId) {
        SettingsEntity s = load();
        s.biometricEnabled = enabled;
        s.policyId = policyId;
        save(s);
    }
}
