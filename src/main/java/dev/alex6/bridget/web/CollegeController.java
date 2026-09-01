package dev.alex6.bridget.web;

import dev.alex6.bridget.mongo.College;
import dev.alex6.bridget.mongo.CollegeRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RequestMapping("/api/colleges")
@RestController
public class CollegeController {
    private final CollegeRepository collegeRepository;

    public CollegeController(CollegeRepository collegeRepository) {
        this.collegeRepository = collegeRepository;
    }

    @GetMapping
    public Flux<College> getColleges() {
        return collegeRepository.findAll();
    }
}
