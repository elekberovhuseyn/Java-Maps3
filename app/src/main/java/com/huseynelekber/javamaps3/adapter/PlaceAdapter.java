package com.huseynelekber.javamaps3.adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.huseynelekber.javamaps3.databinding.RecyclerRowBinding;
import com.huseynelekber.javamaps3.model.Place;
import com.huseynelekber.javamaps3.view.MapsActivity;

import java.util.List;



public class PlaceAdapter extends RecyclerView.Adapter<PlaceAdapter.placeHolder> {

    List<Place> placeList;

    public PlaceAdapter(List<Place> placeList) {
        this.placeList = placeList;
    }

    @NonNull
    @Override
    public placeHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        RecyclerRowBinding recyclerRowBinding = RecyclerRowBinding.inflate(LayoutInflater.from(parent.getContext()), parent , false);
        return new placeHolder(recyclerRowBinding);
    }

    @Override
    public void onBindViewHolder(@NonNull placeHolder holder, int position) {
        holder.binding.recyclerViewTextView.setText(placeList.get(position).name);
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(holder.itemView.getContext(), MapsActivity.class);
                intent.putExtra("information" , "old");
                intent.putExtra("place", placeList.get(position));
                holder.itemView.getContext().startActivity(intent);
            }
        });

    }

    @Override
    public int getItemCount() {
        return placeList.size();
    }

    public class placeHolder extends  RecyclerView.ViewHolder{
            RecyclerRowBinding binding;
        public placeHolder(RecyclerRowBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
