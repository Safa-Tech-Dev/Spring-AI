package com.safa.media.controller;

import com.safa.media.service.AudioService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/audio")
public class AudioController {

    private AudioService audioService;

    public AudioController(AudioService audioService) {
        this.audioService = audioService;
    }

    @PostMapping("/text")
    public ResponseEntity<String> speechToText(
            @RequestParam("audioFile") MultipartFile audioFile
    ) {


        //spring ai -->
        String responseText=audioService.convertAudioToText(audioFile.getResource());
        return ResponseEntity.ok(responseText);

    }


    //resource folder se [classpath]
    @PostMapping("/transcipt")
    public ResponseEntity<String> audioToTranscript(@Value("${classpath:sample.m4a}")Resource inputAudio){

        String transcipted = audioService.convertAudioToText(inputAudio);
        return ResponseEntity.ok(transcipted);
    }

    @PostMapping("/transcript-with-options")
    public ResponseEntity<String> transcriptAudioWithOptions(
            @Value("${classpath:sample.m4a}") Resource inputAudio
    ) {


        //spring ai -->
        String responseText=audioService.convertAudioToTextWithOptions(inputAudio);
        return ResponseEntity.ok(responseText);

    }
}
