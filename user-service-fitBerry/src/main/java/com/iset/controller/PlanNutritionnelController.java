package com.iset.controller;

import com.iset.DTO.PlanNutritionnelDTO;
import com.iset.entity.PlanNutritionnel;
import com.iset.repository.PlanNutritionnelRepository;
import com.iset.service.PDFGenerationService;
import com.iset.service.PlanNutritionnelService;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/plans")
public class PlanNutritionnelController {
    
    private final PlanNutritionnelService planService;
    private final PDFGenerationService pdfService;
    private final PlanNutritionnelRepository planRepository;
    
    public PlanNutritionnelController(PlanNutritionnelService planService,
                                     PDFGenerationService pdfService,
                                     PlanNutritionnelRepository planRepository) {
        this.planService = planService;
        this.pdfService = pdfService;
        this.planRepository = planRepository;
    }
    
    @PostMapping("/generate")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<?> generatePlan(@AuthenticationPrincipal Jwt jwt) {
        try {
            String email = jwt.getClaim("email");
            if (email == null) {
                email = jwt.getClaim("preferred_username");
            }
            
            if (email == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new ErrorResponse("Email not found in token"));
            }
            
            PlanNutritionnelDTO plan = planService.generatePlan(email);
            return ResponseEntity.status(HttpStatus.CREATED).body(plan);
            
        } catch (RuntimeException e) {
            System.err.println("Error generating plan: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @GetMapping("/my-plans")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<?> getMyPlans(@AuthenticationPrincipal Jwt jwt) {
        try {
            String email = jwt.getClaim("email");
            if (email == null) {
                email = jwt.getClaim("preferred_username");
            }
            
            if (email == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            List<PlanNutritionnelDTO> plans = planService.getClientPlans(email);
            return ResponseEntity.ok(plans);
            
        } catch (Exception e) {
            System.err.println("Error fetching plans: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/{planId}")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<?> getPlanById(
            @PathVariable Long planId,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            String email = jwt.getClaim("email");
            if (email == null) {
                email = jwt.getClaim("preferred_username");
            }
            
            if (email == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            PlanNutritionnelDTO plan = planService.getPlanById(planId, email);
            return ResponseEntity.ok(plan);
            
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @GetMapping("/{planId}/download")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<?> downloadPlanPDF(
            @PathVariable Long planId,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            String email = jwt.getClaim("email");
            if (email == null) {
                email = jwt.getClaim("preferred_username");
            }
            
            if (email == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            PlanNutritionnelDTO planDTO = planService.getPlanById(planId, email);
            
            PlanNutritionnel plan = planRepository.findById(planId)
                    .orElseThrow(() -> new RuntimeException("Plan not found"));
            
            byte[] pdfBytes = pdfService.generatePlanPDF(plan);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDisposition(
                ContentDisposition.builder("attachment")
                    .filename("nutrition-plan-" + planId + ".pdf")
                    .build()
            );
            headers.setContentLength(pdfBytes.length);
            
            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
            
        } catch (Exception e) {
            System.err.println("Error generating PDF: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to generate PDF"));
        }
    }
    
    @DeleteMapping("/{planId}")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<?> deletePlan(
            @PathVariable Long planId,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            String email = jwt.getClaim("email");
            if (email == null) {
                email = jwt.getClaim("preferred_username");
            }
            
            if (email == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            planService.deletePlan(planId, email);
            return ResponseEntity.noContent().build();
            
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ErrorResponse(e.getMessage()));
        }
    }
    
    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PlanNutritionnelDTO>> getAllPlansForAdmin() {
        try {
            List<PlanNutritionnelDTO> plans = planService.getAllPlansForAdmin();
            return ResponseEntity.ok(plans);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @DeleteMapping("/admin/{planId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> adminDeletePlan(@PathVariable Long planId) {
        try {
            planService.adminDeletePlan(planId);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    static class ErrorResponse {
        private String error;
        
        public ErrorResponse(String error) {
            this.error = error;
        }
        
        public String getError() {
            return error;
        }
        
        public void setError(String error) {
            this.error = error;
        }
    }
}