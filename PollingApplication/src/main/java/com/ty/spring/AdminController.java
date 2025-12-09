package com.ty.spring;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    // Corrected injection: Use CandService for all business logic
    private final CandService candService;

    public AdminController(CandService candService) {
        this.candService = candService;
    }

    /**
     * Displays the Admin Dashboard with current polling results.
     * Accessible at /admin/dashboard
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("candidates", candService.findAll());
        return "admin-dashboard";
    }

    // --- New Candidate Option Feature ---
    
    /**
     * Displays the form for adding a new candidate option.
     * Accessible at /admin/candidates/new
     */
    @GetMapping("/candidates/new")
    public String showNewCandidateForm(Model model) {
        // Pass a new Cand object to the form for data binding
        model.addAttribute("candidate", new Cand());
        return "admin-add-candidate";
    }

    /**
     * Handles the form submission to add a new candidate.
     * Accessible at POST /admin/candidates/add
     */
    @PostMapping("/candidates/add")
    public String addCandidate(Cand candidate) {
        // Use the service to save the new candidate to the database
        candService.save(candidate);
        
        // Redirect back to the dashboard to show the new candidate
        return "redirect:/admin/dashboard";
    }

    // --- Clear Votes Feature ---
    
    /**
     * Handles the POST request to reset all vote counts to zero.
     * Accessible at POST /admin/reset-poll
     */
    @PostMapping("/reset-poll")
    public String resetPoll() {
        // Call the service method to clear all vote counts
        candService.clearAllVotes();
        
        // Redirect back to the dashboard (where votes should now show zero)
        return "redirect:/admin/dashboard";
    }
    @PostMapping("/candidates/delete/{id}")
    public String deleteCandidate(@PathVariable int id) {
        candService.deleteCandidate(id);
        // Redirect back to the dashboard after deletion
        return "redirect:/admin/dashboard";
    }
}