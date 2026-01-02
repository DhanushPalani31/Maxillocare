package com.maxillocare.adapters;

import static com.maxillocare.R.*;

//import android.os.Message;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.maxillocare.models.Message;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.maxillocare.R;

import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    private List<Message> messageList;
    private int currentUserId;

    public MessageAdapter(List<Message> messageList, int currentUserId) {
        this.messageList = messageList;
        this.currentUserId = currentUserId;
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);
        return new MessageViewHolder(view);
    }



    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        Message message = messageList.get(position);
        holder.bind(message, currentUserId);
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    static class MessageViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessage, tvTimestamp, tvSenderLabel;

        MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMessage = itemView.findViewById(R.id.tv_message);
            tvTimestamp = itemView.findViewById(R.id.tv_timestamp);
            tvSenderLabel = itemView.findViewById(R.id.tv_sender_label);
        }

        void bind(Message message, int currentUserId) {
            tvMessage.setText(message.getMessage());
            tvTimestamp.setText(message.getSentAt());

            if (message.getSenderId() == currentUserId) {
                tvSenderLabel.setText("You");
                tvSenderLabel.setTextColor(itemView.getContext().getColor(R.color.colorPrimary));
            } else {
                tvSenderLabel.setText("Them");
                tvSenderLabel.setTextColor(itemView.getContext().getColor(R.color.colorAccent));
            }
        }
    }
}
