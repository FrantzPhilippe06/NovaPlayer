
package com.example.novaplayer;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class HistoriqueMedias {

    private final SharedPreferences preferences;

    public HistoriqueMedias(Context contexte) {
        preferences = contexte.getSharedPreferences(
                "historique_novaplayer",
                Context.MODE_PRIVATE
        );
    }

    /**
     * Récupère les médias enregistrés.
     */
    public List<Media> obtenirRecents() {

        List<Media> recents = new ArrayList<>();

        String texte = preferences.getString("medias", "[]");

        try {
            JSONArray tableau = new JSONArray(texte);

            for (int i = 0; i < tableau.length() && i < 20; i++) {

                JSONObject objet = tableau.getJSONObject(i);

                Media media = new Media(
                        objet.getString("titre"),
                        objet.getString("details"),
                        Uri.parse(objet.getString("uri")),
                        objet.getBoolean("video")
                );

                recents.add(media);
            }

        } catch (Exception e) {
            Log.e("NovaPlayer",
                    "Erreur de lecture de l'historique", e);
        }

        return recents;
    }

    /**
     * Ajoute un média en première position.
     */
    public void ajouter(Media media) {

        List<Media> recents = obtenirRecents();

        // Éviter les doublons
        recents.removeIf(element ->
                element.getUri().equals(media.getUri())
        );

        // Le dernier média ouvert apparaît en premier
        recents.add(0, media);

        // Maximum 20 médias
        while (recents.size() > 20) {
            recents.remove(recents.size() - 1);
        }

        JSONArray tableau = new JSONArray();

        try {
            for (Media element : recents) {

                JSONObject objet = new JSONObject();

                objet.put("titre", element.getTitre());
                objet.put("details", element.getDetail());
                objet.put("uri", element.getUri().toString());
                objet.put("video", element.isVideo());

                tableau.put(objet);
            }

            preferences.edit()
                    .putString("medias", tableau.toString())
                    .apply();

        } catch (Exception e) {
            Log.e("NovaPlayer",
                    "Erreur d'enregistrement", e);
        }
    }
}
