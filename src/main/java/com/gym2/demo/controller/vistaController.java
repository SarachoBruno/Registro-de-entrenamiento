package com.gym2.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class vistaController {
    @GetMapping("/registro")
    public String mostrarTabla(){
        return "registro";
    }
}
