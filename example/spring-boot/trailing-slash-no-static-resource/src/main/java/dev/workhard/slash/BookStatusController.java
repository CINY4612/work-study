package dev.workhard.slash;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/books")
public class BookStatusController {

    // "" -> /books/health 만 매칭 (끝 슬래시 없음)
    @GetMapping("/health")
    public String health() {
        return "OK";
    }

    // "/" -> /books/ 만 매칭. Spring 6부터 /books 는 여기로 오지 않는다
    @GetMapping("/")
    public String list() {
        return "book list";
    }
}
