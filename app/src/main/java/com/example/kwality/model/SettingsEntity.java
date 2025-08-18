package com.example.kwality.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "settings")
public class SettingsEntity {

    @PrimaryKey
    @NonNull
    public String id = "singleton"; // single record only

    public boolean rememberLogin;
    public boolean biometricEnabled;
    public String savedMobile;
    public long updatedAt;
    public String policyId;
}