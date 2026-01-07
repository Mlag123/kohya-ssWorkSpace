package MLag;

import java.awt.image.BufferedImage;

public class ImageDocumentPromt {

    private String fileName;
    private String promt;
    private BufferedImage image;
    private BufferedImage croppedImage;

    public ImageDocumentPromt(String fileName, String promt, BufferedImage image, BufferedImage croppedImage) {
        this.fileName = fileName;
        this.promt = promt;
        this.image = image;
        this.croppedImage = croppedImage;
    }

    public ImageDocumentPromt(){

    }

    public void setCroppedImage(BufferedImage croppedImage) {
        this.croppedImage = croppedImage;
    }

    public BufferedImage getCroppedImage() {
        return croppedImage;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public void setPromt(String promt) {
        this.promt = promt;
    }

    public String getFileName() {
        return fileName;
    }

    public String getPromt() {
        return promt;
    }

    public void setImage(BufferedImage image) {
        this.image = image;
    }

    public BufferedImage getImage() {
        return image;
    }
}
