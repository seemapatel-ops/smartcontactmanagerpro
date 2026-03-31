package com.smartcontectmanager.controller;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import com.smartcontectmanager.dao.UserRepository;
import com.smartcontectmanager.entities.Users;
import com.smartcontectmanager.helper.Message;

@Controller
public class HomeController {

	@Autowired
	private BCryptPasswordEncoder passwordEncoder;

	@Autowired
	private UserRepository userRepository;

	// Home page
	@RequestMapping("/home")
	public String home(Model model) {
		model.addAttribute("title", "Home - Smart Contact Manager");
		return "home";
	}

	// Home page
	@RequestMapping("/login")
	public String customLogin(Model model) {
		model.addAttribute("title", "login - Smart Contact Manager");
		return "login";
	}
	// About page
	@RequestMapping("/about")
	public String about(Model model) {
		model.addAttribute("title", "About - Smart Contact Manager");
		return "about";
	}

	// Signup page
	@RequestMapping("/signup")
	public String signup(Model model) {
		model.addAttribute("title", "Register - Smart Contact Manager");
		model.addAttribute("user", new Users());
		return "signup";
	}

	// ✅ REGISTER USER - FIXED VERSION
	@RequestMapping(value = "/do_register", method = RequestMethod.POST)
	public String registerUsers(
			@Valid @ModelAttribute("user") Users user,           // @Valid se sab validation hoga
			BindingResult result,                                 // Errors yahan ayengi
			@RequestParam(value = "agreement", defaultValue = "false") boolean agreement,
			Model model,
			HttpSession session) {

		try {
			// ✅ 1. Agreement field set karo
			if(!agreement) {
				System.out.println("you have  not  agreed terms and conditon");
				throw new Exception("you have  not agreed terms and conditon");

			}

			// ✅ 2. Validation errors check - YAHI EK CHECK KAFI HAI
			if (result.hasErrors()) {
				System.out.println("Validation Errors: " + result.getAllErrors());
				model.addAttribute("user", user);
				return "signup";  // Errors ke saath wapas form pe
			}

			// ✅ 3. Email duplicate check
			Users existingUser = this.userRepository.findByEmail(user.getEmail());
			if (existingUser != null) {
				model.addAttribute("user", user);
				session.setAttribute("message", 
						new Message("Email already registered! Please use another email.", "alert-warning"));
				return "signup";
			}

			// ✅ 4. User setup
			user.setRole("ROLE_USER");
			user.setEnabled(true);
			user.setImageUrl("default.png");
			user.setPassword(passwordEncoder.encode(user.getPassword()));
			// Debug
			System.out.println("Agreement: " +agreement);
			System.out.println("User: " + user);

			// ✅ 5. Save user
			Users result1 =  this.userRepository.save(user);

			// ✅ 6. Success message
			model.addAttribute("user", new Users());  // Form reset
			session.setAttribute("message", 
					new Message("Successfully Registered!!", "alert-success"));
			return "signup";

		} catch (Exception e) {
			e.printStackTrace();
			model.addAttribute("user", user);
			session.setAttribute("message", 
					new Message("Something went wrong!! " + e.getMessage(), "alert-danger"));
			return "signup";
		}
	}
}