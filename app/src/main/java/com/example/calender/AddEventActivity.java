package com.example.calender;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.calender.database.RealmHelper;
import com.example.calender.model.Event;
import com.google.android.material.button.MaterialButton;

import java.util.Calendar;
import java.util.UUID;

public class AddEventActivity extends AppCompatActivity {
    private EditText eventTitleEditText;
    private EditText eventDescriptionEditText;
    private MaterialButton saveButton;
    private MaterialButton backButton;
    private MaterialButton deleteButton;
    private TextView activityTitleText;
    private Calendar selectedDateTime = Calendar.getInstance();
    private RealmHelper realmHelper;
    private Event existingEvent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_add_event);

        initViews();
        realmHelper = RealmHelper.getInstance();

        String eventId = getIntent().getStringExtra("event_id");
        if (eventId != null) {
            activityTitleText.setText("Edit Event");
            deleteButton.setVisibility(View.VISIBLE);
            existingEvent = realmHelper.getEventById(eventId);
            if (existingEvent != null) {
                eventTitleEditText.setText(existingEvent.getTitle());
                eventDescriptionEditText.setText(existingEvent.getDescription());
                selectedDateTime.setTimeInMillis(existingEvent.getEventDateTime());
            }
        } else {
            activityTitleText.setText("Add Event");
            deleteButton.setVisibility(View.GONE);
            long selectedDateMillis = getIntent().getLongExtra("selected_date", -1);
            if (selectedDateMillis != -1) {
                selectedDateTime.setTimeInMillis(selectedDateMillis);
            }
        }

        saveButton.setOnClickListener(v -> saveEvent());
        backButton.setOnClickListener(v -> finish());
        deleteButton.setOnClickListener(v -> deleteEvent());
    }

    private void initViews() {
        eventTitleEditText = findViewById(R.id.event_title_edit_text);
        eventDescriptionEditText = findViewById(R.id.event_description_edit_text);
        saveButton = findViewById(R.id.save_button);
        backButton = findViewById(R.id.back_button);
        deleteButton = findViewById(R.id.delete_button);
        activityTitleText = findViewById(R.id.activity_title_text);
    }

    private void saveEvent() {
        String title = eventTitleEditText.getText().toString().trim();
        if (title.isEmpty()) {
            eventTitleEditText.setError("Title is required");
            return;
        }
        String description = eventDescriptionEditText.getText().toString().trim();

        if (existingEvent != null) {
            realmHelper.updateEvent(existingEvent.getId(), title, description, selectedDateTime.getTimeInMillis(), new RealmHelper.TransactionCallback<Event>() {
                @Override
                public void onSuccess(Event updatedEvent) {
                    runOnUiThread(() -> {
                        Toast.makeText(AddEventActivity.this, "Event updated", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    });
                }

                @Override
                public void onError(Throwable error) {
                    runOnUiThread(() -> {
                        Toast.makeText(AddEventActivity.this, "Failed to update event", Toast.LENGTH_LONG).show();
                    });
                }
            });
        } else {
            Event newEvent = new Event();
            newEvent.setId(UUID.randomUUID().toString());
            newEvent.setTitle(title);
            newEvent.setDescription(description);
            newEvent.setEventDateTime(selectedDateTime.getTimeInMillis());

            realmHelper.saveEvent(newEvent, new RealmHelper.TransactionCallback<Event>() {
                @Override
                public void onSuccess(Event savedEvent) {
                    runOnUiThread(() -> {
                        Toast.makeText(AddEventActivity.this, "Event saved", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    });
                }

                @Override
                public void onError(Throwable error) {
                    runOnUiThread(() -> {
                        Toast.makeText(AddEventActivity.this, "Failed to save event", Toast.LENGTH_LONG).show();
                    });
                }
            });
        }
    }

    private void deleteEvent() {
        if (existingEvent != null) {
            realmHelper.deleteEvent(existingEvent.getId(), new RealmHelper.TransactionCallback<Boolean>() {
                @Override
                public void onSuccess(Boolean result) {
                    runOnUiThread(() -> {
                        Toast.makeText(AddEventActivity.this, "Event deleted", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    });
                }

                @Override
                public void onError(Throwable error) {
                    runOnUiThread(() -> {
                        Toast.makeText(AddEventActivity.this, "Failed to delete event", Toast.LENGTH_LONG).show();
                    });
                }
            });
        }
    }
}
