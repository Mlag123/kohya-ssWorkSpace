package MLag;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import javax.swing.*;
import java.util.Scanner;

public class Window extends Application {


    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/main.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root,850,580);
        stage.setTitle("Kohya-ss workspace");
        stage.setScene(scene);
/*        stage.setMinHeight(580);
        stage.setMaxHeight(580);*/
        stage.setResizable(false);
        stage.show();
    }


}
