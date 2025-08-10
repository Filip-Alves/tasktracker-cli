package org.example.util;

import java.io.File;
import java.io.IOException;

public class CreateFile {

    public static String createFile() throws IOException {
        File file = new File("data/tasks.json");
        if (!file.exists()) {
            boolean created = file.createNewFile();
            if (created) {
                System.out.println("Fichier crée avec succès !");
            } else {
                System.out.println("Echec de la création du fichier.");
            }
        } else {
            System.out.println("Le fichier existe déjà.");
        }

        return file.getAbsolutePath();
    }

    public static void createFolder() {
        File dossier = new File("data");
        if (!dossier.exists()) {
            boolean created = dossier.mkdirs();
            if (created) {
                System.out.println("Dossier créé avec succès !");
            } else {
                System.out.println("Echec de la création du dossier.");
            }
        } else {
            System.out.println("Le dossier existe déjà.");
        }
    }
}
