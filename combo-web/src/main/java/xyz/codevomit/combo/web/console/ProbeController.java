package xyz.codevomit.combo.web.console;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("probe")
public class ProbeController {

    @GetMapping("ping")
    public String ping(){
        return "{\"status\": \"OK\"}";
    }
}
