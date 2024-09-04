package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.services.TagService;
import org.springframework.stereotype.Controller;

@Controller
public class FilterThreadByTagController {

    public FilterThreadByTagController(TagService tagService) {
        this.tagService = tagService;
    }

    private final TagService tagService;


}
