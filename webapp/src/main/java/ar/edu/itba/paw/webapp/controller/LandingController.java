package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.Question;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
public class LandingController {

    @GetMapping("/landing")
    public String showLandingPage(Model model) {
        // Crear una lista de preguntas de ejemplo
        List<Question> questions = new ArrayList<>();
        questions.add(new Question(1, "How to use JSTL in JSP?", "I need help with JSTL.", "user1", 5, 3));
        questions.add(new Question(2, "What is Java?", "Can someone explain Java?", "user2", 10, 7));
        questions.add(new Question(3, "How do I create a servlet?", "Need help with servlet creation.", "user3", 8, 5));

        // Añadir la lista de preguntas al modelo
        model.addAttribute("questions", questions);

        // Retornar el nombre de la vista
        return "landing";
    }
}
