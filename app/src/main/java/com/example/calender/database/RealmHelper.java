package com.example.calender.database;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.calender.model.Event;

import io.realm.Realm;
import io.realm.RealmResults;
import io.realm.Sort;

public class RealmHelper {
    private static final String TAG = "RealmHelper";
    private static RealmHelper instance;
    private final Realm realm;

    private RealmHelper() {
        try {
            realm = Realm.getDefaultInstance();
        } catch (Exception e) {
            Log.e(TAG, "Error initializing Realm", e);
            throw new RuntimeException("Failed to initialize Realm", e);
        }
    }

    public static synchronized RealmHelper getInstance() {
        if (instance == null) {
            instance = new RealmHelper();
        }
        return instance;
    }

    public interface TransactionCallback<T> {
        void onSuccess(T result);
        void onError(Throwable error);
    }

    public void saveEvent(@NonNull Event event, @Nullable TransactionCallback<Event> callback) {
        try {
            realm.executeTransactionAsync(
                realm -> realm.copyToRealm(event),
                () -> {
                    if (callback != null) {
                        callback.onSuccess(event);
                    }
                },
                error -> {
                    Log.e(TAG, "Error saving event", error);
                    if (callback != null) {
                        callback.onError(error);
                    }
                }
            );
        } catch (Exception e) {
            Log.e(TAG, "Error executing save transaction", e);
            if (callback != null) {
                callback.onError(e);
            }
        }
    }

    public void updateEvent(@NonNull String eventId, @NonNull String title, @NonNull String description, long eventDateTime, @Nullable TransactionCallback<Event> callback) {
        try {
            realm.executeTransactionAsync(
                realm -> {
                    Event eventToUpdate = realm.where(Event.class).equalTo("id", eventId).findFirst();
                    if (eventToUpdate != null) {
                        eventToUpdate.setTitle(title);
                        eventToUpdate.setDescription(description);
                        eventToUpdate.setEventDateTime(eventDateTime);
                        realm.copyToRealmOrUpdate(eventToUpdate);
                    }
                },
                () -> {
                    if (callback != null) {
                        Event updatedEvent = realm.where(Event.class).equalTo("id", eventId).findFirst();
                        callback.onSuccess(updatedEvent);
                    }
                },
                error -> {
                    Log.e(TAG, "Error updating event", error);
                    if (callback != null) {
                        callback.onError(error);
                    }
                }
            );
        } catch (Exception e) {
            Log.e(TAG, "Error executing update transaction", e);
            if (callback != null) {
                callback.onError(e);
            }
        }
    }

    @Nullable
    public RealmResults<Event> getEventsForDate(long startOfDay, long endOfDay) {
        try {
            return realm.where(Event.class)
                    .greaterThanOrEqualTo("eventDateTime", startOfDay)
                    .lessThanOrEqualTo("eventDateTime", endOfDay)
                    .sort("eventDateTime", Sort.ASCENDING)
                    .findAll();
        } catch (Exception e) {
            Log.e(TAG, "Error fetching events", e);
            return null;
        }
    }

    public RealmResults<Event> getAllEvents() {
        return realm.where(Event.class).findAll();
    }

    public void deleteEvent(@NonNull String eventId, @Nullable TransactionCallback<Boolean> callback) {
        try {
            realm.executeTransactionAsync(
                realm -> {
                    Event event = realm.where(Event.class).equalTo("id", eventId).findFirst();
                    if (event != null) {
                        event.deleteFromRealm();
                    }
                },
                () -> {
                    if (callback != null) {
                        callback.onSuccess(true);
                    }
                },
                error -> {
                    Log.e(TAG, "Error deleting event", error);
                    if (callback != null) {
                        callback.onError(error);
                    }
                }
            );
        } catch (Exception e) {
            Log.e(TAG, "Error executing delete transaction", e);
            if (callback != null) {
                callback.onError(e);
            }
        }
    }

    @Nullable
    public Event getEventById(@NonNull String eventId) {
        try {
            return realm.where(Event.class).equalTo("id", eventId).findFirst();
        } catch (Exception e) {
            Log.e(TAG, "Error getting event by ID: " + eventId, e);
            return null;
        }
    }

    public void close() {
        try {
            if (realm != null && !realm.isClosed()) {
                realm.close();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error closing Realm", e);
        } finally {
            instance = null;
        }
    }
}
