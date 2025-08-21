package com.example.JDK.caseview;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

// +) LawCaseViewController.java
@Controller
@RequestMapping("/view/lawcases")
public class LawCaseViewController {

    private final LawCaseStore store; // 또는 JPA Repository

    public LawCaseViewController(LawCaseStore store) { this.store = store; }

    @GetMapping("/{id}")
    public String detail(@PathVariable String id, Model model) {
        LawCase lc = store.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("lc", lc);
        return "lawcases/detail";
    }
}
