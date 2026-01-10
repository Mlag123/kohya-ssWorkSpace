package MLag.Ollama;

import io.github.ollama4j.Ollama;
import io.github.ollama4j.exceptions.OllamaException;
import io.github.ollama4j.models.generate.OllamaGenerateRequest;
import io.github.ollama4j.models.response.OllamaResult;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class OllamaImage {

    private String IP = "http://localhost:11434";
    public static final String defaultPromt = "Пиши на русском, что изображено на картинке? " +
            "На основе этой картинки, напиши промт для Stable Diffusion, детально опиши позу, тип одежды, шерсти," +
            " и цвет одежды. Напиши только промт, что бы мне не пришлось думать, как спарсить твой ответ," +
            " напиши на двух языках промт на английском, и на русском";
    private int requestTimeOutSeconds = 120;
    private String ollama_model = "gemma3:4b";
    private Ollama ollama = new Ollama(IP);

    public OllamaImage() {

        ollama.setRequestTimeoutSeconds(requestTimeOutSeconds);
    }

    public boolean isOllamaConnected() {
        try {
            return ollama.ping();
        } catch (OllamaException e) {
           return false;
        }
    }



    public String sendImageInOllama(BufferedImage imageFile, String promt) throws IOException {


        if (promt.isEmpty()) {
            promt = defaultPromt;
        }

        String imageBase64 = convertBufferedImageToBase64(imageFile,"png");

        try {
            OllamaResult result =
                    ollama.generate(
                            OllamaGenerateRequest.builder()
                                    .withModel(ollama_model)
                                    .withPrompt(promt)
                                    .withImagesBase64(List.of(imageBase64))
                                    .build(),
                            null);
            return result.getResponse();

        } catch (OllamaException e) {
            return e.toString();
            //throw new RuntimeException(e);
        }


    }

    private String convertBufferedImageToBase64(BufferedImage image, String format) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, format, baos);
        byte[] imageBytes = baos.toByteArray();
        return Base64.getEncoder().encodeToString(imageBytes);
    }

    public String sendImageInOllama(File imageFile, String promt) throws IOException {


        if (promt.isEmpty()) {
            promt = defaultPromt;
        }


        try {
            OllamaResult result =
                    ollama.generate(
                            OllamaGenerateRequest.builder()
                                    .withModel(ollama_model)
                                    .withPrompt(promt)
                                    .withImages(List.of(imageFile))
                                    .build(),
                            null);
            return result.getResponse();

        } catch (OllamaException e) {
            throw new RuntimeException(e);
        }


    }

    public String sendMessageInOllama(String promt) throws IOException {


        if (promt.isEmpty()) {
            return "Your promt is empty";
        }


        try {
            OllamaResult result =
                    ollama.generate(
                            OllamaGenerateRequest.builder()
                                    .withModel(ollama_model)
                                    .withPrompt(promt)
                                    .build(),
                            null);
            return result.getResponse();

        } catch (OllamaException e) {
            throw new RuntimeException(e);
        }


    }

}
