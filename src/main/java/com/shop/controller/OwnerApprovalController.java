package com.shop.controller;

import com.shop.model.PendingApproval;
import com.shop.service.ApprovalService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Handles Accept / Reject links sent to the Owner's Gmail.
 * GET only shows a confirmation page (so mail scanners cannot trigger a decision);
 * POST performs the Accept or Reject.
 */
@Controller
@RequestMapping("/owner/approval")
public class OwnerApprovalController {

    private final ApprovalService approvalService;

    public OwnerApprovalController(ApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    @GetMapping("/{token}")
    public String review(@PathVariable("token") String token,
                         @RequestParam(name = "action", defaultValue = "accept") String action,
                         Model model) {
        try {
            PendingApproval request = approvalService.review(token);
            model.addAttribute("token", token);
            model.addAttribute("username", request.getDisplayName());
            model.addAttribute("signup", "SIGNUP".equals(request.getType()));
            model.addAttribute("action", "reject".equals(action) ? "reject" : "accept");
            return "owner/approval-review";
        } catch (IllegalArgumentException ex) {
            return "redirect:/select?approval=expired#admin";
        }
    }

    @PostMapping("/{token}/accept")
    public String accept(@PathVariable("token") String token) {
        try {
            approvalService.approve(token);
            return "redirect:/select?approval=accepted#admin";
        } catch (IllegalArgumentException ex) {
            return "redirect:/select?approval=expired#admin";
        }
    }

    @PostMapping("/{token}/reject")
    public String reject(@PathVariable("token") String token) {
        try {
            approvalService.reject(token);
            return "redirect:/select?approval=rejected#admin";
        } catch (IllegalArgumentException ex) {
            return "redirect:/select?approval=expired#admin";
        }
    }
}