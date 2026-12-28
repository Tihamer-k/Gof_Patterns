package tkode.app.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaWebController {

    @GetMapping({
            "/patterns/{id}",
            "/practice",
            "/progress"
    })
    public String forwardSpa() {
        return "forward:/index.html";
    }
}
