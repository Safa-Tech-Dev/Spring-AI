package com.safa.media.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.openai.OpenAiImageOptions;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

@Service
public class ImageService {

    private final ImageModel imageModel;
    private final Logger logger = LoggerFactory.getLogger(ImageService.class);

    public ImageService(ImageModel imageModel) {
        this.imageModel = imageModel;
    }

    public String generateImage(String prompt) throws IOException {

        OpenAiImageOptions openAiImageOptions = OpenAiImageOptions.builder()
                .N(1)
//                .model()
                .quality("low")
                .height(1024)
                .width(1024)
                .build();
        logger.info("image Options {} ", openAiImageOptions);

        ImageResponse imageResponse = imageModel.call(new ImagePrompt(prompt, openAiImageOptions));

        logger.info("image response {} ", imageResponse);
        logger.info("image generations {} ", imageResponse.getResult());

        convertAndWrite(imageResponse.getResult().getOutput().getB64Json());
        return "Image Generated";
    }

    private void convertAndWrite(String b64Json) throws IOException {

        byte[] decode = Base64.getDecoder().decode(b64Json);
        Files.write(Path.of("image.png"),decode);
        logger.info("File saved successfully!");
    }
}
