package MLag;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class FilesLogic {


    private static final String INPUT_PATH = "./input";
    private static final String OUTPUT_PATH = "./output";

    private static final File input = new File(INPUT_PATH);
    private static final File output = new File(OUTPUT_PATH);

    private List<File> imageSetFromInput = new ArrayList<>();


    private List<ImageDocumentPromt> imageDocumentPromts = new ArrayList<>();

    private int targetSize = 512;


    public FilesLogic() {
        initFolders();
        readFiles();
    }




    /// инициализация сначала.
    public void init() {
        readFiles();
        //cropImageSet(imageSetFromInput);
    }

    /// подготавливает файлы для просмотра в ГУИ.
    public void resizedCroppedImage(String firstPromt) {
        try {


            for (int i = 0; i < imageSetFromInput.size(); i++) {
                File file = imageSetFromInput.get(i);
                String fileName = file.getName().toLowerCase();

                if (!fileName.endsWith(".jpg") && !fileName.endsWith(".jpeg") && !fileName.endsWith(".png")) {
                    System.out.println("File skipped: " + fileName);
                } else {
                    //fileNames.add(fileName);
                    ImageDocumentPromt imageDocumentPromt = new ImageDocumentPromt();
                    imageDocumentPromt.setFileName(fileName);
                    imageDocumentPromts.add(imageDocumentPromt);
                }

                imageDocumentPromts.get(i).setCroppedImage(resizeImage(file, this.targetSize));
                imageDocumentPromts.get(i).setPromt(firstPromt);
                System.out.println(i);
            }


        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public List<ImageDocumentPromt> getImageDocumentPromts() {
        return this.imageDocumentPromts;
    }

    public void setImageDocumentPromts(List<ImageDocumentPromt> imageDocumentPromts) {
        if (imageDocumentPromts.size() == this.imageDocumentPromts.size()) {
            this.imageDocumentPromts = imageDocumentPromts;
        }
    }

    public void generated(List<String> fileNames, int targetSize, Map<String, String> promts, String newFileName) {

        List<BufferedImage> imageList = new ArrayList<>();

        try {

            if (targetSize == 0 | targetSize <= 64 | targetSize >= 4096) {
                JOptionPane.showMessageDialog(null, "Image size can't be less 64x64 or 4096x4096");
                return;
            } else {
                this.targetSize = targetSize;
            }

            for (int i = 0; i < imageSetFromInput.size(); i++) {
                if (imageSetFromInput.get(i).getName().toLowerCase().equalsIgnoreCase(fileNames.get(i))) {
                    imageDocumentPromts.get(i).setImage(resizeImage(imageSetFromInput.get(i), targetSize));
                }
            }
        } catch (IOException e) {
            System.out.println(e);
        }

    }


    private void renameAndWrite(List<ImageDocumentPromt> imageDocumentPromts, String newFileName) {
        for (int i = 0; i < imageDocumentPromts.size(); i++) {

            String newName = (i == 0) ? newFileName + ".png" : newFileName + i + ".png";
            imageDocumentPromts.get(i).setFileName(newName);

            //write images

            File file = savedBufferedImageToFile(imageDocumentPromts.get(i).getImage(), "png", OUTPUT_PATH + "/" + imageDocumentPromts.get(i).getFileName());


            //creating documents and writed on disk

            String documentFileName = imageDocumentPromts.get(i).getFileName();
            FileWriter fileWriter;
            try {


                if (i == 0) {
                    File documentFile = new File(OUTPUT_PATH + "/" + documentFileName + ".txt");
                    fileWriter = new FileWriter(documentFile);
                    fileWriter.write(imageDocumentPromts.get(i).getPromt());
                    fileWriter.flush();
                    fileWriter.close();
                } else {
                    File documentFile = new File(OUTPUT_PATH + "/" + documentFileName + i + ".txt");
                    fileWriter = new FileWriter(documentFile);
                    fileWriter.write(imageDocumentPromts.get(i).getPromt());
                    fileWriter.flush();
                    fileWriter.close();
                }

            } catch (IOException e) {
                System.out.println(e);
            }
        }
    }


    public static File savedBufferedImageToFile(BufferedImage image, String format, String filePath) {
        File outputFile = new File(filePath);

        try {
            boolean success = ImageIO.write(image, format, outputFile);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return outputFile;
    }


    private BufferedImage resizeImage(File file, int targetSize) throws IOException {
        BufferedImage original = ImageIO.read(file);

        if (original != null) {
            double scale = Math.min((double) targetSize / original.getWidth(), (double) targetSize / original.getHeight());
            int newW = (int) (original.getWidth() * scale), newH = (int) (original.getHeight() * scale);
            Image scaled = original.getScaledInstance(newW, newH, Image.SCALE_SMOOTH);

            BufferedImage resized = new BufferedImage(targetSize, targetSize, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = resized.createGraphics();
            g2d.setColor(Color.BLACK);
            g2d.fillRect(0, 0, targetSize, targetSize);
            int x = (targetSize - newW) / 2, y = (targetSize - newH) / 2;
            g2d.drawImage(scaled, x, y, null);
            g2d.dispose();

            return resized;
            //croppedBufferedImage.add(resized);


        }
        return null;
    }


/*    public void Rename(String rename, int targetSize) {

        readFiles();
        if (targetSize == 0 | targetSize <= 64 | targetSize >= 4096) {
            JOptionPane.showMessageDialog(null, "Image size can't be less 64x64 or 4096x4096");
            return;
        } else {
            this.targetSize = targetSize;
        }

        int cpus = Runtime.getRuntime().availableProcessors();

        ExecutorService executorService = Executors.newFixedThreadPool(cpus);

        for (int i = 0; i < imageSetFromInput.size(); i++) {
            final int index = i;
            Future<?> future = executorService.submit(() -> {


                File file = imageSetFromInput.get(index);
                String newName = (index == 0) ? rename + ".png" : rename + index + ".png";
                File outputFile = new File(OUTPUT_PATH + "/" + newName);
                processingImage(file, outputFile, targetSize);
                BufferedImage but_image = processingImage(file, 512);
                croppedImageAndName.put(file.getName().toLowerCase(), but_image);

            });
        }

    }*/

/*    public BufferedImage processingImage(File inputFile, int targetSize) {
        try {
            String fileName = inputFile.getName().toLowerCase();

            if (!fileName.endsWith(".jpg") && !fileName.endsWith(".jpeg") && !fileName.endsWith(".png")) {
                System.out.println("File skipped: " + inputFile.getName());
            }

            BufferedImage original = ImageIO.read(inputFile);
            if (original != null) {
                double scale = Math.min((double) targetSize / original.getWidth(), (double) targetSize / original.getHeight()

                );

                int newW = (int) (original.getWidth() * scale);
                int newH = (int) (original.getHeight() * scale);
                Image scaled = original.getScaledInstance(newW, newH, Image.SCALE_SMOOTH);

                BufferedImage resized = new BufferedImage(targetSize, targetSize, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2d = resized.createGraphics();

                g2d.setColor(Color.BLACK);
                g2d.fillRect(0, 0, targetSize, targetSize);

                int x = (targetSize - newW) / 2;
                int y = (targetSize - newH) / 2;

                g2d.drawImage(scaled, x, y, null);
                g2d.dispose();
                return resized;

            *//*    ImageIO.write(resized, "png", outputFile);
                System.out.println("Processed: " + outputFile.getName());
                resizedImageList.add(resized);*//*
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return null; ///FIX!
    }*/






    private void readFiles() {
        for (File file : input.listFiles()) {
            if (file.isFile()) {
                imageSetFromInput.add(file);
            }
        }
    }


    public static List<File> getImageListFromOutput() {

        List<File> fileArray = new ArrayList<>();

        for (File file : output.listFiles()) {
            if (file.isFile()) {
                String image_name = file.getName().toLowerCase();
                if (image_name.endsWith(".png")) {
                    fileArray.add(file);
                }
            }
        }
        return fileArray;
    }

    public static List<File> getDocumentListFromOutput() {

        List<File> fileArray = new ArrayList<>();

        for (File file : output.listFiles()) {
            if (file.isFile()) {
                String image_name = file.getName().toLowerCase();
                if (image_name.endsWith(".txt")) {
                    fileArray.add(file);
                }
            }
        }
        return fileArray;
    }


    private void initFolders() {
        File input = new File(INPUT_PATH);
        File output = new File(OUTPUT_PATH);

        if (!input.isDirectory()) {
            input.mkdirs();
        }
        if (!output.isDirectory()) {
            output.mkdirs();
        }
    }


}
