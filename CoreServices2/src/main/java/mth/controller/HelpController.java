package mth.controller;

import mth.services.HelpSearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/help")
@CrossOrigin("*")
public class HelpController {

    @Autowired
    private HelpSearchService helpSearchService;

    @PostMapping("/search")
    public Map<String, Object> search(
            @RequestBody Map<String, Object> req
    ) {

        String query = String.valueOf(req.getOrDefault("query", ""));
        Long userId = toLong(req.get("userId"));
        Long currentStepId = toLong(req.get("currentStepId"));

        return helpSearchService.search(query, userId, currentStepId);
    }

    private Long toLong(Object value) {
        if (value == null) {
            return null;
        }

        try {
            return Long.parseLong(String.valueOf(value));
        } catch (Exception error) {
            return null;
        }
    }
}
