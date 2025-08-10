package org.example.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.model.Task;
import org.example.util.CreateFile;

import java.io.File;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class TaskService {

    List<Task> tasks = new ArrayList<>();

    public void main(String[] args) throws Exception {
        String path = CreateFile.createFile();
        File tasksJSON = new File(path);

        ObjectMapper mapper = new ObjectMapper();


        int lastID = 0;
        if (tasksJSON.length() > 0) {
            System.out.println("tasksJSON n'est pas vide");
            System.out.println("taille: " + tasksJSON.length());
            tasks = mapper.readValue(new File(path), new TypeReference<List<Task>>() {});

            if (!tasks.isEmpty()) {
                lastID = tasks.get(tasks.size() - 1).getId();
            }
        }

        System.out.println(lastID);

        //Task t = new Task("faire un test", "en cours", new Date());

        //tasks.add(t);
    }
}
