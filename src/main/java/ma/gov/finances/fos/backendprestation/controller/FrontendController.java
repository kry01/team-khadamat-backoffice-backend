package ma.gov.finances.fos.backendprestation.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class FrontendController {
    @RequestMapping({
            "/",
            "/login",
            "/backoffice",
            "/backoffice/**"
    })
    public String forward() {
        return "forward:/index.html";
    }
}