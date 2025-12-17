package com.todoapp2;

import com.todoapp2.ui.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.nio.file.Files;
import java.nio.file.Path;

public class MainApp extends Application {

    private ConfigurableApplicationContext applicationContext;

    @Override
    public void init() throws Exception {
        ensureDataDirExists();

        this.applicationContext = new SpringApplicationBuilder(TodoApp2Spring.class)
                .headless(false)
                .run(getParameters().getRaw().toArray(String[]::new));
    }

    @Override
    public void start(Stage primaryStage) {
        MainView mainView = applicationContext.getBean(MainView.class);

        Scene scene = new Scene(mainView.createRoot(), 980, 640);
        primaryStage.setTitle("TodoApp2");
        primaryStage.setScene(scene);
        primaryStage.show();

        mainView.onShown();
    }

    @Override
    public void stop() {
        if (applicationContext != null) {
            applicationContext.close();
        }
    }

    private static void ensureDataDirExists() throws Exception {
        String activeProfiles = System.getProperty("spring.profiles.active", "");
        boolean packaged = activeProfiles.contains("packaged");

        String configured = System.getProperty("TODOAPP2_DATA_DIR");
        if (configured == null || configured.isBlank()) {
            String dir;
            if (packaged) {
                String localAppData = System.getenv("LOCALAPPDATA");
                if (localAppData == null || localAppData.isBlank()) {
                    localAppData = System.getProperty("user.home");
                }
                dir = Path.of(localAppData, "TodoApp2", "data").toString();
            } else {
                dir = Path.of(System.getProperty("user.dir"), "data").toString();
            }
            System.setProperty("TODOAPP2_DATA_DIR", dir);
        }

        Path dataDir = Path.of(System.getProperty("TODOAPP2_DATA_DIR"));
        Files.createDirectories(dataDir);
    }
}
