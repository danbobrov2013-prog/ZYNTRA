package app.zyntra.mobile;

import android.content.Context;
import android.util.AtomicFile;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** Stores ZYNTRA projects in app-private storage. No storage permission is required. */
final class ProjectStore {
    private final AtomicFile file;

    ProjectStore(Context context) {
        File directory = new File(context.getFilesDir(), "zyntra");
        if (!directory.exists() && !directory.mkdirs()) {
            throw new IllegalStateException("Cannot create the ZYNTRA data directory");
        }
        file = new AtomicFile(new File(directory, "projects.json"));
    }

    synchronized List<Project> list() throws IOException {
        List<Project> projects = readAll();
        Collections.sort(projects, new Comparator<Project>() {
            @Override public int compare(Project a, Project b) {
                return Long.compare(b.updatedAt, a.updatedAt);
            }
        });
        return projects;
    }

    synchronized Project create(String title, String description) throws IOException {
        List<Project> projects = readAll();
        Project project = new Project(
                UUID.randomUUID().toString(),
                title,
                description,
                "",
                System.currentTimeMillis()
        );
        projects.add(project);
        writeAll(projects);
        return project;
    }

    synchronized void save(Project project) throws IOException {
        List<Project> projects = readAll();
        boolean replaced = false;
        project.updatedAt = System.currentTimeMillis();

        for (int i = 0; i < projects.size(); i++) {
            if (projects.get(i).id.equals(project.id)) {
                projects.set(i, project);
                replaced = true;
                break;
            }
        }
        if (!replaced) projects.add(project);
        writeAll(projects);
    }

    synchronized void delete(String id) throws IOException {
        List<Project> projects = readAll();
        for (int i = projects.size() - 1; i >= 0; i--) {
            if (projects.get(i).id.equals(id)) projects.remove(i);
        }
        writeAll(projects);
    }

    private List<Project> readAll() throws IOException {
        List<Project> projects = new ArrayList<>();
        if (!file.getBaseFile().exists()) return projects;

        try (FileInputStream input = file.openRead();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }

            JSONArray array = new JSONArray(output.toString("UTF-8"));
            for (int i = 0; i < array.length(); i++) {
                JSONObject object = array.optJSONObject(i);
                if (object == null) continue;
                projects.add(new Project(
                        object.optString("id", ""),
                        object.optString("title", "Untitled project"),
                        object.optString("description", ""),
                        object.optString("notes", ""),
                        object.optLong("updatedAt", 0L)
                ));
            }
        } catch (JSONException error) {
            throw new IOException("Project database is corrupted", error);
        }
        return projects;
    }

    private void writeAll(List<Project> projects) throws IOException {
        JSONArray array = new JSONArray();
        for (Project project : projects) {
            JSONObject object = new JSONObject();
            try {
                object.put("id", project.id);
                object.put("title", project.title);
                object.put("description", project.description);
                object.put("notes", project.notes);
                object.put("updatedAt", project.updatedAt);
            } catch (JSONException impossible) {
                throw new IOException("Could not encode project", impossible);
            }
            array.put(object);
        }

        FileOutputStream output = null;
        try {
            output = file.startWrite();
            output.write(array.toString().getBytes(StandardCharsets.UTF_8));
            file.finishWrite(output);
        } catch (IOException error) {
            if (output != null) file.failWrite(output);
            throw error;
        }
    }

    static final class Project {
        final String id;
        String title;
        String description;
        String notes;
        long updatedAt;

        Project(String id, String title, String description, String notes, long updatedAt) {
            this.id = id;
            this.title = title;
            this.description = description;
            this.notes = notes;
            this.updatedAt = updatedAt;
        }
    }
}
