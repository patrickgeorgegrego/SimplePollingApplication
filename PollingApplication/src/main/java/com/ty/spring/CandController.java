package com.ty.spring;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CandController {

    private final CandService candService;

    public CandController(CandService candService) {
        this.candService = candService;
    }

    @GetMapping("/poll/vote")
    public String showPoll(Model model) {
        model.addAttribute("candidates", candService.findAll());
        return "poll";
    }

    // UPDATED: Now uses @RequestParam to accept one ID from the single form
    @PostMapping("/poll/vote")
    public String vote(@RequestParam("candidateId") int id) {
        candService.voteForCandidateAtomic(id);
        return "thankyou"; 
    }
}