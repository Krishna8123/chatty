package com.example.ChatApp.Controller;

        import org.springframework.stereotype.Controller;
        import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebController {

    /**
     * Maps the root URL ("/") to the chat.html template (via Thymeleaf).
     */
    @GetMapping("/")
    public String index() {
        // This tells Spring Boot to look for the template file
        // named 'chat' in src/main/resources/templates/chat.html
        return "chat";
    }
}
