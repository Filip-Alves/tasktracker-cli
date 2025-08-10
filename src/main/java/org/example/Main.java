package org.example;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.util.JSONPObject;
import org.example.model.Task;
import org.example.model.TaskFactory;
import org.example.util.CreateFile;

import java.io.File;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) throws Exception {

        /*
        Task Tracker est un projet permettant de suivre et de gérer vos tâches. Dans cette tâche, vous créerez une interface de ligne de commande (CLI) simple pour suivre vos tâches, vos réalisations et vos travaux en cours. Ce projet vous permettra de mettre en pratique vos compétences en programmation, notamment en travaillant avec le système de fichiers, en gérant les entrées utilisateur et en créant une application CLI simple.

        L'application doit s'exécuter en ligne de commande, accepter les actions et saisies de l'utilisateur comme arguments et stocker les tâches dans un fichier JSON. L'utilisateur doit pouvoir :

        Ajouter, mettre à jour et supprimer des tâches
        Marquer une tâche comme en cours ou terminée
        Lister toutes les tâches
        Énumérez toutes les tâches effectuées
        Énumérez toutes les tâches qui ne sont pas effectuées
        Lister toutes les tâches en cours
         */

        System.out.println("\n ----- Hello and welcome to Task Tracker! ----- ");

        CreateFile.createFolder();
        String path = CreateFile.createFile();
        File tasksJSON = new File(path);

        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);

        List<Task> tasks = new ArrayList<>();
        int lastID = 0;

        if (tasksJSON.length() > 0) {
            System.out.println("tasksJSON n'est pas vide");
            System.out.println("taille: " + tasksJSON.length());

            tasks = mapper.readValue(new File(path), new TypeReference<List<Task>>() {});

            if (!tasks.isEmpty()) {
                lastID = tasks.get(tasks.size() - 1).getId();
            }
        }

        System.out.println("Dernier ID trouvé : " + lastID);

        // Utilisation de la factory pour créer une nouvelle tâche
        TaskFactory taskFactory = new TaskFactory(lastID);

        Scanner sc = new Scanner(System.in);

        while(true) {

            System.out.println("Que voulez vous faire ?");
            System.out.println("1: Voir taches, 2: Ajouter tache, 3: Modifier tache, 4: Supprimer tache, 5: Quitter");
            String choice = sc.nextLine();
            if (choice.equals("1")) {

                // 3 propositions: voir tous, voir taches "en cours", voir taches terminés, voir taches en attente ?

                System.out.println("Quel type de tache vous voulez voir ?");
                System.out.println("1: All, 2: En attente, 3: En cours, 4: Terminés");
                String readTaskType = sc.nextLine();

                if (readTaskType.equals("1")) {
                    System.out.println("Voici la liste de toutes les taches");

                    if (!tasks.isEmpty()) {
                        for (Task task : tasks) {
                            Map<String, Object> map = mapper.convertValue(task, Map.class);
                            map.forEach((k,v) -> System.out.println(k + " : " + v));
                        }
                    } else {
                        System.out.println("Aucune taches enregistrés");
                    }
                } else if(readTaskType.equals("2")) {

                    System.out.println("Voici la liste des taches en attentes");

                    // filtre status: en attente


                    /*tasks.stream()
                            .filter(task -> task.getStatus().equals("En attente"))
                            .forEach(task -> {

                                Map<String, Object> map = mapper.convertValue(task, Map.class);
                                map.forEach((k, v) -> {
                                    System.out.println(k + " : " + v);
                                });
                            });*/

                    for (Task task : tasks) {
                        if (task.getStatus().equals("En attente")) {
                            Map<String, Object> map = mapper.convertValue(task, Map.class);
                            if(map.isEmpty()) {
                                System.out.println("Aucune tache en attente trouvés");
                            } else {
                                map.forEach((k,v) -> {
                                    System.out.println(k + " : " + v);
                                });
                            }
                        }
                    }

                } else if(readTaskType.equals("3")) {
                    tasks.stream()
                            .filter(task -> task.getStatus().equals("En cours"))
                            .forEach(task -> {
                                Map<String, Object> map = mapper.convertValue(task, Map.class);
                                map.forEach((k,v) -> System.out.println(k + " : " + v));
                            });
                } else if(readTaskType.equals("4")) {
                    tasks.stream()
                            .filter(task -> task.getStatus().equals("Terminés"))
                            .forEach(task -> {
                                Map<String, Object> map = mapper.convertValue(task, Map.class);
                                map.forEach((k,v) -> System.out.println(k + " : " + v));
                            });
                } else {
                    System.out.println("Erreur de saisie");
                }

            } else if (choice.equals("2")) {

                System.out.println("Ajouter tache");
                String task = sc.nextLine();

                String status = "";

                // repétitions status.equals -> crée fonction isValidStatus
                while (status.isEmpty() || !(status.equals("1") || status.equals("2") || status.equals("3"))) {
                    System.out.print("Entrez le status (1: en attente, 2: en cours, 3: terminés) ");
                    status = sc.nextLine();
                    status = status.trim();
                    System.out.println("status: " + status);
                }

                switch (status) {
                    case "1": status = "En attente"; break;
                    case "2": status = "En cours"; break;
                    case "3": status = "Terminés"; break;
                }

                System.out.println("Bonjour voici la tache en cours: " + task + ", avec un status: " + status);

                LocalDateTime now = LocalDateTime.now();

                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                String formattedDate = now.format(formatter);
                Task t = taskFactory.createTask(task, status, formattedDate);
                tasks.add(t);

                // Sauvegarde dans le fichier JSON
                mapper.writeValue(new File(path), tasks);

            } else if (choice.equals("3")) {
                System.out.println("Modifier tache");
                System.out.println("Quel tache vous voulez modifier ? (mentionner son id)");
                Integer updateTaskId = sc.nextInt();
                sc.nextLine();
                Task taskSelected = tasks.stream()
                        .filter(t -> t.getId() == updateTaskId)
                        .findFirst()
                        .orElse(null);

                if (taskSelected == null) {
                    System.out.println("La tache avec l'id: " + updateTaskId + " n'existe pas");
                    continue;
                }

                Map<String, Object> map = mapper.convertValue(taskSelected, Map.class);
                System.out.println("Voici la tache choisi");
                map.forEach((k,v) -> System.out.println(k + " : " + v));

                System.out.println("Nouvelle description");
                String description = sc.nextLine();
                System.out.println("Nouveau statuts");
                String status = sc.nextLine();

                Task updated = new Task(
                        taskSelected.getId(),
                        description,
                        status,
                        taskSelected.getCreatedAt()
                );
                tasks.set(taskSelected.getId(), updated);

                mapper.writeValue(new File(path), tasks);


            } else if (choice.equals("4")) {
                System.out.println("Supprimer tache");
                System.out.println("Quel tache vous voulez supprimer ? (mentionner son id)");
                Integer deleteTaskId = sc.nextInt();
                sc.nextLine();
                Task taskSelected = tasks.stream()
                        .filter(t -> t.getId() == deleteTaskId)
                        .findFirst()
                        .orElse(null);

                if (taskSelected == null) {
                    System.out.println("La tache avec l'id: " + deleteTaskId + " n'existe pas");
                    continue;
                }

                Map<String, Object> map = mapper.convertValue(taskSelected, Map.class);
                System.out.println("Voici la tache choisi");
                map.forEach((k,v) -> System.out.println(k + " : " + v));

                tasks.remove(taskSelected);

                mapper.writeValue(new File(path), tasks);
            } else if (choice.equals("5")) {
                System.out.println("vous quitter le programme");
                break;
            } else {
                System.out.println("erreur, mauvaise entrée");
            }
        }
        sc.close();
    }

}