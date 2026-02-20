package com.iset.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.iset.DTO.GeneratePlanRequest;
import java.util.*;

@Service
public class AIPlanService {
    
    @Value("${groq.api.url:https://api.groq.com/openai/v1/chat/completions}")
    private String groqApiUrl;

    @Value("${groq.api.model:llama3-70b-8192}")
    private String model;
    
    // Option 1: Inject API key from application.properties (RECOMMENDED)
    @Value("${groq.api.key:}")
    private String groqApiKey;
    
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    public AIPlanService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }
    
    public Map<String, Object> generateNutritionPlan(GeneratePlanRequest request) {
        try {
            String prompt = buildPrompt(request);
            
            // Get API key with fallback to environment variable
            String apiKey = groqApiKey != null && !groqApiKey.isEmpty() 
                ? groqApiKey 
                : System.getenv("GROQ_API_KEY");
            
            // DEBUG: Log API key status (remove in production!)
            if (apiKey == null || apiKey.isEmpty()) {
                System.err.println("ERROR: GROQ_API_KEY is not set!");
                System.err.println("Please set it in application.properties or as environment variable");
                return generateFallbackPlan(request);
            }
            
            System.out.println("DEBUG: API Key found (length: " + apiKey.length() + ")");
            System.out.println("DEBUG: Using model: " + model);
            System.out.println("DEBUG: API URL: " + groqApiUrl);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            requestBody.put("max_tokens", 2000);
            requestBody.put("temperature", 0.7);
            
            List<Map<String, String>> messages = new ArrayList<>();
            
            // System message for better JSON responses
            Map<String, String> systemMessage = new HashMap<>();
            systemMessage.put("role", "system");
            systemMessage.put("content", "You are a professional nutritionist. Always respond with valid JSON format only.");
            messages.add(systemMessage);
            
            // User message
            Map<String, String> userMessage = new HashMap<>();
            userMessage.put("role", "user");
            userMessage.put("content", prompt);
            messages.add(userMessage);
            
            requestBody.put("messages", messages);
            
            System.out.println("DEBUG: Sending request to Groq API...");
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            
            ResponseEntity<String> response = restTemplate.postForEntity(
                groqApiUrl, 
                entity, 
                String.class
            );
            
            System.out.println("DEBUG: Received response from Groq API");
            
            return parseGroqResponse(response.getBody());
            
        } catch (Exception e) {
            System.err.println("Error generating AI plan: " + e.getMessage());
            e.printStackTrace();
            return generateFallbackPlan(request);
        }
    }
    
    private String buildPrompt(GeneratePlanRequest request) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Create a personalized nutrition plan based on the following client profile:\n\n");
        prompt.append("Age: ").append(request.getAge()).append(" years\n");
        prompt.append("Gender: ").append(request.getSexe()).append("\n");
        prompt.append("Weight: ").append(request.getPoids()).append(" kg\n");
        prompt.append("Height: ").append(request.getTaille()).append(" cm\n");
        prompt.append("Goals: ").append(request.getObjectifs() != null ? request.getObjectifs() : "General health").append("\n");
        prompt.append("Allergies: ").append(request.getAllergies() != null ? request.getAllergies() : "None").append("\n");
        prompt.append("Chronic Conditions: ").append(request.getMaladiesChroniques() != null ? request.getMaladiesChroniques() : "None").append("\n");
        prompt.append("Activity Level: ").append(request.getNiveauActivite() != null ? request.getNiveauActivite() : "Moderate").append("\n\n");
        
        prompt.append("Please provide:\n");
        prompt.append("1. A brief plan title\n");
        prompt.append("2. A description of the nutritional strategy\n");
        prompt.append("3. Detailed recommendations including meal suggestions and tips\n");
        prompt.append("4. Daily calorie target\n");
        prompt.append("5. Macronutrient breakdown (proteins, carbs, fats in grams)\n\n");
        prompt.append("IMPORTANT: Respond ONLY with valid JSON format. Use this exact structure:\n");
        prompt.append("{\n");
        prompt.append("  \"titre\": \"plan title\",\n");
        prompt.append("  \"description\": \"description text\",\n");
        prompt.append("  \"recommendations\": \"detailed recommendations\",\n");
        prompt.append("  \"calories\": 2000,\n");
        prompt.append("  \"proteins\": 150,\n");
        prompt.append("  \"carbs\": 250,\n");
        prompt.append("  \"fats\": 65\n");
        prompt.append("}");
        
        return prompt.toString();
    }
    
    private Map<String, Object> parseGroqResponse(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            
            // Parse Groq's OpenAI-compatible response format
            JsonNode messageContent = root.path("choices")
                .get(0)
                .path("message")
                .path("content");
            
            String textContent = messageContent.asText();
            
            // Extract JSON from response
            String jsonContent = textContent;
            if (textContent.contains("```json")) {
                jsonContent = textContent.substring(
                    textContent.indexOf("```json") + 7,
                    textContent.lastIndexOf("```")
                ).trim();
            } else if (textContent.contains("```")) {
                jsonContent = textContent.substring(
                    textContent.indexOf("```") + 3,
                    textContent.lastIndexOf("```")
                ).trim();
            } else if (textContent.contains("{")) {
                int start = textContent.indexOf("{");
                int end = textContent.lastIndexOf("}") + 1;
                jsonContent = textContent.substring(start, end);
            }
            
            JsonNode parsedContent = objectMapper.readTree(jsonContent);
            
            Map<String, Object> result = new HashMap<>();
            result.put("titre", parsedContent.path("titre").asText("Personalized Nutrition Plan"));
            result.put("description", parsedContent.path("description").asText("A customized nutrition plan."));
            result.put("recommendations", parsedContent.path("recommendations").asText("Follow a balanced diet."));
            result.put("calories", parsedContent.path("calories").asInt(2000));
            result.put("proteins", parsedContent.path("proteins").asInt(150));
            result.put("carbs", parsedContent.path("carbs").asInt(250));
            result.put("fats", parsedContent.path("fats").asInt(65));
            
            return result;
            
        } catch (Exception e) {
            System.err.println("Error parsing Groq response: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to parse AI response", e);
        }
    }
    
    private Map<String, Object> generateFallbackPlan(GeneratePlanRequest request) {
        System.out.println("INFO: Using fallback plan generation");
        
        Map<String, Object> fallbackPlan = new HashMap<>();
        
        double bmr = calculateBMR(request);
        int calories = (int) Math.round(bmr * getActivityMultiplier(request.getNiveauActivite()));
        
        fallbackPlan.put("titre", "Balanced Nutrition Plan");
        fallbackPlan.put("description", "A balanced nutrition plan tailored to your profile with focus on whole foods and adequate macronutrient distribution.");
        fallbackPlan.put("recommendations", buildFallbackRecommendations(request, calories));
        fallbackPlan.put("calories", calories);
        fallbackPlan.put("proteins", (int) Math.round(calories * 0.3 / 4));
        fallbackPlan.put("carbs", (int) Math.round(calories * 0.5 / 4));
        fallbackPlan.put("fats", (int) Math.round(calories * 0.2 / 9));
        
        return fallbackPlan;
    }
    
    private double calculateBMR(GeneratePlanRequest request) {
        if ("Homme".equalsIgnoreCase(request.getSexe()) || "Male".equalsIgnoreCase(request.getSexe())) {
            return 88.362 + (13.397 * request.getPoids()) + (4.799 * request.getTaille()) - (5.677 * request.getAge());
        } else {
            return 447.593 + (9.247 * request.getPoids()) + (3.098 * request.getTaille()) - (4.330 * request.getAge());
        }
    }
    
    private double getActivityMultiplier(String activityLevel) {
        if (activityLevel == null) return 1.375;
        
        switch (activityLevel.toLowerCase()) {
            case "sedentary":
            case "sedentaire":
                return 1.2;
            case "moderate":
            case "modere":
                return 1.375;
            case "active":
            case "actif":
                return 1.55;
            case "very active":
            case "tres actif":
                return 1.725;
            default:
                return 1.375;
        }
    }
    
    private String buildFallbackRecommendations(GeneratePlanRequest request, int calories) {
        StringBuilder recommendations = new StringBuilder();
        
        recommendations.append("Daily Meal Plan:\n\n");
        recommendations.append("Breakfast: High-protein meal with whole grains and fruits\n");
        recommendations.append("- Example: Oatmeal with berries, nuts, and Greek yogurt\n\n");
        
        recommendations.append("Lunch: Balanced meal with lean protein and vegetables\n");
        recommendations.append("- Example: Grilled chicken with quinoa and mixed vegetables\n\n");
        
        recommendations.append("Dinner: Light yet nutritious meal\n");
        recommendations.append("- Example: Baked fish with sweet potato and steamed broccoli\n\n");
        
        recommendations.append("Snacks: 2-3 healthy snacks throughout the day\n");
        recommendations.append("- Examples: Fresh fruits, nuts, hummus with vegetables\n\n");
        
        recommendations.append("Hydration: Drink 8-10 glasses of water daily\n\n");
        
        recommendations.append("Tips:\n");
        recommendations.append("- Eat every 3-4 hours to maintain energy levels\n");
        recommendations.append("- Include colorful vegetables in every meal\n");
        recommendations.append("- Prioritize whole, unprocessed foods\n");
        recommendations.append("- Get adequate sleep (7-9 hours) for optimal results\n");
        
        if (request.getAllergies() != null && !request.getAllergies().isEmpty()) {
            recommendations.append("\nAllergy Considerations: Avoid ").append(request.getAllergies()).append("\n");
        }
        
        if (request.getMaladiesChroniques() != null && !request.getMaladiesChroniques().isEmpty()) {
            recommendations.append("\nHealth Considerations: Plan adapted for ").append(request.getMaladiesChroniques()).append("\n");
        }
        
        return recommendations.toString();
    }
}