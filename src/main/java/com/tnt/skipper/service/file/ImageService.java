package com.tnt.skipper.service.file;

import com.tnt.skipper.model.file.SkippitFile;
import org.springframework.web.multipart.MultipartFile;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Map;

public interface ImageService {

    /**
     * Generates Resized Images of a single image
     *
     * @param multipartFile MultipartFile
     * @return Map of resized images
     * @throws IOException Throws exception
     */
    Map<SkippitFile.SIZE, BufferedImage> generateSizes(MultipartFile multipartFile) throws IOException;

    /**
     * This method saves the all image values to the file system
     *
     * @param filename The name of the image in the file system
     * @param imageMap the key of the map is the size of the image and value is the actual image.
     * @throws IOException Throws exception
     */
    void writeToFileSystem(String filename, Map<SkippitFile.SIZE, BufferedImage> imageMap) throws IOException;
}
