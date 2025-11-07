package com.example.calender;

import android.app.Application;
import android.content.Context;
import androidx.multidex.MultiDex;

import com.example.calender.database.RealmHelper;
import com.jakewharton.threetenabp.AndroidThreeTen;

import io.realm.Realm;
import io.realm.RealmConfiguration;

public class MyApplication extends Application {
    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        MultiDex.install(this);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        
        // Initialize ThreeTenABP
        AndroidThreeTen.init(this);

        // Initialize Realm
        Realm.init(this);
        
        // Configure Realm
        RealmConfiguration config = new RealmConfiguration.Builder()
                .name("calender.realm")
                .schemaVersion(1)
                .deleteRealmIfMigrationNeeded() // Useful during development
                .allowWritesOnUiThread(true) // Allow writes on the UI thread for development
                .build();
                
        Realm.setDefaultConfiguration(config);
    }

    @Override
    public void onTerminate() {
        super.onTerminate();
        // Close the Realm instance when the app is terminated
        RealmHelper.getInstance().close();
    }
}
