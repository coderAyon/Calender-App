package com.example.calender;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.CalendarView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.calender.adapter.EventAdapter;
import com.example.calender.database.RealmHelper;
import com.example.calender.model.Event;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.threeten.bp.LocalDate;
import org.threeten.bp.ZoneId;
import org.threeten.bp.format.DateTimeFormatter;

import java.util.Calendar;
import java.util.Locale;

import io.realm.RealmResults;

public class MainActivity extends AppCompatActivity implements EventAdapter.OnEventDeleteListener, EventAdapter.OnEventClickListener {

    private CalendarView calendarView;
    private TextView monthYearText;
    private RecyclerView eventsRecyclerView;
    private EventAdapter eventAdapter;
    private RealmHelper realmHelper;
    private long selectedDate;

    private final ActivityResultLauncher<Intent> addEventLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    new Handler(Looper.getMainLooper()).post(() -> {
                        loadEventsForDate(selectedDate);
                    });
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_main);

        initViews();
        realmHelper = RealmHelper.getInstance();

        setUpRecyclerView();
        setUpCalendar();
        setUpFab();
    }

    private void initViews() {
        calendarView = findViewById(R.id.calendar_view);
        monthYearText = findViewById(R.id.month_year_text);
        eventsRecyclerView = findViewById(R.id.events_recycler_view);
    }

    private void setUpRecyclerView() {
        eventAdapter = new EventAdapter(null);
        eventAdapter.setOnEventDeleteListener(this);
        eventAdapter.setOnEventClickListener(this);
        eventsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        eventsRecyclerView.setAdapter(eventAdapter);
    }

    private void setUpCalendar() {
        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            Calendar calendar = Calendar.getInstance();
            calendar.set(year, month, dayOfMonth);
            selectedDate = calendar.getTimeInMillis();
            loadEventsForDate(selectedDate);
            updateMonthYearText(selectedDate);
        });

        selectedDate = calendarView.getDate();
        loadEventsForDate(selectedDate);
        updateMonthYearText(selectedDate);
    }

    private void setUpFab() {
        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEventActivity.class);
            intent.putExtra("selected_date", selectedDate);
            addEventLauncher.launch(intent);
        });
    }

    private void loadEventsForDate(long date) {
        try {
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(date);
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            long startOfDay = calendar.getTimeInMillis();

            calendar.add(Calendar.DAY_OF_MONTH, 1);
            long endOfDay = calendar.getTimeInMillis();

            RealmResults<Event> events = realmHelper.getEventsForDate(startOfDay, endOfDay);

            eventAdapter.updateData(events);
            updateEmptyState(events);

        } catch (Exception e) {
            Log.e("MainActivity", "Error loading events for date", e);
            updateEmptyState(null);
        }
    }

    private void updateMonthYearText(long date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(date);
        LocalDate localDate = LocalDate.of(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.getDefault());
        monthYearText.setText(localDate.format(formatter));
    }

    private void updateEmptyState(RealmResults<Event> events) {
        View empty_state = findViewById(R.id.empty_state);
        if (empty_state != null) {
            if (events == null || events.isEmpty()) {
                eventsRecyclerView.setVisibility(View.GONE);
                empty_state.setVisibility(View.VISIBLE);
            } else {
                eventsRecyclerView.setVisibility(View.VISIBLE);
                empty_state.setVisibility(View.GONE);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEventsForDate(selectedDate);
    }

    @Override
    public void onEventDelete(Event event) {
        if (event != null && event.getId() != null) {
            realmHelper.deleteEvent(event.getId(), new RealmHelper.TransactionCallback<Boolean>() {
                @Override
                public void onSuccess(Boolean result) {
                    new Handler(Looper.getMainLooper()).post(() -> {
                        Toast.makeText(MainActivity.this, "Event deleted", Toast.LENGTH_SHORT).show();
                        loadEventsForDate(selectedDate);
                    });
                }

                @Override
                public void onError(Throwable error) {
                    new Handler(Looper.getMainLooper()).post(() -> {
                        Toast.makeText(MainActivity.this, "Failed to delete event", Toast.LENGTH_SHORT).show();
                        Log.e("MainActivity", "Error deleting event", error);
                    });
                }
            });
        }
    }

    @Override
    public void onEventClick(Event event) {
        Intent intent = new Intent(this, AddEventActivity.class);
        intent.putExtra("event_id", event.getId());
        addEventLauncher.launch(intent);
    }
}
