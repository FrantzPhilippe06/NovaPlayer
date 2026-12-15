package com.example.novaplayer;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

import android.graphics.Bitmap;
import android.os.Build;
import android.util.Size;
import android.widget.ImageView;
import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MediaAdapter
        extends RecyclerView.Adapter<MediaAdapter.MediaViewHolder> {

    private final List<Media> medias;

    public MediaAdapter(List<Media> medias) {
        this.medias = medias;
    }

    public interface OnMediaClickListener{
        void onMediaClick(Media media);
    }

    private OnMediaClickListener listener;

    public void setListener(OnMediaClickListener listener) {
        this.listener = listener;
    }
    private final ExecutorService executor =
            Executors.newFixedThreadPool(2);

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    @NonNull
    @Override
    public MediaViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View vue = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_media, parent, false);

        return new MediaViewHolder(vue);
    }

    @Override
    public void onBindViewHolder(
            @NonNull MediaViewHolder holder, int position) {

        Media media = medias.get(position);

        holder.titre.setText(media.getTitre());
        holder.details.setText(media.getDetail());


        // Identifie le média affiché sur cette ligne
        String adresse = media.getUri().toString();

        // Associe cet identifiant à l'ImageView
        holder.image.setTag(adresse);

        // Image provisoire
        holder.image.setImageResource(
                android.R.drawable.ic_menu_gallery
        );

        if (!media.isVideo()) {

            // Icône pour les fichiers audio
            holder.image.setImageResource(
                    android.R.drawable.ic_media_play
            );

        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

            // Récupère les ressources nécessaires
            Context contexte = holder.image.getContext();

            // Charge la miniature en arrière-plan
            executor.execute(() -> {

                try {
                    Bitmap miniature = contexte.getContentResolver()
                            .loadThumbnail(
                                    media.getUri(),
                                    new Size(160, 120),
                                    null
                            );

                    // Actualise l'interface principale
                    handler.post(() -> {

                        // Vérifie que la ligne affiche toujours le même média
                        if (adresse.equals(holder.image.getTag())) {
                            holder.image.setImageBitmap(miniature);
                        }

                    });

                } catch (Exception e) {
                    android.util.Log.w(
                            "NovaPlayer",
                            "Impossible de charger la miniature",
                            e
                    );
                }
            });
        }



        holder.itemView.setOnClickListener(v -> {

            if (listener != null) {
                listener.onMediaClick(media);
            }
        });

    }

    @Override
    public int getItemCount() {
        return medias.size();
    }

    public static class MediaViewHolder
            extends RecyclerView.ViewHolder {
        private final TextView titre;
        private final TextView details;
        private final ImageView image;

        public MediaViewHolder(@NonNull View itemView) {
            super(itemView);

            titre = itemView.findViewById(R.id.titre_media);
            details = itemView.findViewById(R.id.details_media);
            image = itemView.findViewById(R.id.image_media);
        }
    }
}
