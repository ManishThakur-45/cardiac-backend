package com.example.backend.project.controller;

import com.example.backend.project.model.Prediction;
import com.example.backend.project.repository.PredictionRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/predictions")
@CrossOrigin(origins = "http://localhost:5173")
public class PredictionController {

    @Autowired
    private PredictionRepository predictionRepository;

    // ✅ Get all predictions
    @GetMapping("/{userId}")
    public List<Prediction> getPredictions(@PathVariable Long userId) {
        return predictionRepository.findByUserId(userId);
    }

    // ✅ Get latest prediction
    @GetMapping("/latest/{userId}")
    public Prediction getLatest(@PathVariable Long userId) {
        return predictionRepository.findTopByUserIdOrderByDateDesc(userId);
    }

    // 🔥 MAIN PREDICTION
    @PostMapping("/predict")
    public Prediction predict(@RequestBody Map<String, Object> input) {

        try {
            RestTemplate restTemplate = new RestTemplate();

            String mlUrl = "http://localhost:5000/predict_manual";

            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();

            formData.add("age", input.get("age").toString());
            formData.add("chol", input.get("chol").toString());
            formData.add("hdl", input.get("hdl").toString());
            formData.add("ldl", input.get("ldl").toString());
            formData.add("trig", input.get("trig").toString());
            formData.add("bp", input.get("bp").toString());
            formData.add("hr", input.get("hr").toString());

            Map response = restTemplate.postForObject(
                    mlUrl,
                    formData,
                    Map.class
            );

            Prediction prediction = new Prediction();

            prediction.setUserId(Long.parseLong(input.get("userId").toString()));
            prediction.setPrediction(response.get("prediction").toString());
            prediction.setRisk((Integer) response.get("risk"));
            prediction.setLevel(response.get("level").toString());
            prediction.setConfidence((Integer) response.get("confidence"));
            prediction.setCompleteness((Integer) response.get("completeness"));
            prediction.setDate(LocalDateTime.now());

            return predictionRepository.save(prediction);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Prediction failed: " + e.getMessage());
        }
    }
}