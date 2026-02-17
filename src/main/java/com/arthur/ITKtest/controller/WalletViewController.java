package com.arthur.ITKtest.controller;

import com.arthur.ITKtest.dto.WalletOperationForm;
import com.arthur.ITKtest.dto.WalletOperationRequest;
import com.arthur.ITKtest.entity.Wallet;
import com.arthur.ITKtest.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/")
@RequiredArgsConstructor
public class WalletViewController {

    private final WalletService service;

    @GetMapping
    public String home() {
        return "index";
    }

    @GetMapping("/wallets")
    public String walletsPage(Model model) {
        List<Wallet> wallets = service.getAllWallets();
        model.addAttribute("wallets", wallets);
        return "wallets";
    }


    @GetMapping("/wallets/{id}")
    public String walletPage(@PathVariable UUID id, Model model) {
        model.addAttribute("walletId", id);
        model.addAttribute("balance", service.getBalance(id));
        model.addAttribute("operation", new WalletOperationForm());
        return "wallet";
    }

    @PostMapping("/wallets/{id}")
    public String operate(@PathVariable UUID id,
                          @ModelAttribute WalletOperationForm form,
                          RedirectAttributes redirectAttributes) {

        try {
            service.operate(new WalletOperationRequest(id, form.getOperationType(), form.getAmount()));
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }

        return "redirect:/wallets/" + id;
    }
}

