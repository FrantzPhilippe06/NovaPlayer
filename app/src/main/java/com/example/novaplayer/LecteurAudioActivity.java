
package com.example.novaplayer;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.media.MediaPlayer;
import android.net.Uri;
import android.widget.Toast;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

public class LecteurAudioActivity extends AppCompatActivity {

    private ImageView imageAudio;
    private TextView titreAudio;
    private TextView artisteAudio;
    private TextView tempsActuel;
    private TextView tempsTotal;
    private SeekBar seekbar;
    private Button boutonLecture;
    private Button boutonPause;
    private Button boutonArret;
    private Button boutonAvancer;
    private Button boutonReculer;
    private SwitchCompat optionRepetition;
    private SwitchCompat optionEcranAllume;
    private MediaPlayer lecteurAudio;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.lecteur_audio);

        initialiserVues();

        String titre = getIntent().getStringExtra("titreMedia");

        if (titre != null) {
            titreAudio.setText(titre);
        }

        preparerAudio();

        if (lecteurAudio != null) {

            int duree = lecteurAudio.getDuration();

            seekbar.setMax(Math.max(0, duree));
            tempsTotal.setText(formaterTemps(duree));
            tempsActuel.setText(formaterTemps(0));

            initialiserLecture();
            initialiserRepetition();


            // Appliquer le choix initial
            getWindow().getDecorView()
                    .setKeepScreenOn(optionEcranAllume.isChecked());

            // Réagir aux changements
            optionEcranAllume.setOnCheckedChangeListener(
                    (bouton, estActive) -> {

                        getWindow().getDecorView()
                                .setKeepScreenOn(estActive);
                    }
            );

            handler.post(miseAJourProgression);

        } else {
            boutonLecture.setEnabled(false);
        }
    }

    private void initialiserVues() {

        imageAudio = findViewById(R.id.image_audio);

        titreAudio = findViewById(R.id.titre_audio);
        artisteAudio = findViewById(R.id.artiste_audio);

        tempsActuel = findViewById(R.id.temps_actuel_audio);
        tempsTotal = findViewById(R.id.temps_total_audio);

        seekbar = findViewById(R.id.seekbar_audio);

        boutonLecture = findViewById(R.id.bouton_lecture_audio);
        boutonArret = findViewById(R.id.bouton_arret_audio);
        boutonAvancer = findViewById(R.id.bouton_avancer_audio);
        boutonReculer = findViewById(R.id.bouton_reculer_audio);

        optionRepetition = findViewById(R.id.option_repetition_audio);
        optionEcranAllume = findViewById(R.id.option_ecran_allume_audio);
    }

    /**
     * Prépare le fichier audio sélectionné.
     */
    private void preparerAudio() {

        // Récupération de l'adresse du fichier
        String adresse = getIntent().getStringExtra("uriName");

        if (adresse == null || adresse.isEmpty()) {
            Toast.makeText(this,
                    "Aucun fichier audio sélectionné",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Conversion de l'adresse en Uri
        Uri uriAudio = Uri.parse(adresse);

        // Création du lecteur
        lecteurAudio = MediaPlayer.create(this, uriAudio);

        if (lecteurAudio == null) {
            Toast.makeText(this,
                    "Impossible de charger le fichier audio",
                    Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Gère la lecture et la pause du fichier audio.
     */
    private void initialiserLecture() {

        boutonLecture.setOnClickListener(v -> {

            // Vérifier que MediaPlayer existe
            if (lecteurAudio == null) {
                return;
            }

            if (lecteurAudio.isPlaying()) {

                lecteurAudio.pause();
                boutonLecture.setText("Play");
            } else {

                lecteurAudio.start();
                boutonLecture.setText("Pause");
            }
        });


        boutonArret.setOnClickListener(v -> {
            if (lecteurAudio == null) {
                return;
            }

            if (lecteurAudio.isPlaying()) {
                lecteurAudio.pause();
            }

            lecteurAudio.seekTo(0);
            boutonLecture.setText("Play");
        });


        boutonAvancer.setOnClickListener(v -> {

            if (lecteurAudio == null) {
                return;
            }

            int position = lecteurAudio.getCurrentPosition();
            int duree = lecteurAudio.getDuration();
            int positionVoulu = position + 10000;
            int nouvellePosition = Math.min(positionVoulu, duree);

            lecteurAudio.seekTo(nouvellePosition);

        });


        boutonReculer.setOnClickListener(v -> {
            if (lecteurAudio == null) {
                return;
            }

            int position = lecteurAudio.getCurrentPosition();

            int nouvellePosition = Math.max(0, position - 10000);

            lecteurAudio.seekTo(nouvellePosition);
        });


    }

    @Override
    protected void onDestroy() {

        handler.removeCallbacks(miseAJourProgression);
        if (lecteurAudio != null) {
            lecteurAudio.release();
            lecteurAudio = null;
        }

        super.onDestroy();
    }


    private String formaterTemps(int millisecondes) {
        int secondes = millisecondes / 1000;
        int minutes = secondes / 60;
        int heures = minutes / 60;
        int minutesRestants = minutes % 60;
        int secondesRestantes = secondes % 60;

        if (heures > 0) {
            return String.format(
                    java.util.Locale.getDefault(),
                    "%02d:%02d:%02d",
                    heures,
                    minutesRestants,
                    secondesRestantes
            );
        } else {


            return String.format(
                    java.util.Locale.getDefault(),
                    "%02d:%02d",
                    minutes,
                    secondesRestantes
            );
        }
    }


    private final Runnable miseAJourProgression = new Runnable() {

        @Override
        public void run() {

            if (lecteurAudio != null) {
                int position = lecteurAudio.getCurrentPosition();
                seekbar.setProgress(position);

                tempsActuel.setText(formaterTemps(position));

                handler.postDelayed(this, 500);
            }
        }
    };


    /**
     * Configure la répétition du fichier audio.
     */
    private void initialiserRepetition() {

        if (lecteurAudio == null) {
            return;
        }

        // Appliquer l'état initial du Switch
        lecteurAudio.setLooping(optionRepetition.isChecked());

        // Réagir aux changements du Switch
        optionRepetition.setOnCheckedChangeListener(
                (bouton, estActive) -> {

                    if(optionRepetition.isChecked()){
                        lecteurAudio.setLooping(true);
                    }else {
                        lecteurAudio.setLooping(false);
                    }
                }
        );


        lecteurAudio.setOnCompletionListener(lecteur -> {

            // À la fin de la lecture, remettre le bouton à Play.
            boutonLecture.setText("Play");

        });

    }


}
