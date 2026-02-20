package com.iset.service;

import com.iset.DTO.GeneratePlanRequest;
import com.iset.DTO.PlanNutritionnelDTO;
import com.iset.entity.Client;
import com.iset.entity.PlanNutritionnel;
import com.iset.entity.User;
import com.iset.repository.PlanNutritionnelRepository;
import com.iset.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PlanNutritionnelService {
    
    private final PlanNutritionnelRepository planRepository;
    private final UserRepository userRepository;
    private final AIPlanService aiPlanService;
    
    public PlanNutritionnelService(PlanNutritionnelRepository planRepository,
                                  UserRepository userRepository,
                                  AIPlanService aiPlanService) {
        this.planRepository = planRepository;
        this.userRepository = userRepository;
        this.aiPlanService = aiPlanService;
    }
    
    @Transactional
    public PlanNutritionnelDTO generatePlan(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
        
        if (!(user instanceof Client)) {
            throw new RuntimeException("Only clients can generate nutrition plans");
        }
        
        Client client = (Client) user;
        
        if (client.getAge() == null || client.getPoids() == null || 
            client.getTaille() == null || client.getSexe() == null) {
            throw new RuntimeException("Please complete your profile before generating a plan");
        }
        
        GeneratePlanRequest request = new GeneratePlanRequest();
        request.setAge(client.getAge());
        request.setSexe(client.getSexe());
        request.setPoids(client.getPoids());
        request.setTaille(client.getTaille());
        request.setObjectifs(client.getObjectifs());
        request.setAllergies(client.getAllergies());
        request.setMaladiesChroniques(client.getMaladiesChroniques());
        request.setNiveauActivite(client.getNiveauActivite());
        
        Map<String, Object> aiResponse = aiPlanService.generateNutritionPlan(request);
        
        PlanNutritionnel plan = new PlanNutritionnel();
        plan.setClientId(client.getId());
        plan.setTitre((String) aiResponse.get("titre"));
        plan.setDescription((String) aiResponse.get("description"));
        plan.setRecommendations((String) aiResponse.get("recommendations"));
        plan.setCalories((Integer) aiResponse.get("calories"));
        plan.setProteins((Integer) aiResponse.get("proteins"));
        plan.setCarbs((Integer) aiResponse.get("carbs"));
        plan.setFats((Integer) aiResponse.get("fats"));
        plan.setCreatedAt(LocalDateTime.now());
        
        PlanNutritionnel savedPlan = planRepository.save(plan);
        
                
        return convertToDTO(savedPlan);
    }
    
    public List<PlanNutritionnelDTO> getClientPlans(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
        
        return planRepository.findByClientIdAndIsDeletedFalseOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public PlanNutritionnelDTO getPlanById(Long planId, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
        
        PlanNutritionnel plan = planRepository.findById(planId)
                .orElseThrow(() -> new RuntimeException("Plan not found"));
        
        if (!plan.getClientId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access to this plan");
        }
        
        if (plan.getIsDeleted()) {
            throw new RuntimeException("Plan not found");
        }
        
        return convertToDTO(plan);
    }
    
    @Transactional
    public void deletePlan(Long planId, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
        
        PlanNutritionnel plan = planRepository.findById(planId)
                .orElseThrow(() -> new RuntimeException("Plan not found"));
        
        if (!plan.getClientId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized to delete this plan");
        }
        
        plan.setIsDeleted(true);
        plan.setDeletedAt(LocalDateTime.now());
        planRepository.save(plan);
    }
    
    public List<PlanNutritionnelDTO> getAllPlansForAdmin() {
        return planRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public void adminDeletePlan(Long planId) {
        PlanNutritionnel plan = planRepository.findById(planId)
                .orElseThrow(() -> new RuntimeException("Plan not found"));
        
        planRepository.delete(plan);
    }
    
    private PlanNutritionnelDTO convertToDTO(PlanNutritionnel plan) {
        return new PlanNutritionnelDTO(
            plan.getId(),
            plan.getClientId(),
            plan.getTitre(),
            plan.getDescription(),
            plan.getRecommendations(),
            plan.getCalories(),
            plan.getProteins(),
            plan.getCarbs(),
            plan.getFats(),
            plan.getCreatedAt()
        );
    }
}