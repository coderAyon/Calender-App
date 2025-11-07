package com.example.calender;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.calender.model.Event;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import io.realm.RealmResults;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {
    private RealmResults<Event> events;

    private static final SimpleDateFormat DATE_TIME_FORMAT = new SimpleDateFormat("EEE, MMM d, yyyy h:mm a", Locale.getDefault());

    public EventAdapter(RealmResults<Event> events) {
        this.events = events;
        setHasStableIds(true);
    }

    public void updateData(RealmResults<Event> events) {
        this.events = events;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = events.get(position);
        if (event != null) {
            holder.bind(event);
        }
    }

    @Override
    public long getItemId(int position) {
        try {
            return events.get(position).getId().hashCode();
        } catch (IndexOutOfBoundsException e) {
            return super.getItemId(position);
        }
    }

    @Override
    public int getItemCount() {
        return events != null ? events.size() : 0;
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {
        private final TextView titleText;

        private final TextView descriptionText;

        EventViewHolder(View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.event_title);
            descriptionText = itemView.findViewById(R.id.event_description);
        }

        void bind(Event event) {
            titleText.setText(event.getTitle() != null ? event.getTitle() : "");
            

            
            if (event.getDescription() != null && !event.getDescription().isEmpty()) {
                descriptionText.setText(event.getDescription());
                descriptionText.setVisibility(View.VISIBLE);
            } else {
                descriptionText.setVisibility(View.GONE);
            }
        }
    }
}
