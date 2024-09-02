package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.services.TagService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.services.UserThreadService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class CreateThreadController {

    private final TagService tagService;
    private final UserService userService;
    private final UserThreadService userThreadService;

    public CreateThreadController(final TagService tagService, UserService userService, final UserThreadService userThreadService) {
        this.tagService = tagService;
        this.userService = userService;
        this.userThreadService = userThreadService;
    }

    @ModelAttribute("tagList")
    public Optional<List<Tag>> tagList() {
        return Optional.ofNullable(tagService.getAll());
    }

    @RequestMapping(path="/create_thread", method = RequestMethod.GET)
    public ModelAndView openThread() {
        final ModelAndView mav = new ModelAndView("createthread");
        tagList().ifPresent(tagList -> mav.addObject("tagList", tagList));
        return mav;
    }

    @RequestMapping(path = "/createPost", method = RequestMethod.POST)
    public String createPost(
            @RequestParam("title") String title,
            @RequestParam("content") String body,
            @RequestParam("mail") String mail,
            @RequestParam("password") String password,
            @RequestParam("tags") List<String> tags,
            RedirectAttributes redirectAttributes) {

        Optional<User> userOptional = userService.findByEmail(mail);

        User user;

        user = userOptional.orElseGet(() -> userService.create(mail, password));
        userThreadService.create(user, title, body, tags, new ArrayList<>());

        // Optionally, add a success message or other attributes to be passed to the redirect page
        redirectAttributes.addFlashAttribute("message", "Post created successfully!");

        // Redirect to another page, e.g., the list of posts or the created post's page
        return "redirect:/";
    }
}
