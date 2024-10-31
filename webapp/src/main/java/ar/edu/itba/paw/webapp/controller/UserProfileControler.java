package ar.edu.itba.paw.webapp.controller;

import java.util.Map;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.services.UserThreadService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.core.internal.Function;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import javax.validation.Valid;

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.webapp.form.ProfilePictureForm;
import ar.edu.itba.paw.webapp.form.SelectLanguageForm;

@Controller
public class UserProfileControler {
    private final UserThreadService uTS;
    private final UserService uS;

    @Autowired
    public UserProfileControler(UserThreadService userThreadService, UserService userService) {
        this.uTS = userThreadService;
        this.uS = userService;
    }

    @RequestMapping(path = "/user", method = RequestMethod.GET)
    public ModelAndView getCurrentUserProfile() {
        User user = uS.getCurrentUser();

        if (user == null) {
            return new ModelAndView("redirect:/login");
        }

        final String username = user.getUsername();
        return new ModelAndView("redirect:/user/" + username);
    }

    @RequestMapping(path = "/user/{username}", method = RequestMethod.GET)
    public ModelAndView getUserProfile(@PathVariable String username,
            @ModelAttribute("pfp_form") ProfilePictureForm form,
            BindingResult errors,
            @ModelAttribute("lang_form") SelectLanguageForm languageForm,
            BindingResult langError) {
        User user = uS.findByUsername(username);

        if (user == null) {
            return new ModelAndView("404");
        }

        User currentUser = uS.getCurrentUser();

        boolean isCurrentUsersProfile = false;

        if (currentUser != null) {
            isCurrentUsersProfile = currentUser.equals(user);
        }

        ModelAndView mav = new ModelAndView("userProfile");
        mav.addObject("isCurrentUsersProfile", isCurrentUsersProfile);
        mav.addObject("user", user);
        mav.addObject("languages", uS.getSupportedLanguages());
        return mav;
    }

    @RequestMapping(path = "/user/{username}", method = RequestMethod.POST)
    public ModelAndView postProfilePicture(@PathVariable String username,
            @Valid @ModelAttribute("pfp_form") ProfilePictureForm form,
            BindingResult errors,
            @ModelAttribute("lang_form") SelectLanguageForm languageForm,
            BindingResult langError) {
        if (errors.hasErrors()) {
            return getUserProfile(username, form, errors, languageForm, langError);
        }

        User user = uS.getCurrentUser();

        if (user == null) {
            return new ModelAndView("redirect:/login");
        }

        uS.setUserPicture(user, form.getAttachmentsBytes().getFirst());

        return new ModelAndView("redirect:/success");
    }

    @RequestMapping(path = "/user/{username}/threads", method = RequestMethod.GET)
    public ModelAndView getUserThreads(@PathVariable String username,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "trending") String order) {
        final User user = uS.findByUsername(username);

        if (user == null) {
            return new ModelAndView("404");
        }

        Map<String, Function<Integer, Pagination<UserThread>>> orderBy = Map.of(
                "trending", (p) -> uTS.findByUserPaginatedTrending(user, p, 25),
                "newest", (p) -> uTS.findByUserPaginatedCreatedAtDesc(user, p, 25),
                "oldest", (p) -> uTS.findByUserPaginatedCreatedAtAsc(user, p, 25),
                "most_answers", (p) -> uTS.findByUserPaginatedAnswerCountDesc(user, p, 25),
                "least_answers", (p) -> uTS.findByUserPaginatedAnswerCountAsc(user, p, 25));

        Pagination<UserThread> pagination = orderBy.getOrDefault(order, orderBy.get("trending")).apply(page);

        ModelAndView mav = new ModelAndView("myThreads");

        mav.addObject("user", user);
        mav.addObject("userthread", pagination.getContent());
        mav.addObject("pagination", pagination);

        return mav;
    }

    @RequestMapping(path = "/user/{username}/change-language", method = RequestMethod.POST)
    public ModelAndView setUserPreferredLanguage(@PathVariable String username,
            @ModelAttribute("pfp_form") ProfilePictureForm form,
            BindingResult errors,
            @Valid @ModelAttribute("lang_form") SelectLanguageForm languageForm,
            BindingResult langError) {
        if (langError.hasErrors()) {
            return getUserProfile(username, form, errors, languageForm, langError);
        }

        User user = uS.getCurrentUser();

        if (user == null) {
            return new ModelAndView("redirect:/login");
        }

        uS.setPreferredLanguage(user, languageForm.getLanguage());
        // Doesn't use success as it interfered with the language form if the user
        // wanted to change their language again
        return new ModelAndView("redirect:/user/{username}");
    }
}
