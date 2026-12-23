package com.genaistudio.controller;

import com.genaistudio.entity.EvaluationRun;
import com.genaistudio.service.EvalyService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/evaly")
public class EvalyController {
    private final EvalyService evalyService;

    public EvalyController(EvalyService evalyService) {
        this.evalyService = evalyService;
    }

    @GetMapping
    public List<EvaluationRun> list() {
        return evalyService.listRuns();
    }
}
