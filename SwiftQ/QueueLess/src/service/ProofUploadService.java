// proof upload option 
package service;

import java.awt.Desktop;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

public class ProofUploadService {
    private static final long MAX_SIZE = 5L * 1024L * 1024L;
    private static final Path UPLOAD_DIR = Path.of("uploads", "priority-proofs");

    // Returns a relative path, or null if the user cancels or the upload is invalid.
    public String chooseAndSaveProof() {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("Image selection is unavailable in this environment (headless mode).");
            return null;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select priority request proof (JPG, JPEG or PNG)");
        chooser.setFileFilter(new FileNameExtensionFilter("Image files (*.jpg, *.jpeg, *.png)", "jpg", "jpeg", "png"));
        if (chooser.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) {
            System.out.println("Image selection cancelled. Priority request was not submitted.");
            return null;
        }
        File selected = chooser.getSelectedFile();
        try {
            if (!selected.isFile() || selected.length() == 0 || selected.length() > MAX_SIZE) {
                System.out.println("Choose a non-empty image smaller than or equal to 5 MB.");
                return null;
            }
            String name = selected.getName().toLowerCase();
            if (!(name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png"))) {
                System.out.println("Only JPG, JPEG and PNG images are allowed.");
                return null;
            }
            if (ImageIO.read(selected) == null) {
                System.out.println("The selected file is not a valid supported image.");
                return null;
            }
            Files.createDirectories(UPLOAD_DIR);
            String extension = name.substring(name.lastIndexOf('.'));
            String storedName = "proof-" + UUID.randomUUID() + extension;
            Path destination = UPLOAD_DIR.resolve(storedName);
            Files.copy(selected.toPath(), destination, StandardCopyOption.COPY_ATTRIBUTES);
            return Path.of("uploads", "priority-proofs", storedName).toString();
        } catch (IOException e) {
            System.out.println("Could not save proof image: " + e.getMessage());
            return null;
        }
    }

    public void openProof(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) {
            System.out.println("No proof image is attached.");
            return;
        }
        File image = new File(relativePath);
        if (!image.exists()) {
            System.out.println("Proof image not found: " + relativePath);
            return;
        }
        try {
            if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(image);
            else System.out.println("Open this proof image manually: " + image.getAbsolutePath());
        } catch (IOException e) {
            System.out.println("Could not open image. File location: " + image.getAbsolutePath());
        }
    }
}
