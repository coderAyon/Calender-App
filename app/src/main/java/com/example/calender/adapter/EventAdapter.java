package com.example.calender.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.example.calender.R;
import com.example.calender.model.Event;

import io.realm.OrderedRealmCollection;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {
    private OnEventClickListener listener;
    private OnEventDeleteListener deleteListener;
    private OrderedRealmCollection<Event> data;

    public interface OnEventClickListener {
        void onEventClick(Event event);
    }

    public interface OnEventDeleteListener {
        void onEventDelete(Event event);
    }

    public EventAdapter(@Nullable OrderedRealmCollection<Event> data) {
        this.data = data;
        setHasStableIds(true);
    }

    public void setOnEventClickListener(OnEventClickListener listener) {
        this.listener = listener;
    }

    public void setOnEventDeleteListener(OnEventDeleteListener listener) {
        this.deleteListener = listener;
    }

    public void updateData(@Nullable OrderedRealmCollection<Event> data) {
        this.data = data;
        notifyDataSetChanged();
    }

    @Override
    public long getItemId(int position) {
        if (data == null) {
            return RecyclerView.NO_ID;
        }
        return data.get(position).getId().hashCode();
    }

    @Override
    public int getItemCount() {
        return data == null ? 0 : data.size();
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
        if (data == null) {
            return;
        }
        Event event = data.get(position);
        if (event != null) {
            holder.bind(event);
        }
    }

    class EventViewHolder extends RecyclerView.ViewHolder {
        private final TextView titleText;
        private final TextView descriptionText;
        private final ImageView deleteButton;

        EventViewHolder(View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.event_title);
            descriptionText = itemView.findViewById(R.id.event_description);
            deleteButton = itemView.findViewById(R.id.delete_button);

            itemView.setOnClickListener(v -> {
                if (data == null) {
                    return;
                }
                int position = getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    Event event = data.get(position);
                    if (event != null) {
                        listener.onEventClick(event);
                    }
                }
            });

            deleteButton.setOnClickListener(v -> {
                if (data == null) {
                    return;
                }
                int position = getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION && deleteListener != null) {
                    Event eventToDelete = data.get(position);
                    if (eventToDelete != null) {
                        deleteListener.onEventDelete(eventToDelete);
                    }
                }
            });
        }

        void bind(Event event) {
            if (event == null) return;

            titleText.setText(event.getTitle());

            if (event.getDescription() != null && !event.getDescription().isEmpty()) {
                descriptionText.setVisibility(View.VISIBLE);
                descriptionText.setText(event.getDescription());
            } else {
                descriptionText.setVisibility(View.GONE);
            }
        }
    }
}
