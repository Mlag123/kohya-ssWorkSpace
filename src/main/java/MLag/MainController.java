package MLag;

import MLag.Ollama.OllamaImage;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.scene.control.*;  // ← ЭТО ВАЖНО! Это javafx.scene.control.*
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class MainController {
    private FilesLogic filesLogic;
    private OllamaImage ollamaImage;
    private List<File> documentArray = new ArrayList<>();
    private String imageName;
    private String resolution;
    private String promt;
    private boolean isDocumentGenerate = false;
    private List<ImageDocumentPromt> imageDocumentPromts = new ArrayList<>();

    private int count_Image = 0;
    private int count_max = 0;

    @FXML
    private TextField imageNameField;
    @FXML
    private TextField resolutionField;
    @FXML
    private TextField firstPromtField;

    //ai
    @FXML
    private TextField chatField;

    @FXML
    private TextArea chatArea;

    //label
    @FXML
    private Label nameLabel;

    @FXML
    private Label aiStatusLabel;

    @FXML
    private Label imageChooseLabel;


    //buttons
    @FXML
    private Button generateButton;

    @FXML
    private Button prevButton;
    @FXML
    private Button nextButton;

    @FXML
    private Button sendButton;

    //promts

    @FXML
    private TextField promtField;

    // ToggleButtons
    @FXML
    private ToggleButton generatePromptToggle;
    @FXML
    private ToggleButton resizeImageToggle;


    @FXML
    private ImageView imageView;


    // Меню
    @FXML
    private MenuItem quitMenuItem;

    @FXML
    private Button loadImageButton;

    @FXML
    private Button sendImageButton;

    @FXML
    private Button resetButton;

    @FXML
    private ProgressBar progressBar;


    public void loadedImageSet() {
        this.imageDocumentPromts = filesLogic.getImageDocumentPromts();
    }

    @FXML
    private void initialize() {
        MessageBus.addListeners(this::addMessage);
        filesLogic = new FilesLogic();
        ollamaImage = new OllamaImage();
        setupStartVariables();
        handleToggleHandlers();
        handleGenerateButton();
    }

    public void cropImage() {
    }


    private void setupStartVariables() {
        if (ollamaImage.isOllamaConnected()) {
            aiStatusLabel.setText("Connected!");
            chatField.setDisable(false);
            chatArea.setDisable(false);

        } else {
            chatField.setDisable(true);
            aiStatusLabel.setText("Not Connected!");
            chatArea.setDisable(true);
        }
        chatArea.setEditable(false);

        imageChooseLabel.setText("");
        nameLabel.setText("");


    }


    private void handleToggleHandlers() {

        generatePromptToggle.setOnAction((event) -> {
            firstPromtField.setDisable(!generatePromptToggle.isSelected());
            promtField.setDisable(!generatePromptToggle.isSelected());
            isDocumentGenerate = generatePromptToggle.isSelected();

        });

        resizeImageToggle.setOnAction((event -> {

            resolutionField.setDisable(!resizeImageToggle.isSelected());

        }));

    }


    private void handleGenerateButton() {


        loadImageButton.setOnAction(event -> {
            filesLogic.resizedCroppedImage(promt);
            loadedImageSet();
            count_max = imageDocumentPromts.size() - 1;
            nameLabel.setText(imageDocumentPromts.get(count_Image).getFileName());
            imageChooseLabel.setText(String.valueOf(count_Image));
            promtField.setText(imageDocumentPromts.get(count_Image).getPromt());
            imageView.setImage(setBufferImageToImageView(imageDocumentPromts.get(count_Image).getCroppedImage()).getImage());


        });


        prevButton.setOnAction(event -> {
            if (count_Image > 0) {
                count_Image--;
            } else {
                count_Image = 0;
            }
            System.out.println(count_Image);
            imageChooseLabel.setText(String.valueOf(count_Image));
            imageView.setImage(setBufferImageToImageView(imageDocumentPromts.get(count_Image).getCroppedImage()).getImage());
            promtField.setText(imageDocumentPromts.get(count_Image).getPromt());

        });


        nextButton.setOnAction(event -> {
            if (count_Image < count_max) {
                count_Image++;
            } else {
                count_Image = count_max;
            }
            System.out.println(count_Image);
            imageChooseLabel.setText(String.valueOf(count_Image));
            imageView.setImage(setBufferImageToImageView(imageDocumentPromts.get(count_Image).getCroppedImage()).getImage());
            promtField.setText(imageDocumentPromts.get(count_Image).getPromt());
        });

        imageNameField.textProperty().addListener((observable, oldValue, newValue) -> {
            imageName = imageNameField.getText();

        });


        resolutionField.textProperty().addListener((observable, oldValue, newValue) -> {
            resolution = resolutionField.getText();

        });


        firstPromtField.textProperty().addListener((observable, oldValue, newValue) -> {
            promt = firstPromtField.getText();

        });

        promtField.textProperty().addListener((observable, oldValue, newValue) -> {
            imageDocumentPromts.get(count_Image).setPromt(promtField.getText());

        });

        sendImageButton.setOnAction(event -> {

            String _chatFieldPromt = chatField.getText();

            if (_chatFieldPromt.isEmpty()) {
                _chatFieldPromt = OllamaImage.defaultPromt;
            }

            try {
                String result = ollamaImage.sendImageInOllama(imageDocumentPromts.get(count_Image).getCroppedImage(), _chatFieldPromt);
                addMessage(result);

            } catch (IOException e) {
                MessageBus.sendMessageAsync(e.getMessage());
            } catch (IndexOutOfBoundsException e) {
                MessageBus.sendMessageAsync(e.getMessage());

            }

        });

        sendButton.setOnAction(event -> {
            try {
                String result = ollamaImage.sendMessageInOllama(chatField.getText());
                addMessage(result);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        resetButton.setOnAction(event -> {
            chatArea.setText("");
        });


        generateButton.setOnAction(event -> {


            int _resolution = 512;

            if (resolution != null) {
                _resolution = Integer.parseInt(resolution);
            }


        });
    }

    private ImageView setBufferImageToImageView(BufferedImage bufferImageToImageView) {
        ImageView imageView = new ImageView();
        WritableImage fxImage = SwingFXUtils.toFXImage(bufferImageToImageView, null);
        imageView.setImage(fxImage);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        imageView.setCache(true);
        return imageView;
    }

    public MainController getMainController() {
        return this;
    }

    public void addMessage(String message) {
        // Platform.runLater уже в MessageBus, но можно и тут для надежности
        if (Platform.isFxApplicationThread()) {
            // Мы в UI потоке
            addMessageToUI(message);
        } else {
            // Мы не в UI потоке
            Platform.runLater(() -> addMessageToUI(message));
        }
    }

    private void addMessageToUI(String message) {
        try {
            // Проверяем что chatArea инициализирован
            if (chatArea != null) {
                chatArea.appendText(message + "\n");
                chatArea.positionCaret(0);
                chatArea.setScrollTop(0);
            } else {
                System.err.println("chatArea is null!");
            }
        } catch (Exception e) {
            System.err.println("Ошибка добавления сообщения: " + e.getMessage());
        }
    }

}
