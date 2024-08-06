package com.example.shop.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;
import org.json.JSONObject;

@RestController
public class ImageUploadController {

    @PostMapping("/upload/image")
    @ResponseBody
    public String uploadImage(@RequestParam("upload") MultipartFile file) {
        try {
            byte[] bytes = file.getBytes();
            String base64Image = Base64.getEncoder().encodeToString(bytes);

            JSONObject json = new JSONObject();
            json.put("uploaded", true);
            json.put("url", "data:image/png;base64," + base64Image);

            return json.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "{\"uploaded\":false,\"error\":{\"message\":\"Could not upload the image.\"}}";
        }
    }
}