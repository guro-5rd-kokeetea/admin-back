package guro.spring.admin.component;

import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Component
@Getter
@Setter
public class Call {
    private String message;

    public Call() {
        this.message = "";
    }
}
