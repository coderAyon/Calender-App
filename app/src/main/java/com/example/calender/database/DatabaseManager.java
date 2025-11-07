package com.example.calender.database;

import com.example.calender.model.Event;

import io.realm.Realm;
import io.realm.RealmResults;

public class DatabaseManager {
    private static DatabaseManager instance;
    private final Realm realm;

    private DatabaseManager() {
        realm = Realm.getDefaultInstance();
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public void saveEvent(Event event) {
        realm.executeTransaction(realm -> {
            realm.copyToRealmOrUpdate(event);
        });
    }

    public RealmResults<Event> getAllEvents() {
        return realm.where(Event.class).findAll();
    }

    public Event getEvent(String id) {
        return realm.where(Event.class).equalTo("id", id).findFirst();
    }

    public void deleteEvent(String id) {
        realm.executeTransaction(realm -> {
            Event event = realm.where(Event.class).equalTo("id", id).findFirst();
            if (event != null) {
                event.deleteFromRealm();
            }
        });
    }

    public void close() {
        if (realm != null && !realm.isClosed()) {
            realm.close();
        }
    }
}
