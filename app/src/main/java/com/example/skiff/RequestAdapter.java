package com.example.skiff;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.ViewHolder> {

    private List<Request> requests;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Request request);
        void onStatusClick(Request request);
    }

    public RequestAdapter(List<Request> requests, OnItemClickListener listener) {
        this.requests = requests;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Request request = requests.get(position);
        holder.bind(request, listener);
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    public void updateData(List<Request> newRequests) {
        this.requests = newRequests;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private TextView tvClientName, tvDeviceModel, tvDate, tvStatus, tvRequestType;

        ViewHolder(View itemView) {
            super(itemView);
            tvClientName = itemView.findViewById(R.id.tvClientName);
            tvDeviceModel = itemView.findViewById(R.id.tvDeviceModel);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvRequestType = itemView.findViewById(R.id.tvRequestType);
        }

        void bind(final Request request, final OnItemClickListener listener) {
            tvClientName.setText(request.getClientName());
            tvDeviceModel.setText(request.getDeviceModel());
            tvDate.setText(request.getDate() + " " + request.getTime());
            tvStatus.setText(request.getStatus());
            tvRequestType.setText(request.getRequestType());

            if ("Выполнено".equals(request.getStatus())) {
                tvStatus.setBackgroundColor(0xFF4CAF50);
                tvStatus.setTextColor(0xFFFFFFFF);
            } else {
                tvStatus.setBackgroundColor(0xFFFF9800);
                tvStatus.setTextColor(0xFFFFFFFF);
            }

            if (listener != null) {
                itemView.setOnClickListener(v -> listener.onItemClick(request));
                tvStatus.setOnClickListener(v -> listener.onStatusClick(request));
            }
        }
    }
}