package com.example.productmanagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Home controller for redirecting root path to products.
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String redirectToProducts() {
        return "redirect:/products";
    }
    
    @GetMapping("/products/about")
    public String about() {
        return "product/about";
    }
}
