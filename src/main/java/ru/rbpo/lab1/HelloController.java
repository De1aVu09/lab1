package ru.rbpo.lab1;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
public class HelloController {

    @GetMapping("/hello")
    public String sayHello() {
        return "Привет! Первая лабораторная работа по РБПО";
    }

    @GetMapping("/numbers")
    public List<Integer> getNumbers() {
        return List.of(10, 20, 30, 40, 50);
    }
}
