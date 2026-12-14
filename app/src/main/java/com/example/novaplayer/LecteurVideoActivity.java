package com.example.novaplayer;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import android.widget.VideoView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Button;
import android.widget.MediaController;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import android.os.Handler;
import android.os.Looper;

/**
 * Activité responsable de l'interface du lecteur vidéo.
 *
 * Cette classe prépare les composants graphiques
 * du lecteur sans lancer la lecture.
 */
public class LecteurVideoActivity extends AppCompatActivity {

    // Composants de l'interface
    private VideoView vueVideo;
    private SeekBar seekbar;
    private TextView titreVideo;
    private TextView tempsActuel;
    private TextView tempsTotal;
    private TextView nomVideo;
    private Button boutonLecture;
    private Button boutonArret;
    private Button boutonAvancer;
    private Button boutonReculer;
    private SwitchCompat optionRepetition;
    private SwitchCompat optionEcranAllumer;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.lecteur_video);

        initialiserVues();

        String titre = getIntent().getStringExtra("titreMedia");

        if (titre != null) {
            nomVideo.setText(titre);
        }
        initialiserLecture();
        preparerVideo();

        initialiserRepetition();
        initialiserEcranAllume();

        handler.post(miseAJourProgression);

    }

    private void initialiserVues() {

        vueVideo = findViewById(R.id.vue_video);
        seekbar = findViewById(R.id.seekbar);

        titreVideo = findViewById(R.id.titre_video);
        tempsActuel = findViewById(R.id.temps_actuel);
        tempsTotal = findViewById(R.id.temps_total);
        nomVideo = findViewById(R.id.nom_video);

        boutonLecture = findViewById(R.id.bouton_lecture);
        boutonArret = findViewById(R.id.bouton_arret);
        boutonAvancer = findViewById(R.id.bouton_avancer);
        boutonReculer = findViewById(R.id.bouton_reculer);

        optionRepetition = findViewById(R.id.option_repetition);
        optionEcranAllumer = findViewById(R.id.option_ecran_allumer);
    }


    /**
     * Prépare la vidéo sélectionnée pour la lecture.
     */
    private void preparerVideo() {

        // Récupère l'adresse envoyée par MainActivity
        String adresse = getIntent().getStringExtra("uriName");

        // Vérifie qu'une adresse a été transmise
        if (adresse == null || adresse.isEmpty()) {
            Toast.makeText(this,
                    "Aucune vidéo sélectionnée",
                    Toast.LENGTH_SHORT).show();
            boutonLecture.setEnabled(false);
            return;
        }

        // Transforme le texte en objet Uri
        Uri uriVideo = Uri.parse(adresse);

        // Charge la vidéo dans VideoView
        vueVideo.setVideoURI(uriVideo);

        // Gère les erreurs de lecture
        vueVideo.setOnErrorListener((lecteur, quoi, extra) -> {
            Toast.makeText(this,
                    "Impossible de lire cette vidéo",
                    Toast.LENGTH_SHORT).show();
            return true;
        });
    }


    /**
     * Configure le bouton permettant de lancer la vidéo.
     */
    private void initialiserLecture() {

        boutonLecture.setEnabled(false);

        vueVideo.setOnPreparedListener(lecteur -> {
            boutonLecture.setEnabled(true);

            int duree = vueVideo.getDuration();
            seekbar.setMax(duree);

            tempsTotal.setText(formaterTemps(duree));
        });

        boutonLecture.setOnClickListener(v -> {

            if (vueVideo.isPlaying()) {

                // La vidéo joue : on la met en pause.
                vueVideo.pause();
                boutonLecture.setText("Play");

            } else {

                // La vidéo ne joue pas : on la démarre.
                vueVideo.start();
                boutonLecture.setText("Pause");
            }
        });

        boutonArret.setOnClickListener( v -> {
            vueVideo.pause();
            vueVideo.seekTo(0);
            boutonLecture.setText("Play");
        });

        boutonAvancer.setOnClickListener( v -> {
            int position = vueVideo.getCurrentPosition();

            int nouvellePosition = position + 10000;

            if ( (nouvellePosition) < vueVideo.getDuration()){
                vueVideo.seekTo(nouvellePosition);
            }else{
                vueVideo.seekTo(vueVideo.getDuration());

                boutonLecture.setText("Play");
            }
        });

        boutonReculer.setOnClickListener(v -> {
            int position = vueVideo.getCurrentPosition();

            int nouvellePosition = position - 10000;

            if(nouvellePosition < 0){
                vueVideo.seekTo(0);
            }else {
                vueVideo.seekTo(nouvellePosition);
            }
        });
    }

    private String formaterTemps(int millisegondes){
        int secondes = millisegondes / 1000;
        int minutes = secondes / 60;
        int secondesTrestantes = secondes % 60;

        return String.format(
                java.util.Locale.getDefault(),
                "%02d:%02d",
                minutes,
                secondesTrestantes
        );
    }

    private final Runnable miseAJourProgression = new Runnable() {

        @Override
        public void run() {

            // Récupérer la position actuelle
            int position = vueVideo.getCurrentPosition();

            // Mettre à jour la barre
            seekbar.setProgress(position);

            // Mettre à jour le temps affiché
            tempsActuel.setText(formaterTemps(position));

            // Reprogrammer cette tâche dans 500 ms
            handler.postDelayed(this, 500);
        }
    };

    @Override
    protected void onDestroy() {

        handler.removeCallbacks(miseAJourProgression);

        super.onDestroy();
    }

    private void initialiserRepetition() {

        vueVideo.setOnCompletionListener(lecteur -> {

            if (optionRepetition.isChecked()) {

                // 1. Replacer la vidéo au début
                vueVideo.seekTo(0);
                // 2. Relancer la lecture
                vueVideo.start();
                // 3. Mettre le texte du bouton
                boutonLecture.setText("Pause");
            } else {

                // 1. Mettre le texte du bouton à "Play"
                boutonLecture.setText("Play");
            }
        });
    }


    private void initialiserEcranAllume() {

        // Appliquer l'état initial de l'interrupteur
        vueVideo.setKeepScreenOn(optionEcranAllumer.isChecked());

        optionEcranAllumer.setOnCheckedChangeListener(
                (bouton, estActive) -> {
                    vueVideo.setKeepScreenOn(estActive);

                }
        );
    }


}
