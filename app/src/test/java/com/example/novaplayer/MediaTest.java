
package com.example.novaplayer;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests unitaires de la classe Media.
 *
 * Vérifie les informations d'un média
 * et son type audio ou vidéo.
 */
public class MediaTest {

    /**
     * Vérifie que le titre est correctement conservé.
     */
    @Test
    public void testerTitre() {
        Media media = new Media(
                "Film.mp4", "Vidéo locale", null, true
        );

        assertEquals("Film.mp4", media.getTitre());
    }

    /**
     * Vérifie que les détails sont correctement conservés.
     */
    @Test
    public void testerDetail() {
        Media media = new Media(
                "Musique.mp3", "Artiste inconnu", null, false
        );

        assertEquals("Artiste inconnu", media.getDetail());
    }

    /**
     * Vérifie qu'un média vidéo est reconnu.
     */
    @Test
    public void testerVideo() {
        Media media = new Media(
                "Film.mp4", "Vidéo locale", null, true
        );

        assertTrue(media.isVideo());
    }

    /**
     * Vérifie qu'un média audio n'est pas une vidéo.
     */
    @Test
    public void testerAudio() {
        Media media = new Media(
                "Musique.mp3", "Audio local", null, false
        );

        assertFalse(media.isVideo());
    }
}
