package dev.alex6.bridget.web;

import dev.alex6.bridget.mongo.College;
import dev.alex6.bridget.mongo.CollegeRepository;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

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

    @PostMapping
    public Mono<College> createCollege(@RequestBody College college) {
        return collegeRepository.save(college);
    }
}
